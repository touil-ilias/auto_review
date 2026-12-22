# AutoReview

Backend in Java (Spring Boot) and PostgreSQL to manage a car catalog and user reviews.

## Tech Stack
- Java 17, Spring Boot 3.5, Spring Data JPA, Spring Security (JWT)
- PostgreSQL, Maven

## Features
- User registration and login with JWT authentication.
- Three roles: **STANDARD** (writes reviews, saves favorites, views notifications, and updates profile), **EXPERT** (can also verify reviews), and **ADMIN** (manages countries, brands, categories, and cars).
- Integration with **API Ninjas** to automatically fetch the fuel type when a car is created.
- Integration with **Brevo** to send a welcome email when a user registers.

## How to run
1. Make sure **Java 17** and **PostgreSQL** are installed, then create the `auto_review_db` database.
2. Set these environment variables in your terminal:
   - `JWT_SECRET` (a secret key at least 32 characters long, for example generated with `openssl rand -base64 48`)
   - `ADMIN_PASSWORD` (password for the default `admin@autoreview.com` account, e.g., `Admin1234!`)
   - `API_NINJAS_KEY` (optional, API key from api-ninjas.com)
   - `BREVO_API_KEY` (optional, API key from brevo.com)
   - `BREVO_SENDER_EMAIL` (optional, sender email registered on Brevo)
   
   Without the three optional variables the app starts anyway, but no welcome email is sent and the car fuel type is not filled in.
3. Start the server from the project folder:
   `./mvnw spring-boot:run`

## Testing
In the root folder you can find `AutoReview.postman_collection.json` to import into Postman with all requests ready to test.
- Ensure the `adminPassword` collection variable matches the `ADMIN_PASSWORD` environment variable (`Admin1234!`).
- Run the login requests (`Login Admin`, `Login Expert`, `Login Standard`) first to automatically populate the JWT token variables for subsequent endpoints.