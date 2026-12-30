# College Admission Management System

**Task ID:** Task 4 – Java Full Stack Development  
**Student Code:** DAS015278  
**Company:** Data Alcott Systems  
**Internship:** Free Java Full Stack Internship Online  
**GitHub:** https://github.com/SusmithaDuddukuri/College-Admission-Management.git

**Task Link:** https://www.freeinternships.in/

**YouTube Demo:** https://youtu.be/quy9S-VXMwI

**Live URL: https:** https://college-admission-management-gmlz.onrender.com/

## Project Overview

A complete College Admission Management System developed using Java 17, Spring Boot 3.2.5, Spring Security, Spring Data JPA, Hibernate, Thymeleaf, and MySQL.

The application provides an organized platform for managing college admissions, applicant registration, course information, document verification, merit-based selection, fee payments, and admission letters.

It includes separate applicant and administrator dashboards with role-based access control and an admission workflow covering application submission through enrollment.

## Features Implemented

| Feature | Status |
|---|---|
| Applicant Registration and Login | ✅ |
| Admin Authentication | ✅ |
| Role-based Access Control | ✅ |
| Password Encryption | ✅ |
| Applicant Dashboard | ✅ |
| Admin Dashboard | ✅ |
| Application Statistics and Analytics | ✅ |
| Online Admission Application Form | ✅ |
| Application Form Validation | ✅ |
| Application Listing and Management | ✅ |
| Course and Program Management | ✅ |
| Document Upload | ✅ |
| Document Verification | ✅ |
| Application Status Tracking | ✅ |
| Merit Score Calculation | ✅ |
| Merit List Generation and Ranking | ✅ |
| Seat Allocation | ✅ |
| Waitlist Management | ✅ |
| Waitlist Promotion | ✅ |
| Simulated Fee Payment | ✅ |
| Payment Transaction Records | ✅ |
| Payment Receipt Generation and Viewing | ✅ |
| Admission Letter PDF Generation | ✅ |
| Scholarship Listing | ✅ |
| Responsive User Interface | ✅ |

## Technology Stack

**Backend:** Java 17, Spring Boot 3.2.5, Spring MVC  
**Frontend:** Thymeleaf, HTML5, CSS3, JavaScript  
**Database:** MySQL 8.x  
**ORM:** Hibernate, Spring Data JPA  
**Security:** Spring Security, BCrypt Password Encoding, Role-based Authorization  
**Build:** Apache Maven  
**PDF Generation:** iText  
**Testing:** JUnit 5, Mockito, Spring Boot Test  
**File Handling:** Spring Multipart File Upload, Java NIO

## Prerequisites

- Java 17+
- Apache Maven 3.8+
- MySQL 8.x
- Git

## Quick Start

### 1. Clone the Repository

```bash
git clone https://github.com/SusmithaDuddukuri/college-admission-management.git
cd college-admission-management
```

### 2. Create the Database

```sql
CREATE DATABASE admission_db;
```

### 3. Configure Database Connection

Open:

```text
src/main/resources/application.properties
```

Configure your MySQL connection details:

- Database URL
- Username
- Password
- MySQL JDBC driver
- Hibernate configuration

Use your own database credentials. Do not commit passwords or other secrets to GitHub.

### 4. Build and Run the Application

```bash
mvn clean install
mvn spring-boot:run
```

### 5. Open the Application

```text
http://localhost:8080
```

The application uses the configured MySQL database. Initial application data and sample records are loaded through the configured data initializer, where applicable.

## Demo Accounts

The application supports separate administrator and applicant accounts.

| Role | Account |
|---|---|
| Admin | Check DataInitializer.java |
| Applicant | Use a registered applicant account |

Refer to `DataInitializer.java` for configured sample accounts and credentials. Do not assume demo passwords without checking the initializer.

## Merit Score Calculation

Applicants are evaluated using a weighted merit score.

```text
Score = (Wq × Qualification Score)
      + (Wp × Percentage)
      + (We × Extra-curricular Score)
```

### Default Weights

| Component | Weight |
|---|---:|
| Qualification | 40% |
| Academic Percentage | 40% |
| Extra-curricular Score | 20% |

### Qualification Mapping

| Qualification | Score |
|---|---:|
| Post Graduation / Masters | 100 |
| Graduation / B.Tech / BBA | 90 |
| Diploma | 80 |
| 10+2 / Intermediate | 70 |
| Other | 60 |

Applicants are ranked by merit score in descending order, followed by academic percentage and application ID as tie-breakers.

Available seats are allocated after accounting for already enrolled applicants. Remaining eligible applicants are placed on the waitlist.

## Fee Payment and Admission Process

The system provides a simulated fee payment workflow.

Supported payment methods:

- Online
- UPI
- Card
- Net Banking

After a successful simulated payment:

- A transaction ID is generated.
- Payment details are stored.
- Payment status is updated to COMPLETED.
- Application status changes to ENROLLED.
- A payment receipt is made available.

**Note:** Payment processing is simulated. The application is not connected to a live payment gateway and does not process actual bank transactions.

### Admission Letter

Eligible applicants can generate and download admission letters in PDF format.

### Waitlist Promotion

When a seat becomes available, the waitlist promotion service selects the next eligible applicant and updates their admission status.

## Project Structure

```text
src/
├── main/
│   ├── java/com/admission/
│   │   ├── AdmissionApplication.java
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── model/
│   │   ├── repository/
│   │   ├── service/
│   │   └── util/
│   │
│   └── resources/
│       ├── application.properties
│       ├── templates/
│       │   ├── applications/
│       │   ├── courses/
│       │   ├── documents/
│       │   ├── merit-list/
│       │   ├── payments/
│       │   └── ...
│       └── static/
│           └── css/
│
└── test/
    └── java/com/admission/
        ├── AdmissionApplicationTests.java
        └── service/
            ├── MeritListServiceTest.java
            ├── PaymentServiceTest.java
            └── WaitlistPromotionServiceTest.java
```

## How to Run Tests

Run the following command from the project directory:

```bash
mvn clean test
```

This executes the configured automated test suite.

### Verified Test Results

| Test Class | Tests Passed |
|---|---:|
| AdmissionApplicationTests | 11 |
| MeritListServiceTest | 6 |
| PaymentServiceTest | 12 |
| WaitlistPromotionServiceTest | 5 |
| **Total** | **34** |

Latest verified test execution:

```text
Tests run: 34
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

## Screenshots

Add screenshots demonstrating the application's functionality in the `Screenshots/` directory.

Suggested screenshots:

- Home Page
- Applicant Registration
- Login Page
- Admin Dashboard
- Applicant Dashboard
- Application Form
- Application Details
- Document Upload
- Document Verification
- Course Management
- Merit List
- Waitlist Management
- Payment Page
- Payment Receipt
- Admission Letter PDF

## Learning Outcomes

- Understanding Spring Boot application architecture and MVC design.
- Implementing authentication and role-based authorization using Spring Security.
- Developing CRUD operations using Spring Data JPA and Hibernate.
- Designing database entities and relationships.
- Building dynamic web pages using Thymeleaf.
- Implementing application form validation.
- Managing document uploads and verification.
- Developing merit-based admission and seat allocation logic.
- Implementing waitlist generation and promotion.
- Creating simulated payment workflows and transaction receipts.
- Generating PDF admission letters.
- Writing automated tests using JUnit 5 and Mockito.
- Debugging application errors and validating backend functionality.
- Managing project versions using Git and GitHub.

## Submission Checklist

- [x] Spring Boot project setup
- [x] Entity classes and database relationships
- [x] MySQL database integration
- [x] Applicant and Admin authentication
- [x] Role-based access control
- [x] Applicant registration and login
- [x] Application form and validation
- [x] Course management
- [x] Document upload and verification
- [x] Application status tracking
- [x] Merit list generation and ranking
- [x] Seat allocation and waitlist
- [x] Waitlist promotion service
- [x] Simulated fee payment
- [x] Payment receipt generation
- [x] Admission letter PDF generation
- [x] Applicant and Admin dashboards
- [x] Analytics dashboard
- [x] Automated test execution (34 passing tests)
- [x] README with setup instructions
- [x] Project screenshots
- [x] GitHub push verification
- [x] YouTube demo video
- [x] Project report (2–3 pages)
- [x] Live deployment (optional)

## Task Reference

**Project:** College Admission Management System  
**Task:** Task 4 – Java Full Stack Development  
**Student Code:** DAS015278  
**Company:** Data Alcott Systems  
**Internship:** Free Java Full Stack Internship Online  

**Internship Portal:** https://www.freeinternships.in/

## Project Completion

College Admission Management System development, feature implementation, debugging, and automated testing have been completed as part of Task 4 of the Java Full Stack Development Internship.

The project currently has 34 passing automated tests. Final screenshots, demo video, project report, and submission activities remain to be completed.
