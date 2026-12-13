# TalentBridge — Job Portal & Applicant Tracking System
**Stack:** HTML · CSS · JavaScript · Java Servlets · JSP · MySQL · JDBC

---

## Project Structure

```
talentbridge/
├── pom.xml                          ← Maven build file
├── sql/
│   └── schema.sql                   ← MySQL schema + seed data
└── src/main/
    ├── java/com/talentbridge/
    │   ├── util/DBConnection.java   ← JDBC connection helper
    │   ├── model/                   ← Model POJOs (Admin, Recruiter, etc.)
    │   ├── dao/PortalDAO.java       ← All DB operations (JDBC)
    │   └── servlet/Servlets.java    ← All Servlet endpoints
    └── webapp/
        ├── WEB-INF/web.xml          ← Deployment descriptor
        ├── css/main.css             ← Full stylesheet
        ├── js/app.js                ← Frontend JS (API calls, UI logic)
        └── index.html               ← Single-page frontend
```

---

## Database Tables

| Table          | Description                               |
|----------------|-------------------------------------------|
| `admin`        | Admin users                               |
| `recruiter`    | Recruiter accounts                        |
| `job_seekers`  | Job seeker profiles                       |
| `login`        | Login tracking                            |
| `job_listings` | Job postings by recruiters                |
| `application`  | Job applications by seekers               |
| `verification` | Company verification (admin reviews)      |
| `report`       | Job reports submitted by seekers          |

---

## Setup Instructions

### 1. Prerequisites
- Java 11+
- Apache Maven 3.6+
- Apache Tomcat 9 or 10
- MySQL 8.0+

### 2. Database Setup
```sql
-- Run in MySQL Workbench or CLI:
source /path/to/talentbridge/sql/schema.sql
```

### 3. Configure JDBC
Edit `src/main/java/com/talentbridge/util/DBConnection.java`:
```java
private static final String DB_URL  = "jdbc:mysql://localhost:3306/talentbridge?...";
private static final String DB_USER = "root";
private static final String DB_PASS = "your_password_here";  // ← change this
```

### 4. Build
```bash
cd talentbridge
mvn clean package
```
This produces `target/talentbridge-1.0.war`

### 5. Deploy to Tomcat
```bash
# Copy WAR to Tomcat webapps folder
cp target/talentbridge-1.0.war /path/to/tomcat/webapps/

# Start Tomcat
/path/to/tomcat/bin/startup.sh
```

### 6. Access
Open: **http://localhost:8080/talentbridge/**

---

## Demo Credentials

| Role       | Email                        | Password  |
|------------|------------------------------|-----------|
| Admin      | admin@talentbridge.com       | admin123  |
| Recruiter  | sarah@novatech.io            | rec123    |
| Job Seeker | alex@gmail.com               | seek123   |

---

## API Endpoints

| Endpoint        | Method | Description                     |
|-----------------|--------|---------------------------------|
| `/api/auth`     | GET    | Check session                   |
| `/api/auth`     | POST   | Login / Register / Logout       |
| `/api/admin`    | GET    | Dashboard, lists (admin only)   |
| `/api/admin`    | POST   | CRUD operations (admin only)    |
| `/api/recruiter`| GET    | My jobs, applications           |
| `/api/recruiter`| POST   | Post job, update status, verify |
| `/api/seeker`   | GET    | Browse jobs, my applications    |
| `/api/seeker`   | POST   | Apply, withdraw, report, profile|
| `/api/jobs`     | GET    | Public job search               |

---

## Key Features

### Admin
- Dashboard with platform stats
- Add / suspend / remove recruiters
- View all job seekers
- View all applications
- **Verify recruiters** using License ID, Company Email, Website
- Review & dismiss reported jobs

### Recruiter
- Dashboard with application stats
- Post / remove job listings
- View applicants per job, update status (Accept/Reject)
- Submit company verification documents
- Track verification status

### Job Seeker
- Register and build profile
- Browse & search/filter jobs
- Apply with resume link
- Track application status
- Withdraw applications
- Report suspicious jobs

---

## Production Notes
- Replace plain-text passwords with **BCrypt** (dependency included in pom.xml)
- Add **connection pooling** (HikariCP) for `DBConnection`
- Use **HTTPS** in production
- Set proper `SESSION_SECRET` in Tomcat config
- Consider adding email notifications via JavaMail
