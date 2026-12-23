# College Admission Management System

**Task ID:** JV-ED-005  
**Student Code:** DAS-JV-ED-005  
**Domain:** Education & Administration – College Admission Management  
**Company:** Data Alcott Systems  
**Internship:** Free Java Full Stack Internship Online  
**Technology:** Spring Boot · Hibernate / JPA · MySQL (or H2) · Thymeleaf · Spring Security

---

## Project Overview

A complete college admission management platform that covers:

- User authentication (Applicant & Admin) with role-based access
- Online application form with validation
- Document upload & admin verification
- Application status tracking
- Merit list generation with ranking & waitlist
- Course / program management
- Simulated fee payment integration
- Admission letter PDF generation
- Applicant & Admin dashboards
- Scholarship listing

---

## Features Implemented

### Core
| Feature | Status |
|---------|--------|
| User Authentication (Applicant & Admin) | ✅ |
| Online Application Form | ✅ |
| Document Upload & Verification | ✅ |
| Application Status Tracking | ✅ |
| Merit List Generation | ✅ |
| Course & Program Management | ✅ |
| Fee Payment (simulated gateway) | ✅ |
| Admission Letter Generation (PDF) | ✅ |

### Bonus
| Feature | Status |
|---------|--------|
| Seat Allocation & Waitlist | ✅ |
| Application Analytics Dashboard | ✅ |
| Applicant Dashboard | ✅ |
| Scholarship Management (listing) | ✅ |

---

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.5**
- **Spring Security** (BCrypt + form login + role-based access)
- **Spring Data JPA / Hibernate**
- **Thymeleaf** (+ Spring Security extras)
- **MySQL** (production) / **H2** (default for instant demo)
- **iText** – admission letter PDF
- **Maven**

---

## Project Structure

```
src/main/java/com/admission/
├── AdmissionApplication.java
├── config/          SecurityConfig, WebConfig, DataInitializer
├── controller/      Auth, Application, Course, Document, MeritList, Payment, Admin, Dashboard
├── model/           User, Course, Application, Document, MeritList, Payment, ...
├── repository/      JPA repositories
├── service/         Business logic
├── util/            ApplicationStatus, PaymentStatus, ScoreCalculator, UserRole
└── dto/
src/main/resources/
├── templates/       Thymeleaf HTML pages
├── static/css/      style.css
└── application.properties
```

---

## Database Schema

| Table | Description |
|-------|-------------|
| users | Applicant & Admin accounts |
| courses | Programs with seats & fees |
| applications | Submitted applications |
| documents | Uploaded files + verification |
| merit_list | Ranked merit entries |
| payments | Fee transactions |
| admission_letters | Generated PDF letters |
| waitlist | Waitlisted applicants |
| scholarships | Scholarship catalog |
| application_notes | Admin notes |

---

## Merit Score Calculation

```
Score = (Wq × QualScore) + (Wp × Percentage) + (We × ExtraCurricular)
```

Default weights (configurable in `application.properties`):

- Qualification: **40%**
- Percentage: **40%**
- Extra-curricular: **20%**

Qualification mapping:

| Qualification | Score |
|---------------|-------|
| Post-Grad / Masters | 100 |
| Graduation / B.Tech / BBA | 90 |
| Diploma | 80 |
| 10+2 / Intermediate | 70 |
| Other | 60 |

Applicants are sorted by score descending. Top N (total seats) are **SELECTED**; rest go to **WAITLIST**.

---

## How to Run

### Prerequisites
- JDK 17+
- Maven 3.8+
- (Optional) MySQL 8 for production DB

### Quick start (H2 – no MySQL needed)

```bash
cd college-admission-management
mvn spring-boot:run
```

Open: **http://localhost:8080**

H2 Console: **http://localhost:8080/h2-console**  
- JDBC URL: `jdbc:h2:file:./data/admission_db`  
- User: `sa` / Password: *(empty)*

### MySQL setup

1. Create database:
   ```sql
   CREATE DATABASE admission_db;
   ```
2. Edit `src/main/resources/application.properties`:
   - Comment out H2 settings
   - Uncomment MySQL settings and set username/password
3. Run: `mvn spring-boot:run`

### Demo accounts (auto-seeded)

| Role | Email | Password |
|------|-------|----------|
| Admin | admin@college.edu | admin123 |
| Applicant | john.smith@email.com | password123 |
| Applicant | sarah.j@email.com | password123 |
| Applicant | lisa.a@email.com | password123 |

---

## Default Flow for Demo / Video

1. Login as **admin@college.edu** / **admin123**
2. Open **Admin Dashboard** – view stats & applications
3. Open an application → update status / verify documents
4. **Merit List** → select course → **Generate**
5. Logout → login as **john.smith@email.com** / **password123**
6. View dashboard → open application → upload document → pay fee (if accepted)
7. Register a new applicant and submit a fresh application

---

## Submission Checklist Mapping

- [x] Spring Boot project setup
- [x] Entity classes with relationships
- [x] Spring Security (Applicant & Admin)
- [x] Online application form
- [x] Document upload & verification
- [x] Course management
- [x] Merit list generation & ranking
- [x] Fee payment integration (simulated)
- [x] Admission letter PDF generation
- [x] Application status tracking
- [x] Dashboard & analytics
- [x] Responsive UI
- [x] README with setup instructions
- [x] Sample data (DataInitializer)
- [ ] Live demo deploy (AWS / Render / Railway – student)
- [ ] YouTube demo video (student)
- [ ] Screenshots (student)
- [ ] Project report 2–3 pages (student)

---

## Sample SQL (MySQL)

See `admission_db.sql` for schema + sample data export template.

---

## Task Reference

- Task: College Admission Management  
- Task ID: **JV-ED-005**  
- Company: Data Alcott Systems – [www.dataalcott.com](https://www.dataalcott.com)  
- Portal: [freeinternships.in](https://www.freeinternships.in)

---

## License

Built for educational / internship submission purposes.
