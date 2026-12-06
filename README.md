# UniWorkers

## 1. Project Description
UniWorkers is a web application that connects students (Spartans) with local service providers from the same school, such as tutors, designers, programmers, writers, and photographers. Anyone can browse services without an account, and signing up with a school email is only required when a user wants to book a service. Access is limited to our school community.

## 2. Problem Being Addressed
Students who need academic or creative help often struggle to find reliable people to hire, while skilled students have no organized way to offer their services.

- Requests are scattered across Facebook groups, group chats, and word of mouth, which makes them hard to search.
- Skilled students have no portfolio, ratings, or record of past work to build trust.
- There is no standard pricing, so students are unsure what a fair rate is.
- Dealing with strangers outside the school can feel unsafe.

These issues lead to missed opportunities for workers, wasted time for clients, and a lack of trust between students.

## 3. Project Objectives
**General Objective:** To develop UniWorkers, a school-only marketplace where Spartans can easily find, hire, and review student service providers.

**Specific Objectives:**
- Allow guests to browse, search, and filter services without signing up.
- Require sign-up with a verified school email only when a user books a service.
- Let skilled students create service listings with prices, descriptions, and portfolios.
- Support the full booking process: request, acceptance, delivery, payment, and review.
- Build trust through ratings, reviews, and worker verification.
- Give administrators tools to handle reports, disputes, and inappropriate listings.

## 4. Target Users
- **Clients:** Students who want to hire a service such as tutoring, design, programming, writing, or printing.
- **Workers:** Students who offer services and want to earn from their skills. One account can be both a client and a worker.
- **Guests:** Visitors who browse listings without logging in.
- **Administrators:** School-approved staff or student officers who verify workers and manage reports.

## 5. Main Features

### 5.1 Guest Browsing
Anyone can scroll through the home feed, view service details, and read worker profiles without creating an account, similar to browsing on foodpanda or Shopee.

### 5.2 Search, Filters, and Sorting
Users can search by keyword, filter by category (Tutoring, Design, Programming, Writing, Photo & Video, Printing), and sort by rating or price.

### 5.3 School-Only Sign-Up
Sign-up and login accept only the school email domain. The sign-up prompt appears when a guest presses **Hire**, and the user returns to the same service afterward.

### 5.4 Service Listings and Worker Profiles
Each listing shows the title, description, price (fixed or hourly), category, rating, and reviews. Worker profiles show the student's course, year level, and services offered.

### 5.5 Booking Flow
Clients choose a preferred date, add notes for the worker, select a payment method (cash on meetup, GCash, or Maya), and send a booking request.

### 5.6 Order Tracking
Each order moves through clear stages: **Pending → Accepted → In progress → Delivered → Completed**. The client confirms completion before the order is closed.

### 5.7 Ratings and Reviews
After an order is completed, the client and the worker can rate and review each other. Only completed orders can be reviewed.

### 5.8 Planned Features
- In-app chat between client and worker
- Job request posting where workers send proposals
- E-wallet payments with escrow (payment released after the client confirms)
- Notifications, vouchers, and loyalty badges
- Report and dispute system
- Admin panel for verification and moderation

## 6. Technologies Used

| Technology | Purpose |
|---|---|
| Javascript, HTML, CSS | Front-end prototype (pages, styling, interactions) |
| Java | Programming language / framework for the back end |
| SQL | Database for users, services, orders, and reviews |
| TBA | Authentication and school email verification |
| TBA | Payment integration (GCash / Maya) |
| Git and GitHub | Version control and collaboration |

*Replace the placeholders above with the tools the team actually used in the project.*

## 7. Team Members and Roles

| Team Member | Role |
|---|---|
| Justin Reneir Maquiran | Project Leader & Documentation |
| Jeshreel Cuevas | System/Design Lead |
| Tristan James Bonto | Lead Programmer |

## 8. OOP Concepts Demonstrated
- **Encapsulation:** Classes group related data and behavior. For example, `WorkerCard` stores worker data and provides a `render()` method, while `AuthService` handles account operations. In the Java backend, `Order` keeps its fields private and only its own package can change its status.
- **Inheritance:** In the Java backend, `Service`, `Order`, and `Review` extend the abstract `BaseEntity` class and inherit its `id` and `createdAt`. No inheritance hierarchy is used in the frontend.
- **Abstraction:** Methods such as `render()` provide a simple way to display a screen or component without exposing its HTML markup to the rest of the application. In the backend, `BaseEntity` is an abstract class that declares `summary()` without implementing it.
- **Polymorphism:** Different screen classes provide their own `render()` method, and the app renders the selected screen through that common method name. This is JavaScript's structural, or duck-typed, approach; there is no shared screen interface or base class. In the backend, `Service`, `Order`, and `Review` each override `summary()`, and `PolymorphismDemo` calls it on a list of `BaseEntity` objects.
- **Variables and Data Types:** The code uses variables and values such as strings for names and categories, numbers for prices and ratings, booleans for verification and state, arrays for workers and categories, and objects for worker and user records.
- **Operators:** The code uses assignment, comparison, logical, arithmetic, and conditional operators to update state, filter workers, check account roles, and render UI.
- **Control Structures:** `if`/`else` branches handle user actions and account states. Loops and array iteration methods such as `filter()` and `map()` select and render workers, categories, and tabs.
- **Methods:** Methods such as `draw()`, `onClick()`, `render()`, `login()`, and `toggle()` define actions performed by the app's classes.
- **Arrays:** `WORKERS` stores the sample worker listings, `CATEGORIES` stores service categories, and `TABS` stores navigation items.
- **Classes and Objects:** The frontend defines classes such as `App`, `HomeScreen`, `WorkerCard`, `AuthService`, and `ThemeManager`, then creates objects from them to run the application. The backend defines classes such as Service, Order, and Review.
- **Constructors:** Class constructors initialize objects, such as setting up the app's services and components or assigning worker data to a `WorkerCard`.
- **Exception Handling:** Services throw errors for invalid account actions, and try/catch blocks display those errors to the user through toast messages. The Java backend also throws errors for invalid actions, such as hiring your own service or skipping an order stage.

## 9. Instructions for Running the Program
Open the repository's `index.html` in VS Code and choose **Open with Live Server**. The frontend uses browser-native JavaScript modules, so no npm install or backend is needed.

The home feed, category filters, theme switch, account, settings, dashboard, and admin screens are implemented.

### Demo accounts

- Create a student or worker account from the Account tab. Accounts and profiles are saved in this browser.
- Demo admin login: `admin@school.edu` / `admin123`.
- The current login is a frontend prototype using browser storage; it is not connected to PostgreSQL or secure enough for production. Do not reuse real passwords.

## 10. Sample Screenshots
![image alt](https://raw.githubusercontent.com/collegemaki/UniWorker/0b8839407a79399a988019cfb7769e1b4faae02b/Screenshots.png)

## 11. Known Limitations
- The sample listings, along with their ratings and review counts, are demonstration data. Sample workers have no accounts, so their orders are moved forward with the Demo: next step button.
- Chat, payments, notifications, and reports and disputes are not implemented. Choosing GCash or Maya only records the payment method.
- Accounts, services, orders, reviews, and admin verification are stored in the browser and are not shared across browsers or devices.
- The Java backend stores data in memory and is not connected to the frontend or to SQL.
- The school-email requirement described in the project goals is not enforced during frontend registration. The backend checks for @school.edu, but it is not connected to the frontend.
- There is no automated test suite. The backend has a smoke test that is run manually.

## 12. Future Improvements
- Connect the frontend to a completed Java backend and PostgreSQL database so accounts, profiles, services, and other application data persist securely.
- Implement server-side authentication, secure password hashing, session management, authorization, and school-email verification. Remove the hard-coded demo administrator credentials before deployment.
- Allow workers to create and manage service listings, prices, descriptions, portfolios, and availability.
- Add service detail pages and worker profiles, and return guests to the selected service after signing in to hire.
- Implement the full booking process, including preferred dates, notes, worker acceptance, order status updates, delivery, completion confirmation, and cancellation.
- Add payment handling for cash, GCash, and Maya. Any e-wallet or escrow integration should be securely implemented and tested.
- Let workers review their clients in the app and show review comments on listings.
- Add in-app messaging, job requests and worker proposals, notifications, and report/dispute workflows.
- Connect the admin panel to real data and support persistent worker verification, report review, and moderation.
- Save user settings such as theme, notification preferences, and profile visibility.
- Expand search and filtering to include sorting by rating and price and all planned service categories.
- Add automated unit, integration, and end-to-end tests for account, search, booking, order, payment, and administrative workflows.
- Improve accessibility, responsive layouts, input validation, error handling, and documentation as the application grows.

## 13. Project Contributors

| Name | Contribution |
|---|---|
| Justin Reneir Maquiran | Led the team and wrote the project documentation, including the README and presentation materials. |
| Jeshreel Cuevas | Designed the system, the screens, and the database schema. |
| Tristan James Bonto | Programmed the Java backend and the frontend logic. |
