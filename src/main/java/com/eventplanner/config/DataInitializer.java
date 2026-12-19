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
            User demo = new User("Demo Customer", "demo@example.com", "+91 98765 00001", UserRole.CUSTOMER);
            demo.setPasswordHash(PasswordUtil.hash("Demo@123"));
            demo.setCity("Pune");
            userRepository.save(demo);
        } else {
            userRepository.findByEmailIgnoreCase("demo@example.com").ifPresent(demo -> {
                if (demo.getPasswordHash() == null || demo.getPasswordHash().isBlank()) {
                    demo.setPasswordHash(PasswordUtil.hash("Demo@123"));
                    userRepository.save(demo);
                }
            });
        }
        if (userRepository.findByEmailIgnoreCase("admin@eventplaner.in").isEmpty()) {
            User admin = new User("Platform Admin", "admin@eventplaner.in", "+91 87883 64740", UserRole.ADMIN);
            admin.setPasswordHash(PasswordUtil.hash("Admin@123"));
            admin.setCity("Pune");
            userRepository.save(admin);
        }
        if (userRepository.findByRoleOrderByIdAsc(UserRole.DECORATOR).isEmpty()) {
            User d1 = new User("Aarav Stylists", "decorator1@eventplaner.in", "+91 98220 11101", UserRole.DECORATOR);
            d1.setPasswordHash(PasswordUtil.hash("Decor@123"));
            d1.setCity("Pune");
            d1.setSpecialty("Birthday & Balloon Artistry");

            User d2 = new User("Meera Floral Studio", "decorator2@eventplaner.in", "+91 98220 11102", UserRole.DECORATOR);
            d2.setPasswordHash(PasswordUtil.hash("Decor@123"));
            d2.setCity("Mumbai");
            d2.setSpecialty("Wedding & Floral Mandap");

            User d3 = new User("Kabir Decor Collective", "decorator3@eventplaner.in", "+91 98220 11103", UserRole.DECORATOR);
            d3.setPasswordHash(PasswordUtil.hash("Decor@123"));
            d3.setCity("Bangalore");
            d3.setSpecialty("Romantic & Pastel Setups");

            userRepository.saveAll(List.of(d1, d2, d3));
        }
        List<Theme> desiredThemes = List.of(
                new Theme("Birthday Spark", "Bright balloons and cheerful colours for a birthday.", "/images/themes/birthday-spark.jpg", new BigDecimal("2500.00")),
                new Theme("Elegant Anniversary", "Soft florals and warm details for an anniversary.", "/images/themes/elegant-anniversary.jpg", new BigDecimal("3800.00")),
                new Theme("Pastel Welcome", "A gentle pastel setup for a baby shower or naming ceremony.", "/images/themes/pastel-welcome.jpg", new BigDecimal("3200.00")),
                new Theme("Jungle Safari Kids Birthday", "Vibrant organic balloon ring with jungle animal cutouts and milestone LEDs.", "/images/themes/birthday-spark.jpg", new BigDecimal("2999.00")),
                new Theme("Pastel Princess Birthday", "Blush pink and lavender balloon arch with shimmer backdrop for kids birthdays.", "/images/themes/pastel-welcome.jpg", new BigDecimal("3499.00")),
                new Theme("Rose Gold Room Surprise", "Romantic room makeover with heart foil balloons, rose petals, and warm fairy lights.", "/images/decorations/fairy-light-strings.jpg", new BigDecimal("2799.00")),
                new Theme("Starry Cloud Naming Ceremony", "Soft blue & ivory pastel balloon clouds with custom welcome naming standee.", "/images/themes/pastel-welcome.jpg", new BigDecimal("3600.00")),
                new Theme("Marigold Haldi & Floral Mandap", "Fresh marigold & rose floral garlands with traditional draped canopy setup.", "https://images.unsplash.com/photo-1583939003579-730e3918a45a?auto=format&fit=crop&w=800&q=80", new BigDecimal("5999.00")),
                new Theme("Royal Sangeet Stage Backdrop", "Grand wedding floral arch with cascading blooms and warm ambient lighting.", "https://images.unsplash.com/photo-1583939003579-730e3918a45a?auto=format&fit=crop&w=800&q=80", new BigDecimal("7499.00"))
        );
        var existingThemeNames = themeRepository.findAll().stream()
                .map(t -> t.getThemeName().toLowerCase())
                .collect(java.util.stream.Collectors.toSet());
        List<Theme> missingThemes = desiredThemes.stream()
                .filter(t -> !existingThemeNames.contains(t.getThemeName().toLowerCase()))
                .toList();
        if (!missingThemes.isEmpty()) {
            themeRepository.saveAll(missingThemes);
        }

        List<DecorationItem> desiredItems = List.of(
                new DecorationItem("Balloon arch", "Backdrop", "A colourful balloon arch for the main photo area.", new BigDecimal("1800.00"), 8, "/images/decorations/balloon-arch.jpg"),
                new DecorationItem("LED number lights", "Lighting", "Warm LED number lights for a milestone celebration.", new BigDecimal("900.00"), 12, "/images/decorations/led-number-lights.jpg"),
                new DecorationItem("Fresh flower bunches", "Flowers", "Seasonal flowers arranged for tables or a welcome stand.", new BigDecimal("650.00"), 24, "/images/decorations/fresh-flower-bunches.jpg"),
                new DecorationItem("Welcome board", "Signage", "A personalized welcome board for the entrance.", new BigDecimal("1200.00"), 6, "/images/decorations/welcome-board.jpg"),
                new DecorationItem("Fairy light strings", "Lighting", "Warm string lights for an indoor or outdoor setup.", new BigDecimal("500.00"), 15, "/images/decorations/fairy-light-strings.jpg"),
                new DecorationItem("Rose Gold Foil Balloon Bouquet", "Backdrop", "Chrome & confetti balloon clusters for birthday or room surprises.", new BigDecimal("750.00"), 18, "/images/decorations/balloon-arch.jpg"),
                new DecorationItem("Happy Birthday Neon Sign", "Lighting", "Warm glowing neon birthday centerpiece for photo backdrops.", new BigDecimal("1100.00"), 10, "/images/decorations/led-number-lights.jpg"),
                new DecorationItem("Marigold & Jasmine Floral Garland", "Flowers", "Traditional festive flower garlands for Haldi, wedding & puja.", new BigDecimal("1450.00"), 14, "/images/decorations/fresh-flower-bunches.jpg"),
                new DecorationItem("Acrylic Floral Welcome Easel", "Signage", "Custom calligraphy welcome sign dressed with pastel blooms.", new BigDecimal("1350.00"), 8, "/images/decorations/welcome-board.jpg")
        );
        var existingItemNames = decorationItemRepository.findAll().stream()
                .map(i -> i.getItemName().toLowerCase())
                .collect(java.util.stream.Collectors.toSet());
        List<DecorationItem> missingItems = desiredItems.stream()
                .filter(i -> !existingItemNames.contains(i.getItemName().toLowerCase()))
                .toList();
        if (!missingItems.isEmpty()) {
            decorationItemRepository.saveAll(missingItems);
        }

        if (listingReviewRepository.count() == 0) {
            List<ListingReview> seedReviews = new java.util.ArrayList<>();
            for (Theme t : themeRepository.findAll()) {
                seedReviews.add(new ListingReview("THEME", t.getId(), "Priya Sharma", "Pune", 5,
                        "Booked " + t.getThemeName() + " for our celebration — the stylists arrived early and the finish was stunning!"));
            }
            for (DecorationItem item : decorationItemRepository.findAll()) {
                seedReviews.add(new ListingReview("DECORATION", item.getId(), "Ananya Deshmukh", "Bangalore", 5,
                        "The " + item.getItemName() + " looked amazing in photos and elevated our entire setup."));
            }
            listingReviewRepository.saveAll(seedReviews);
        }
    }
}
