# Classroom Funds

**A classroom fund management system for college classes.** Class representatives record expenses and contributions, faculty advisors or a second representative review requests, and students can see the class balance, budget categories, and transaction history.

This is a learning project. It records simulated funds only; it does not accept payments, connect to a bank, or hold real student money.

## Features
- One virtual fund per class, with a class code and opening budget
- Roles for administrators, class representatives, advisors, and students
- Expense requests with category, amount, reason, and optional PDF/JPG/PNG receipt
- Review queue with approve/reject decision, reviewer identity, timestamp, and optional note
- Self-approval prevention and class-level authorization checks
- Class contributions recorded as ledger entries
- Category budgets with 80% usage warnings and overspend prevention
- Append-only application ledger: approved spending creates a negative ledger entry; rejected/pending requests do not change the balance
- Available balance reconciled from opening budget, contributions, and approved expenses
- Expense and ledger history visible to class users
- Monthly ledger CSV download
- Admin audit history for account, class, contribution, budget, and expense review actions
- Password hashing with BCrypt; receipt upload size/type limits and per-class access checks
- Responsive web interface built with Spring Boot and Thymeleaf

## Technology
- Java 17
- Spring Boot, Spring MVC, Thymeleaf, Spring Security
- Spring Data JPA / Hibernate
- MySQL 8+
- Maven

## Run with Docker Compose
1. Install Docker Desktop or Docker Engine with the Compose plugin.
2. Copy `.env.example` to `.env` and replace the database and administrator passwords with unique values. Keep `.env` private; it is ignored by Git.
3. Start the app and database:

```bash
docker compose up --build
```

Open http://localhost:8080 and sign in with the administrator username and password from `.env`. On its first start, the app creates the demo class and demo representative, advisor, and student accounts. Their credentials are listed below.

To stop the services, press Ctrl+C. Run `docker compose down` to stop them later. Database and receipt data remain in named volumes; `docker compose down -v` permanently deletes those volumes.

## Run with Maven
1. Install JDK 17+, Maven 3.8+, and MySQL 8+.
2. Create the database:

```sql
CREATE DATABASE classroom_funds CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. Configure the connection and first administrator with environment variables:

```bash
export DB_URL='jdbc:mysql://localhost:3306/classroom_funds?useSSL=false&serverTimezone=UTC'
export DB_USERNAME='root'
export DB_PASSWORD='your-local-mysql-password'
export ADMIN_USERNAME='admin'
export ADMIN_PASSWORD='Use-A-Unique-Local-Password'
```

On Windows PowerShell, use `$env:NAME='value'` for each variable.

4. Start the application:
```bash
mvn spring-boot:run
```
5. Open http://localhost:8080.

The first launch creates one demo class, an administrator, sample budget categories, and demo accounts. The default local-only credentials are:

| Role | Username | Password |
|---|---|---|
| Administrator | admin | ChangeMe123! |
| Class representative | demo_rep | DemoRep123! |
| Faculty advisor | demo_advisor | DemoAdvisor123! |
| Student | demo_student | DemoStudent123! |

Bootstrap users are created only when the user table is empty. Remove demo accounts and use unique passwords before deploying. Do not use the demo accounts or fictional sample records for real student data.

## Basic workflow
1. Sign in as admin and create class accounts from Admin. Create additional class funds if needed.
2. Sign in as the class representative and record contributions or submit an expense.
3. Sign in as a different representative or advisor to approve or reject it.
4. Sign in as a student to view the balance, category spending, decisions, and ledger.

Receipt files are stored under `uploads/receipts` by default. Set `RECEIPTS_DIR` to change the location. Keep this directory private and back it up only as allowed by your institution.

## Project layout
```text
src/main/java/edu/campus/funds/
├── domain/       JPA entities and workflow enums
├── repo/         Data access
├── security/     Login, role mapping, and current-user access
├── service/      Fund rules, ledger writes, account setup, and receipt storage
└── web/          Server-rendered page routes
src/main/resources/
├── templates/    Login, dashboard, expense form, admin pages
├── static/css/   Responsive interface styles
└── application.properties
```

## Controls and limitations
- Ledger rows are never edited or deleted through application workflows. The balance is calculated from ledger entries rather than maintained as a separate mutable number. Database administrators could still modify stored data; this is not cryptographic or tamper-proof audit storage.
- Approval is a single review step. The reviewer cannot be the requester. The implementation permits an advisor or a different representative to review representative requests.
- This version supports one class assignment per user. It does not model a student's membership in several classes.
- Admins create users with a temporary password, but password reset/change and email notifications are not implemented yet.
- The CSV download exports the current month's ledger rows. It contains no payment credentials.
- Use fictional data for a public demo. Do not upload real receipts or sensitive student information without college approval and appropriate security review.

## Build check
GitHub Actions packages the app on pushes and pull requests to `main`. The workflow compiles the application; the repository does not yet include automated application tests.

## Render deployment
The root `render.yaml` Blueprint configures a free Docker web service and a Render Postgres database in Singapore. It generates a private administrator password and omits the predictable demo role accounts. Use the admin account to create class representatives, advisors, and students after the first deploy.

Render's free Postgres database expires 30 days after creation, and its free web service can spin down when idle. Uploaded receipts use temporary storage on the free web service and can disappear after a restart or deploy. Upgrade or attach external persistent storage before relying on this for long-term records. Do not store real funds or sensitive student data in this demo deployment.
