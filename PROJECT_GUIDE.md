# Event Planner - Complete Project Guide

For the current Docker setup, environment variables and demo account configuration, see [README.md](README.md). Demo data is enabled by Compose and can be disabled with `DEMO_ENABLED=false`. Password reset requires SMTP configuration.

## 1. Project Overview

Event Planner is a full-stack Spring Boot 3.5 MVC application for planning, decorating, reviewing, booking, and coordinating celebration events.

It supports three roles:

- **Customer**: browse themes and decoration items, create event briefs, manage bookings, pay, cancel, and review listings.
- **Decorator**: view assigned bookings, accept or reject assignments, and move setups through the workflow.
- **Admin**: allocate decorators, update booking status, manage the decorator roster, and review customer inquiries.

The primary experience is rendered with Thymeleaf server-side templates and enhanced by the project stylesheet and JavaScript. Data is persisted through Spring Data JPA and can use MySQL or H2.

---

## 2. Technology Stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.5.16 |
| Web | Spring MVC, embedded Tomcat |
| Views | Thymeleaf |
| Data | Spring Data JPA, Hibernate |
| Databases | MySQL 8+ or H2 |
| Front end | HTML, CSS, vanilla JavaScript |
| Build | Apache Maven |
| Security utility | Spring Security Crypto / BCrypt password hashing |
| Validation | Jakarta Bean Validation |

---

## 3. Application Structure

```text
Event-Planner-main/
|-- pom.xml
|-- README.md
|-- PROJECT_GUIDE.md
|-- src/
|   `-- main/
|       |-- java/
|       |   `-- com/eventplanner/
|       |       |-- EventPlannerApplication.java
|       |       |-- config/
|       |       |   `-- DataInitializer.java
|       |       |-- controller/
|       |       |   |-- AuthController.java
|       |       |   |-- BookingController.java
|       |       |   |-- ContactController.java
|       |       |   |-- DecorationItemController.java
|       |       |   |-- EventController.java
|       |       |   |-- GlobalModelAttributes.java
|       |       |   |-- HomeController.java
|       |       |   |-- ReviewController.java
|       |       |   |-- RoleDashboardController.java
|       |       |   `-- ThemeController.java
|       |       |-- dto/
|       |       |   |-- ContactForm.java
|       |       |   |-- EventForm.java
|       |       |   |-- ForgotPasswordForm.java
|       |       |   |-- LoginForm.java
|       |       |   `-- SignupForm.java
|       |       |-- entity/
|       |       |   |-- Booking.java
|       |       |   |-- ContactInquiry.java
|       |       |   |-- DecorationItem.java
|       |       |   |-- Event.java
|       |       |   |-- EventDecoration.java
|       |       |   |-- ListingReview.java
|       |       |   |-- Theme.java
|       |       |   |-- User.java
|       |       |   `-- enums/
|       |       |-- exception/
|       |       |   |-- GlobalExceptionHandler.java
|       |       |   `-- ResourceNotFoundException.java
|       |       |-- repository/
|       |       |   |-- BookingRepository.java
|       |       |   |-- ContactInquiryRepository.java
|       |       |   |-- DecorationItemRepository.java
|       |       |   |-- EventDecorationRepository.java
|       |       |   |-- EventRepository.java
|       |       |   |-- ListingReviewRepository.java
|       |       |   |-- ThemeRepository.java
|       |       |   `-- UserRepository.java
|       |       |-- service/
|       |       |   |-- AuthService.java
|       |       |   |-- BookingService.java
|       |       |   |-- ContactInquiryService.java
|       |       |   |-- DecorationItemService.java
|       |       |   |-- EventService.java
|       |       |   |-- ReviewService.java
|       |       |   |-- ThemeService.java
|       |       |   `-- impl/
|       |       `-- util/
|       `-- resources/
|           |-- application.properties
|           |-- application-mysql.properties
|           |-- static/
|           |   |-- css/styles.css
|           |   |-- js/app.js
|           |   `-- images/
|           `-- templates/
|               |-- index.html
|               |-- contact.html
|               |-- error.html
|               |-- admin/
|               |-- auth/
|               |-- bookings/
|               |-- decorations/
|               |-- decorator/
|               |-- events/
|               |-- fragments/
|               `-- themes/
`-- target/                  # Generated build output
```

---

## 4. Architecture and Request Flow

The application follows a conventional Spring MVC layered architecture:

```text
Browser
  -> Thymeleaf route or form
  -> Controller
  -> Service
  -> Repository
  -> JPA/Hibernate
  -> MySQL or H2
```

- **Controllers** handle HTTP routes, form validation, session state, and model values.
- **DTOs** define web form inputs and validation rules.
- **Entities** map Java objects to database tables.
- **Repositories** provide Spring Data JPA database operations.
- **Services** implement booking, authentication, event, contact, theme, and review behavior.
- **Templates** render HTML using server-side Thymeleaf data.
- **Global exception handling** converts missing resources and application errors into user-facing pages.
- **DataInitializer** seeds demo accounts, themes, decoration items, and reviews on startup.

---

## 5. Core Domain Models

| Entity | Purpose |
|---|---|
| `User` | Customers, decorators, and administrators |
| `Theme` | Celebration theme/package |
| `DecorationItem` | Individual decor product or service |
| `Event` | Customer-created event brief/draft |
| `EventDecoration` | Decoration selections attached to an event |
| `Booking` | Confirmed package or theme reservation |
| `ContactInquiry` | Concierge enquiry submitted by a user |
| `ListingReview` | Review for a theme or decoration item |

Booking roles and statuses are separated by enum types in `com.eventplanner.entity.enums`.

---

## 6. Main Routes

| Route | Purpose |
|---|---|
| `/` | Home page, showcase, hero booking controls |
| `/themes` | Celebration theme catalogue |
| `/decorations` | Decoration item catalogue |
| `/events` | Customer event briefs |
| `/events/new` | Create an event brief |
| `/events/{id}` | View an event planning studio |
| `/events/{id}/edit` | Edit an event |
| `/bookings` | Customer booking tracker |
| `/bookings/quick` | Create a direct exact-package booking |
| `/bookings/live-status` | Live booking status endpoint |
| `/decorator/dashboard` | Decorator workspace |
| `/admin/dashboard` | Admin operations console |
| `/contact` | Celebration concierge form |
| `/login` | Sign in |
| `/signup` | Customer or decorator registration |
| `/logout` | End session |
| `/forgot-password` | Password reset |

Supporting POST routes handle event edits/deletions, decorator assignments and responses, booking payments/cancellation/status changes, decoration selections, reviews, and contact submissions.

---

## 7. Seeded Demo Accounts

| Role | Email | Password |
|---|---|---|
| Customer | `demo@example.com` | `Demo@123` |
| Decorator | `decorator1@eventplaner.in` | `Decor@123` |
| Decorator | `decorator2@eventplaner.in` | `Decor@123` |
| Decorator | `decorator3@eventplaner.in` | `Decor@123` |
| Admin | `admin@eventplaner.in` | `Admin@123` |

Demo seed data is defined in `DataInitializer.java`.

---

## 8. Design System

The visual direction is a warm luxury celebration atelier: soft rose surfaces, dusty pink accents, dark plum text, champagne/gold highlights, frosted translucency, and rounded tactile cards.

### Brand and typography

- **Primary display font**: Cormorant Garamond
- **Primary interface font**: DM Sans
- **Fallback**: system sans-serif
- Base text size: `15px`
- Base line height: `1.65`
- Brand name: bold serif
- Brand tagline: small uppercase text with wide tracking

### Core colors

| Token | Hex / Value | Usage |
|---|---|---|
| `--primary` | `#B85B6F` | Primary buttons, links, accents |
| `--primary-hover` | `#A44B5F` | Hover state |
| `--primary-light` | `#FCE8EC` | Soft primary surfaces |
| `--primary-subtle` | `rgba(217, 134, 152, 0.30)` | Tinted overlays |
| `--primary-gradient` | `#CA6E82` to `#DF8D7E` | Primary gradient |
| `--secondary` | `#5E3442` | Deep secondary accent |
| `--gold` | `#D49A7A` | Champagne accent |
| `--gold-deep` | `#B5697A` | Deep gold/rose accent |
| `--gold-light` | `#FADDD5` | Pale gold surface |
| `--success` | `#2F6F5E` | Success and confirmed states |
| `--success-lt` | `rgba(47, 111, 94, 0.14)` | Success tint |
| `--info` | `#8B5E6C` | Informational state |
| `--info-lt` | `#FCE8EB` | Information tint |
| `--purple` | `#8D6277` | Purple/rose secondary |
| `--purple-lt` | `#F7E6EE` | Purple surface tint |

### Page and text colors

| Token | Hex / Value | Usage |
|---|---|---|
| `--bg-page` | `#FFF0EC` | Main page background |
| `--bg-silk` | `#FCE3DF` | Silk/pale section surface |
| `--bg-card` | `rgba(255, 238, 241, 0.88)` | Frosted cards |
| `--border` | `#F2C8CE` | Standard borders |
| `--border-light` | `#F8DCE0` | Light borders |
| `--text-main` | `#4A2B36` | Main copy and headings |
| `--text-muted` | `#7C5563` | Secondary copy |
| `--text-light` | `#A57F8C` | Light/disabled copy |

### Announcement bar

The announcement strip uses a high-energy rose/red gradient:

- `#BE123C`
- `#E11D48`
- `#BE123C`
- White text
- Small full-radius promo badge

### Border radii

| Token | Value |
|---|---|
| `--r-sm` | `8px` |
| `--r-md` | `14px` |
| `--r-lg` | `20px` |
| `--r-xl` | `26px` |
| `--r-full` | `9999px` |

### Shadows

| Token | Character |
|---|---|
| `--shadow-xs` | Very subtle 1px card shadow |
| `--shadow-sm` | Small floating cards |
| `--shadow-md` | Medium cards and sticky navigation |
| `--shadow-lg` | Large menus and elevated panels |
| `--shadow-primary` | Prominent rose-accent buttons |

Shadows use dusty rose or plum color with low opacity rather than pure black.

---

## 9. Layout Patterns

- **Page shell**: centered with `1280px` maximum width and `28px` side padding.
- **Top navigation**: sticky, translucent, backdrop-blurred, and pinned below the announcement bar.
- **Brand lockup**: logo tile, Cormorant Garamond name, and uppercase tagline.
- **City selector**: compact pill control with a popup city menu.
- **Cards**: rounded `14px` to `26px` surfaces, pale borders, frosted backgrounds, and restrained shadow.
- **Buttons**: rounded, strong contrast, gradient or solid primary treatment, and hover elevation.
- **Dashboard panels**: bordered sections with status indicators and role-specific controls.
- **Responsive navigation**: CSS adapts the topbar, content grid, booking cards, and dashboards for smaller screens.

### Interactive behavior

JavaScript enhances the interface with:

- Mobile navigation
- Sticky-header state
- City selection
- Search filtering
- Modals
- Day-to-night lighting controls
- 2.5D event stage previews
- Floating decorative particles
- Scroll and parallax effects
- Live booking-status polling

---

## 10. User Experience Features

- Luxury editorial home page
- Curated celebration themes
- Decoration catalogue and category filtering
- Exact-package quick booking
- Before-event or post-event payment plans
- Event creation and decoration customization
- Real-time estimated budget and preview behavior
- Four-step booking status tracker
- Automatic decorator allocation
- Manual admin reassignment
- Decorator accept/reject and progress workflow
- Customer reviews
- City-specific concierge briefs
- Login, registration, logout, and password recovery

---

## 11. Booking Workflow

A typical booking flow is:

```text
Browse theme or decoration
  -> Quick book or create an event
  -> Select city, date, package, and payment plan
  -> System allocates a decorator
  -> Customer tracks status
  -> Decorator accepts/rejects and advances setup
  -> Payment and final completion
```

When a decorator rejects an assignment, the service logic reallocates the booking to the next available decorator.

---

## 12. Database Configuration

Default configuration in `application.properties` uses MySQL:

```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/event_planner}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

Environment variables:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

The application can also be run locally with an embedded H2 file database.

---

## 13. Running the Project

### Prerequisites

- Java 21 or newer
- Maven 3.6.3 or newer
- MySQL 8+ for the default profile

### Run with Maven and MySQL

```bash
set DB_USERNAME=root
set DB_PASSWORD=your-local-password
mvn spring-boot:run
```

Open `http://localhost:8080`.

### Run with H2

```bash
mvn clean package -DskipTests
java -jar target/event-decoration-planner-0.0.1-SNAPSHOT.jar ^
  --spring.datasource.url="jdbc:h2:file:./data/eventplanner_lux;MODE=MySQL;DATABASE_TO_LOWER=TRUE" ^
  --spring.datasource.driver-class-name=org.h2.Driver ^
  --spring.datasource.username=sa ^
  --spring.datasource.password=
```

For a port conflict, such as Oracle listening on 8080, override the server port:

```bash
java -jar target/event-decoration-planner-0.0.1-SNAPSHOT.jar ^
  --server.port=8081 ^
  --spring.datasource.url="jdbc:h2:file:./data/eventplanner_lux;MODE=MySQL;DATABASE_TO_LOWER=TRUE" ^
  --spring.datasource.driver-class-name=org.h2.Driver ^
  --spring.datasource.username=sa ^
  --spring.datasource.password=
```

---

## 14. Key Files to Modify

| Task | File |
|---|---|
| Change routes/controllers | `src/main/java/com/eventplanner/controller/` |
| Change business behavior | `src/main/java/com/eventplanner/service/impl/` |
| Change database fields | `src/main/java/com/eventplanner/entity/` |
| Change form fields | `src/main/java/com/eventplanner/dto/` |
| Change seeded data/accounts | `src/main/java/com/eventplanner/config/DataInitializer.java` |
| Change global visual colors/fonts/layout | `src/main/resources/static/css/styles.css` |
| Change animations/modals/filter behavior | `src/main/resources/static/js/app.js` |
| Change a page | `src/main/resources/templates/` |
| Change database/profile settings | `src/main/resources/application.properties` |
