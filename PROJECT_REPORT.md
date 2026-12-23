# Project Report – College Admission Management System

**Task ID:** JV-ED-005  
**Student Code:** DAS-JV-ED-005  
**Company:** Data Alcott Systems  
**Internship:** Free Java Full Stack Internship Online  

---

## 1. Architecture

The application follows a classic **Spring MVC** layered architecture:

```
Browser (Thymeleaf views)
        ↓
   Controllers (request mapping, form binding)
        ↓
   Services (business rules, transactions)
        ↓
   Repositories (Spring Data JPA)
        ↓
   Database (H2 / MySQL)
```

- **Security:** Spring Security with form login, BCrypt password encoding, and role-based authorization (`ROLE_APPLICANT`, `ROLE_ADMIN`).
- **ORM:** Hibernate / JPA with `ddl-auto=update` for schema evolution.
- **Templates:** Server-side rendering with Thymeleaf and Spring Security extras for conditional UI.

---

## 2. Technology Stack

| Layer | Technology |
|-------|------------|
| Language | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Security | Spring Security |
| Persistence | Spring Data JPA + Hibernate |
| Database | MySQL 8 (prod) / H2 (demo) |
| View | Thymeleaf |
| Build | Maven |
| PDF | iText 5.x (admission letters) |
| Validation | Bean Validation (Jakarta) |

---

## 3. Features Implemented

### Core Features
1. **User Authentication** – Registration, login, logout; roles Applicant and Admin.
2. **Online Application Form** – Full form with course selection, qualification, percentage, extra-curricular score.
3. **Document Upload & Verification** – Multipart upload (marksheet, ID, photo, etc.); admin verify/reject with remarks.
4. **Application Status Tracking** – PENDING → VERIFIED → ACCEPTED / REJECTED / WAITLISTED → ENROLLED.
5. **Merit List Generation** – Score-based ranking, seat allocation, waitlist population.
6. **Course Management** – CRUD-style listing with seats and fees.
7. **Fee Payment** – Simulated payment gateway; records transaction and marks application ENROLLED.
8. **Admission Letter** – PDF generation via iText for accepted applicants.

### Bonus Features
- Seat allocation & waitlist management  
- Admin analytics dashboard (counts, fees collected)  
- Applicant dashboard  
- Scholarship catalog  

---

## 4. Database Design

Key entities and relationships:

- **User** 1—N **Application**
- **Course** 1—N **Application**
- **Application** 1—N **Document**
- **Application** 1—N **Payment**
- **Application** 1—1 **AdmissionLetter**
- **Application** / **Course** → **MeritList**, **Waitlist**

Foreign keys enforce referential integrity. Enums are stored as strings for readability (`ApplicationStatus`, `PaymentStatus`, `UserRole`).

---

## 5. Merit Calculation Logic

Configured weights (default):

- Qualification: 40%  
- Percentage: 40%  
- Extra-curricular: 20%  

Qualification is mapped to a 0–100 score (e.g. Post-Grad = 100, Graduation = 90, 10+2 = 70).  

Final score:

```
score = Wq×(qual/100) + Wp×(percentage/100) + We×(min(extra,100)/100)
```

Applications for a course are sorted by score (descending). The top `total_seats` candidates receive status **SELECTED / ACCEPTED**; remaining candidates are **WAITLISTED** with a wait-rank.

---

## 6. How to Run & Demo Accounts

```bash
mvn spring-boot:run
# → http://localhost:8080
```

| Role | Email | Password |
|------|-------|----------|
| Admin | admin@college.edu | admin123 |
| Applicant | john.smith@email.com | password123 |

For MySQL, update `application.properties` (see README).

---

## 7. Conclusion

The system delivers a complete, working college admission workflow suitable for internship demonstration: apply, upload documents, admin review, merit ranking, payment, and letter generation. The codebase follows Spring Boot best practices (layered design, constructor injection, transactional services) and is ready for GitHub submission, screenshots, and a short demo video.
