# EventPlaner

EventPlaner is a Spring Boot MVC application for planning celebrations, reserving decoration packages and coordinating decorators. Thymeleaf renders the interface on the server. MySQL stores the application data.

## Run locally with Docker

Install Docker Desktop or Docker Engine with Compose, then run from the project directory.

```sh
docker compose up --build
```

Open [http://localhost:8080](http://localhost:8080). Compose starts MySQL, waits for its health check, then starts the application. The database persists in the `mysql-data` volume.

To stop the containers, run `docker compose down`. Adding `-v` also deletes the database volume and its data.

For local overrides, copy `.env.example` to `.env` and edit the values. The default database passwords and demo accounts are for local use only. Keep `.env` out of version control.

## Demo accounts

Compose enables sample data by default. These accounts are created only when the corresponding records are missing.

| Role | Email | Password |
| --- | --- | --- |
| Customer | `demo@example.com` | `Demo@123` |
| Decorator | `decorator1@eventplaner.in` | `Decor@123` |
| Admin | `admin@eventplaner.in` | `Admin@123` |

Two more decorators use `decorator2@eventplaner.in` and `decorator3@eventplaner.in` with the same decorator password. Set `DEMO_ENABLED=false` to skip sample data initialization on startup. This does not remove existing records.

## Demonstration flow

1. Sign in as the customer. Create an event, add decoration items and request a booking, or reserve a collection from the catalogue.
2. Sign in as the assigned decorator. Accept the request and advance the setup status. Declining routes the request to the next available decorator.
3. Open the customer’s bookings to see the status update. The admin console supports reassignment and viewing contact inquiries.

Payment is a **local simulation** that marks a booking as paid. No payment gateway is connected. The post-event plan adds a 7% surcharge to the quoted amount.

## Password recovery

Email delivery requires an SMTP server. Set `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME` and `MAIL_PASSWORD` in `.env` before starting Compose. The reset code expires after ten minutes and is held in application memory. Restarting the app invalidates outstanding codes.

## Architecture

| Layer | Responsibility |
| --- | --- |
| MVC controllers | Handle routes, form validation, session access and redirects |
| Services | Apply event and booking rules inside transactions |
| Spring Data repositories | Persist entities and fetch relationships required by views |
| Thymeleaf and static assets | Render pages, responsive styling and browser interactions |
| MySQL | Store users, themes, events, decoration selections and bookings |

The application uses BCrypt password hashes, session cookies and CSRF tokens for form submissions. Booking transitions are validated in the service layer. Event and booking actions also check the caller’s role and ownership.

Event edits and booking requests take a database write lock on the event. Booking updates lock the booking row before changing its state. This prevents simultaneous requests from processing the same record independently. A lock conflict returns HTTP 409 so the caller can reload and retry.

Only unpaid pending or cancelled bookings can be deleted. Paid bookings cannot be cancelled until a refund workflow is available. Completed and cancelled bookings cannot be reassigned.

## Tests and build

The Docker build runs `mvn verify`. To run tests in a disposable build container without installing Java or Maven on the host, build the image with `docker compose build app`. Tests use an isolated H2 database. To run them locally with Java 21 and Maven, use `mvn test`.

## Configuration and deployment scope

The Compose setup is intended for local demonstrations. For an internet-facing deployment, disable demo data, provision strong secrets, terminate TLS and enable secure cookies. Replace Hibernate’s automatic schema updates with reviewed migrations and configure backups. The in-memory reset-code store and simulated payments require additional work for a multi-instance production deployment.
