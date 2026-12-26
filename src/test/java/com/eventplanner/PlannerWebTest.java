package com.eventplanner;

import com.eventplanner.dto.EventForm;
import com.eventplanner.entity.enums.BookingStatus;
import com.eventplanner.entity.enums.PaymentPlan;
import com.eventplanner.repository.DecorationItemRepository;
import com.eventplanner.repository.UserRepository;
import com.eventplanner.service.BookingService;
import com.eventplanner.service.EventService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:planner-test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.demo.enabled=true"
})
@AutoConfigureMockMvc
class PlannerWebTest {
    @Autowired MockMvc mvc;
    @Autowired EventService events;
    @Autowired BookingService bookings;
    @Autowired UserRepository users;
    @Autowired DecorationItemRepository decorations;

    @Test
    void publicPagesRenderAndMissingCsrfIsRejected() throws Exception {
        for (String path : new String[]{"/", "/themes", "/decorations", "/contact", "/login", "/signup", "/forgot-password"}) {
            mvc.perform(get(path)).andExpect(status().isOk());
        }
        mvc.perform(post("/login").param("email", "demo@example.com").param("password", "Demo@123"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin/dashboard")).andExpect(redirectedUrl("/login"));
    }

    @Test
    void customerCanCreateAndViewAnEvent() throws Exception {
        MockHttpSession session = new MockHttpSession();
        String html = mvc.perform(get("/login").session(session)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        var match = Pattern.compile("name=\"csrfToken\"[^>]*value=\"([^\"]+)\"").matcher(html);
        if (!match.find()) throw new AssertionError("Missing CSRF token");
        String token = match.group(1);
        mvc.perform(post("/login").session(session).param("csrfToken", token)
                        .param("email", "demo@example.com").param("password", "Demo@123"))
                .andExpect(redirectedUrl("/"));
        mvc.perform(get("/").session(session)).andExpect(status().isOk());
        String location = mvc.perform(post("/events").session(session).param("csrfToken", token)
                        .param("eventName", "Garden celebration").param("eventType", "Birthday")
                        .param("eventDate", LocalDate.now().plusDays(30).toString())
                        .param("venue", "Pune Garden").param("guestCount", "20").param("budget", "5000"))
                .andExpect(status().is3xxRedirection()).andReturn().getResponse().getRedirectedUrl();
        if (location == null || !location.matches("/events/\\d+")) throw new AssertionError("Event not created");
        mvc.perform(get(location).session(session)).andExpect(status().isOk());
        mvc.perform(get("/admin/dashboard").session(session)).andExpect(redirectedUrl("/login"));
    }

    @Test
    void concurrentBookingRequestsCreateOnlyOneBooking() throws Exception {
        Long customer = users.findByEmailIgnoreCase("demo@example.com").orElseThrow().getId();
        EventForm form = new EventForm();
        form.setEventName("Concurrent celebration");
        form.setEventType("Birthday");
        form.setEventDate(LocalDate.now().plusDays(30));
        form.setVenue("Pune Garden");
        form.setGuestCount(20);
        form.setBudget(new BigDecimal("5000"));
        Long eventId = events.create(form, customer).getId();
        Long itemId = decorations.findAll().getFirst().getId();
        events.addDecoration(eventId, itemId, 1);

        Callable<Boolean> request = () -> {
            try {
                bookings.requestBooking(eventId, PaymentPlan.POST_EVENT);
                return true;
            } catch (IllegalStateException expected) {
                return false;
            }
        };
        try (var executor = Executors.newFixedThreadPool(2)) {
            var results = executor.invokeAll(java.util.List.of(request, request), 20, TimeUnit.SECONDS);
            int successes = 0;
            for (var result : results) if (result.get()) successes++;
            assertEquals(1, successes);
        }
        var booking = bookings.findForUser(customer).stream()
                .filter(b -> b.getEvent().getId().equals(eventId)).findFirst().orElseThrow();
        assertEquals(BookingStatus.PENDING, booking.getBookingStatus());
        assertTrue(booking.getSurchargeAmount().signum() > 0);
        assertThrows(IllegalArgumentException.class,
                () -> bookings.updateStatus(booking.getId(), BookingStatus.COMPLETED));
        bookings.payBooking(booking.getId());
        assertThrows(IllegalStateException.class,
                () -> bookings.updateStatus(booking.getId(), BookingStatus.CANCELLED));
        assertThrows(IllegalStateException.class, () -> bookings.deleteBooking(booking.getId()));
    }
}
