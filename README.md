# EventPlaner — Luxury Event & Decoration Planning Studio

A Spring Boot 3.5 MVC + Thymeleaf full-stack web application for planning celebration events, styling custom installations in a 2.5D studio, reserving exact packages, and coordinating three-role workflows across Customers, Decorators, and Admins.

## Key Features

- **Luxury Atelier Design System**
  - Warm alabaster (`#FAF7F2`) and soft silk (`#F3EDE4`) tactile surfaces with a subtle linen-grain overlay, espresso (`#1C1917`) and brushed champagne-gold (`#C5A059`) accents, and frosted glassmorphism panels (`backdrop-filter: blur(16px)`).
  - Floating golden bokeh particle canvas, radial ambient glows, scroll-driven photography parallax, and an interactive **Day-to-Night Lighting Toggle** (`Daylight Garden` / `Candlelight Gala`) on **Celebration Themes** and **Event Planning Studio**.
  - Collapsible left sidebar navigation paired with a sticky top utility header, live animated search bar, and full-screen **Select Your City** modal.
- **Three-Role Authentication & Account Security**
  - Sign up as a **Customer** or **Decorator / Stylist** (`/signup`), sign in (`/login`), or recover access via **Forgot Password** (`/forgot-password`).
  - Strong password enforcement (minimum 8 characters with uppercase, lowercase, digit, and special symbol) with a live interactive password strength checklist.
- **Event Planning Studio & 2.5D Live Setup Preview**
  - Create, view, edit, and delete event drafts (`/events`, `/events/new`, `/events/{id}`).
  - Curate themes and add/remove individual decoration pieces with a real-time budget progress bar and an interactive **2.5D layered venue stage preview** (twinkling fairy lights, sculpted floral & balloon arch, botanical pedestals, and framed welcome easel).
- **Direct Exact-Package Booking & Flexible Payment Plans**
  - Book exact themes or single decor pieces straight from Home, Themes, or Catalogue via the **Book Exact** modal (`/bookings/quick`) without building a custom draft first.
  - Choose between **Before Event** (`0%` extra fee) and **Post Event** (`+7%` convenience surcharge) payment plans.
- **Live Booking Tracker, Decorator Allocation & Admin Console**
  - Customer booking cards (`/bookings`) show the assigned Event Manager, a 4-step live status timeline, automatic updates via `/bookings/live-status` polling, **Pay Now**, **Cancel Booking**, and **Delete** controls.
  - **Decorator Workspace** (`/decorator/dashboard`): Accept or reject assigned requests (rejected requests automatically reallocate to the next available stylist) and advance setups through `IN_PROGRESS` and `COMPLETED`.
  - **Admin Console** (`/admin/dashboard`): Scoped operations dashboard with booking allocations, decorator roster, manual decorator reassignment, and customer contact inquiries.
- **Celebration Concierge**
  - Contact brief submission (`/contact`) with interactive studio city tabs across Pune, Mumbai, Bengaluru, Delhi NCR, and Hyderabad.

## Seeded Demo Accounts

| Role | Email | Password |
| :--- | :--- | :--- |
| **Customer** | `demo@example.com` | `Demo@123` |
| **Decorator** | `decorator1@eventplaner.in` | `Decor@123` |
| **Admin** | `admin@eventplaner.in` | `Admin@123` |

*(Additional seeded decorators: `decorator2@eventplaner.in` and `decorator3@eventplaner.in`, password `Decor@123`.)*

## Requirements

- **Java 21** or newer (`pom.xml` targets Java 21)
- **Maven 3.6.3** or newer
- **MySQL 8+** (default `application.properties` profile) **or H2** (via CLI datasource arguments)

## Run with MySQL (Default)

`src/main/resources/application.properties` uses MySQL (`jdbc:mysql://localhost:3306/event_planner`) by default and respects `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` environment variables:

```bash
export DB_USERNAME=root
export DB_PASSWORD=your-local-password
mvn spring-boot:run
```

## Run with Local H2 (Zero Setup)

You can run against an embedded H2 database without starting MySQL:

```bash
mvn package -DskipTests
java -jar target/event-decoration-planner-0.0.1-SNAPSHOT.jar \
  --spring.datasource.url='jdbc:h2:file:./data/eventplanner_lux;MODE=MySQL;DATABASE_TO_LOWER=TRUE' \
  --spring.datasource.driver-class-name=org.h2.Driver \
  --spring.datasource.username=sa \
  --spring.datasource.password= \
  --spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect
```

Then open [http://localhost:8080](http://localhost:8080).

## Key Routes

| Route | Purpose |
| :--- | :--- |
| `/` | Home editorial showcase, hero booking bar & curated themes |
| `/themes` | Celebration themes with Day/Night lighting toggle & Book Exact |
| `/decorations` | Decoration catalogue with category filters & Book Exact |
| `/events`, `/events/new`, `/events/{id}` | Event list, brief creation & 2.5D Event Planning Studio |
| `/bookings` | Live 4-step booking tracker, payments & delete/cancel actions |
| `/decorator/dashboard` | Decorator workspace for accepting/rejecting & updating setups |
| `/admin/dashboard` | Admin operations console (`#allocations`, `#decorators`, `#inquiries`) |
| `/contact` | Celebration concierge brief form & city studio selector |
| `/login`, `/signup`, `/forgot-password` | Authentication, registration & password reset |

## Project Structure

```text
src/main/java/com/eventplanner
├── config          # DataInitializer (seeded users, themes & decor catalogue)
├── controller      # Spring MVC routes & role dashboards
├── dto             # Web form DTOs and bean validation rules
├── entity          # JPA entities & workflow enums
├── exception       # Not-found and global request error handling
├── repository      # Spring Data JPA repositories
├── service         # Service interfaces
│   └── impl        # Service implementations (auth, auto-allocation, bookings)
└── util            # Password hashing helper

src/main/resources
├── static/css      # Luxury Atelier design system & Day/Night themes (styles.css)
├── static/js       # Interactive bokeh, parallax, 2.5D stage, modals & live polling (app.js)
├── static/images   # Brand logo mark & local celebration photography
└── templates       # Thymeleaf views (index, themes, decorations, events, bookings, admin, decorator, auth, contact)
```
