# LoanDesk — Instant Loan Eligibility & EMI Calculator.

 LoanDesk is an educational prototype that calculates monthly EMIs and assesses loan affordability based on the applicant’s income. It is intended for              demonstration and should be used with fictional applicant data.
 
## Problem statement
  
Manually calculating loan affordability can slow down application evaluation. LoanDesk calculates the estimated monthly installment (EMI), compares it with the applicant’s monthly income, and classifies the application as auto approved, manual review, or auto rejected. It saves each application and its result for later reference.

## Features

- Submit a loan application and receive the EMI, debt-to-income ratio, total payable, total interest, decision, and decision reason.
- Validate applicant information and loan terms in React and on the server.
- Review the full portfolio with summary counts, search by applicant name or ID, filter by status, and open individual applications.
- Store applications across backend restarts using an embedded H2 file.
- Display currency in Indian Rupees with Indian digit grouping.

## Technology stack and architecture

The interface uses React, Vite, JavaScript, Fetch, and plain CSS. The REST service uses Java 17, Spring Boot 3, Maven, Spring Web, Spring Validation, Spring Data JPA, Lombok, and H2. JUnit and Spring MockMvc run the backend tests.

```text
React form and dashboard
    → Fetch → Controller and request validation
             → Loan service and calculator
                → Spring Data JPA repository
                   → Embedded file-based H2
```

The controller handles HTTP. Request and response DTOs define the API. The service calculates the result, maps it to a response, and manages persistence through the repository. The entity maps the saved record, the enum defines the three statuses and their reasons, and the web configuration and exception handler provide CORS and API errors.

```text
loan-origination-system/
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── services/
│   │   ├── styles/
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── .env.example
│   ├── index.html
│   ├── package.json
│   ├── package-lock.json
│   └── vite.config.js
├── backend/
│   ├── .mvn/wrapper/maven-wrapper.properties
│   ├── src/main/java/com/example/loan/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── enums/
│   │   ├── exception/
│   │   ├── repository/
│   │   └── service/
│   ├── src/main/resources/application.properties
│   ├── src/test/
│   ├── pom.xml
│   ├── mvnw
│   └── mvnw.cmd
├── .gitignore
└── README.md
```

## Calculations and decisions

- Let `P` be the principal, `R = annual interest percentage / 1200` be the monthly rate, and `N` be the term in months.
- For a positive rate, `EMI = P × R × (1 + R)^N / ((1 + R)^N − 1)`.
- At zero interest, `EMI = P / N`.
- `DTI = EMI / monthly income × 100`. The model assumes the applicant has no other monthly debt.
- `Total payable = EMI × N`, using the EMI before rounding. `Total interest = total payable − P`.

| Unrounded DTI | Decision |
| --- | --- |
| At most 40% | `AUTO_APPROVED` |
| Greater than 40% and at most 50% | `MANUAL_REVIEW` |
| Greater than 50% | `AUTO_REJECTED` |

The service expresses the EMI as a fraction. Comparing the DTI numerator with the denominator multiplied by each threshold avoids rounding before the decision. Display values are rounded half up to two decimals, so displayed DTI can appear to fall on a threshold even though the exact result is just above it. The displayed EMI multiplied by the tenure can also differ slightly from the total shown.

## Windows setup

1. Extract the ZIP and open the `loan-origination-system` folder.
2. Install a Java 17 JDK. Set `JAVA_HOME` to its installation folder and add its `bin` directory to your PATH. Check with `java -version`.
3. Install Node.js 22.12+ or use an active newer LTS. Check with `node --version` and `npm.cmd --version`.
4. An internet connection is needed for the first download of dependencies. The Apache Maven Wrapper is included. An installed Maven also works. H2 runs inside Spring Boot and needs no separate installation.

Open two PowerShell terminals at the extracted project root.

**Terminal 1**

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

**Terminal 2**

```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```

Open [LoanDesk](http://localhost:5173). The API listens on `http://127.0.0.1:8081`. The backend allows localhost and 127.0.0.1 origins on the Vite development port 5173 and preview port 4173. For another local origin, set `APP_FRONTEND_ORIGINS` to a comma-separated allowlist before starting Spring Boot. Use `frontend/.env.example` as a reference if you need to set `VITE_API_BASE_URL` in a local `.env.local` file.

For a production build and local preview, run `npm.cmd run build` and then `npm.cmd run preview` from `frontend`. Keep the backend running in the other terminal.

## REST API examples

| Method | Path | Success |
| --- | --- | --- |
| POST | `/api/loans` | `201 Created` with an application and a `Location` header |
| GET | `/api/loans` | `200 OK` with all applications, newest first |
| GET | `/api/loans/{id}` | `200 OK` with the matching application |
| GET | `/api/loans?status=AUTO_APPROVED` | `200 OK` with matching applications |
| GET | `/api/loans/stats` | `200 OK` with counts for the entire portfolio |

### Submit an application

```powershell
$base = 'http://127.0.0.1:8081/api/loans'
$body = @{
    applicantName = 'Sample Applicant'
    email = 'sample@example.test'
    loanAmount = 40000
    monthlyIncome = 10000
    tenureMonths = 10
    annualInterestRate = 0
} | ConvertTo-Json
$application = Invoke-RestMethod -Method Post -Uri $base -ContentType 'application/json' -Body $body
$application
```

A sample response follows. The server assigns the ID and UTC timestamp.

```json
{
  "id": 1,
  "applicantName": "Sample Applicant",
  "email": "sample@example.test",
  "loanAmount": 40000,
  "monthlyIncome": 10000,
  "tenureMonths": 10,
  "annualInterestRate": 0,
  "monthlyEmi": 4000.00,
  "dtiPercentage": 40.00,
  "totalPayable": 40000.00,
  "totalInterest": 0.00,
  "status": "AUTO_APPROVED",
  "reason": "The monthly EMI is 40% of monthly income or less.",
  "submittedAt": "2026-12-01T05:30:00Z"
}
```

Names are required and limited to 120 characters. Email is required and limited to 254 characters. Positive monetary inputs accept up to 12 integer digits and two decimal places. Tenure ranges from 1 to 600 whole months. A non-negative annual rate accepts up to four integer digits and four decimal places.

### List, filter, look up, and count applications

```powershell
Invoke-RestMethod $base
Invoke-RestMethod "$base/$($application.id)"
Invoke-RestMethod "${base}?status=AUTO_APPROVED"
Invoke-RestMethod "$base/stats"
```

List and filter return JSON arrays of application objects. With only the sample submission in the database, the statistics response is shown below.

```json
{"total":1,"approved":1,"manualReview":0,"rejected":0}
```

Validation errors and invalid IDs or filters return `400 Bad Request`. A valid ID that does not exist returns `404 Not Found`. Field-specific errors are keyed by the request field name.

```json
{
  "message": "Check the highlighted fields.",
  "fieldErrors": {"monthlyIncome": "must be greater than 0"}
}
```

```json
{"message":"Application 99999 was not found.","fieldErrors":{}}
```

## H2 console and persistence

With the backend running, open [the H2 console](http://127.0.0.1:8081/h2-console) and enter the settings below.

| Setting | Value |
| --- | --- |
| Driver class | `org.h2.Driver` |
| JDBC URL | `jdbc:h2:file:./data/loan_db` |
| User name | `sa` |
| Password | Leave empty |

After connecting, run `SELECT * FROM LOAN_APPLICATIONS ORDER BY ID DESC;`. When launched from `backend`, the database is stored in `backend/data/loan_db.mv.db`. Run the backend from the same working directory on each restart to reopen the same file.

## Testing

Run the backend calculator and REST integration tests from `backend`.

```powershell
.\mvnw.cmd clean verify
# With Maven installed, you can also use:
mvn.cmd clean verify
```

The unit tests check reducing-balance EMI, zero interest, all decision tiers, and exact and just-over-threshold DTI. The integration tests use an isolated in-memory H2 database and cover submission, lookup, lists, filters, statistics, validation, missing records, and CORS.

Build the frontend from `frontend`.

```powershell
npm.cmd install
npm.cmd run build
```

To verify connectivity and persistence manually, start both services and submit the sample application through the form. Open the dashboard and search by the assigned ID. Stop the backend with Ctrl+C and start it again from the same directory. Reload the dashboard and confirm that the same application and decision are present.

## Limitations and future scope

The prototype uses a simplified affordability model and estimated repayments. It has no authentication, access controls, credit bureau integration, underwriting, identity or income verification, other debt inputs, fees, or formal repayment schedules. The dashboard loads matching rows without pagination. Keep the application on loopback and use synthetic values.

Future extensions could include capturing existing debt and fees, adding risk models and manual approval workflows, protecting personal data with access controls and audit logs, and paging large portfolios.
