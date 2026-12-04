package com.eventplanner.config;

import com.eventplanner.entity.DecorationItem;
import com.eventplanner.entity.ListingReview;
import com.eventplanner.entity.Theme;
import com.eventplanner.entity.User;
import com.eventplanner.entity.enums.UserRole;
import com.eventplanner.repository.DecorationItemRepository;
import com.eventplanner.repository.ListingReviewRepository;
import com.eventplanner.repository.ThemeRepository;
import com.eventplanner.repository.UserRepository;
import com.eventplanner.util.PasswordUtil;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final ThemeRepository themeRepository;
    private final DecorationItemRepository decorationItemRepository;
    private final ListingReviewRepository listingReviewRepository;

    public DataInitializer(UserRepository userRepository, ThemeRepository themeRepository,
                           DecorationItemRepository decorationItemRepository,
                           ListingReviewRepository listingReviewRepository) {
        this.userRepository = userRepository;
        this.themeRepository = themeRepository;
        this.decorationItemRepository = decorationItemRepository;
        this.listingReviewRepository = listingReviewRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() == 0) {
            User demo = new User("Demo Customer", "demo@example.com", "", UserRole.CUSTOMER);
            demo.setPasswordHash(PasswordUtil.hash("Demo@123"));
            userRepository.save(demo);
        } else {
            userRepository.findByEmailIgnoreCase("demo@example.com").ifPresent(demo -> {
                if (demo.getPasswordHash() == null || demo.getPasswordHash().isBlank()) {
                    demo.setPasswordHash(PasswordUtil.hash("Demo@123"));
                    userRepository.save(demo);
                }
            });
        }
        if (themeRepository.count() == 0) {
            themeRepository.saveAll(List.of(
                    new Theme("Birthday Spark", "Bright balloons and cheerful colours for a birthday.", "", new BigDecimal("2500.00")),
                    new Theme("Elegant Anniversary", "Soft florals and warm details for an anniversary.", "", new BigDecimal("3800.00")),
                    new Theme("Pastel Welcome", "A gentle pastel setup for a baby shower or naming ceremony.", "", new BigDecimal("3200.00"))
            ));
        }
        if (decorationItemRepository.count() == 0) {
            decorationItemRepository.saveAll(List.of(
                    new DecorationItem("Balloon arch", "Backdrop", "A colourful balloon arch for the main photo area.", new BigDecimal("1800.00"), 8, ""),
                    new DecorationItem("LED number lights", "Lighting", "Warm LED number lights for a milestone celebration.", new BigDecimal("900.00"), 12, ""),
                    new DecorationItem("Fresh flower bunches", "Flowers", "Seasonal flowers arranged for tables or a welcome stand.", new BigDecimal("650.00"), 24, ""),
                    new DecorationItem("Welcome board", "Signage", "A personalized welcome board for the entrance.", new BigDecimal("1200.00"), 6, ""),
                    new DecorationItem("Fairy light strings", "Lighting", "Warm string lights for an indoor or outdoor setup.", new BigDecimal("500.00"), 15, "")
            ));
        }
        if (listingReviewRepository.count() == 0) {
            List<ListingReview> seedReviews = new java.util.ArrayList<>();
            for (Theme t : themeRepository.findAll()) {
                seedReviews.add(new ListingReview("THEME", t.getId(), "Priya Sharma", "Pune", 5,
                        "Booked " + t.getThemeName() + " for our family celebration — the stylists arrived 30 mins early and the finish was magazine-worthy!"));
                seedReviews.add(new ListingReview("THEME", t.getId(), "Rohan Kulkarni", "Mumbai", 5,
                        "Zero hidden charges and vibrant colors. Everyone at the party asked who did the decor."));
            }
            for (DecorationItem item : decorationItemRepository.findAll()) {
                seedReviews.add(new ListingReview("DECORATION", item.getId(), "Ananya Deshmukh", "Bengaluru", 5,
                        "The " + item.getItemName() + " looked stunning in photos and elevated our entire backdrop."));
                seedReviews.add(new ListingReview("DECORATION", item.getId(), "Siddharth Mehta", "Pune", 4,
                        "Super clean installation and premium quality " + item.getItemName().toLowerCase() + ". Worth every rupee."));
            }
            listingReviewRepository.saveAll(seedReviews);
        }
    }
}
