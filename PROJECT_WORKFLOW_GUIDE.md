# Academic ERP - Complete Project Workflow & Architecture Guide (Use Case 6.3)

## 📋 Table of Contents

1. [Project Overview](#-project-overview)
2. [System Architecture](#️-system-architecture)
3. [Authentication Flow](#-authentication-flow)
4. [Bill & Payment Workflow](#-bill--payment-workflow)
5. [Data Flow Diagrams](#-data-flow-diagrams)
6. [Folder Structure](#-folder-structure)
7. [Key Components Explained](#-key-components-explained)
8. [API Endpoints](#-api-endpoints)
9. [Database Schema](#️-database-schema)
10. [Complete User Journey](#-complete-user-journey)
11. [Security Features](#️-security-features)
12. [Important Notes](#-important-notes)
13. [Running the Project](#-running-the-project)

---

## 🎯 Project Overview

- **Purpose**: Student Fee Management. Students view their bills, see every instalment, pay their own bills online (simulated) and download PDF receipts. The admin creates bills and monitors payments.
- **Use Case**: 6.3 – Student View Bill History (extended with student-only online payment)
- **Frontend**: React 18 + Vite, React Router, Axios, plain CSS
- **Backend**: Spring Boot 3 (Java 17), Spring Web, Spring Data JPA, Spring Security
- **Authentication**: Google OAuth 2.0 with a server-side session (stateful), with roles `ADMIN` / `STUDENT` stored in MySQL
- **Database**: MySQL 8 (`academic_erp`)
- **PDF**: OpenPDF (one receipt per instalment)
- **Date display**: dd/mm/yyyy everywhere in the UI and on receipts

---

## 🏗️ System Architecture

```
┌──────────────────────────────────────────────────────────────────────────┐
│                         BROWSER  (http://localhost:5173)                 │
│  ┌────────────────────────────────────────────────────────────────────┐  │
│  │  React (Vite)                                                      │  │
│  │  Pages ── Components ── AuthContext ── erpApi.js ── axiosClient.js │  │
│  └───────────────┬───────────────────────────────────────┬────────────┘  │
└──────────────────┼───────────────────────────────────────┼───────────────┘
                   │ "Login with Google"                   │ /api/*  (Axios)
                   │ (direct to :8080)                     │ via Vite proxy
                   ▼                                       ▼
┌──────────────────────────┐      ┌──────────────────────────────────────────┐
│   GOOGLE OAUTH 2.0       │◀────▶│  SPRING BOOT  (http://localhost:8080)    │
│   accounts.google.com    │      │                                          │
└──────────────────────────┘      │  Security Filter Chain                   │
                                  │   (session, CSRF, role checks)           │
                                  │        │                                 │
                                  │  Controller ─▶ Service ─▶ Repository     │
                                  │        │           │            │        │
                                  │       DTO      business      Entity      │
                                  │                 rules       (JPA)        │
                                  │  GlobalExceptionHandler (JSON errors)    │
                                  └──────────────────────────┬───────────────┘
                                                             │ JDBC (HikariCP)
                                                             ▼
                                  ┌──────────────────────────────────────────┐
                                  │  MySQL 8  –  academic_erp                │
                                  │  users · domains · students ·            │
                                  │  bills · payments                        │
                                  └──────────────────────────────────────────┘
```

### Technology Stack

**Frontend**
- React 18 (functional components, `useState`, `useEffect`, `useNavigate`, `useParams`)
- React Router 6 (role-based routes `/student/*` and `/admin/*`)
- Axios (one shared client with cookies + CSRF header)
- Vite dev server (proxies `/api` → `localhost:8080`)
- Plain CSS (responsive sidebar layout)

**Backend**
- Java 17, Spring Boot 3.5, Maven
- Spring Web (REST controllers)
- Spring Data JPA / Hibernate (entities, repositories)
- Spring Security + OAuth2 Client (Google login, RBAC, CSRF)
- Bean Validation (`@NotNull`, `@Positive`, `@Digits`)
- OpenPDF (receipt generation)
- MySQL Connector/J

---

## 🔐 Authentication Flow

### Complete OAuth 2.0 Flow

```
 ┌─────────┐   1. click "Login with Google"     ┌──────────────┐
 │ Browser │ ─────────────────────────────────▶ │ Spring Boot  │
 │ (React) │   GET :8080/oauth2/authorization/  │              │
 └────┬────┘        google                      └──────┬───────┘
      │                                                │ 2. 302 redirect
      │◀───────────────────────────────────────────────┘
      │ 3. user signs in at Google
      ▼
 ┌──────────┐  4. 302 → :8080/login/oauth2/code/google?code=XYZ&state=...
 │  Google  │ ───────────────────────────────────────────────┐
 └──────────┘                                                ▼
                                                    ┌──────────────────┐
                 5. exchange code (+ client secret) │ Spring Boot      │
                    for access token, fetch profile │ (OAuth2 filter)  │
                                                    └────────┬─────────┘
                                                             │ 6. CustomOAuth2UserService
                                                             │    looks up email in `users`
                                    ┌────────────────────────┼─────────────────────────┐
                                    ▼                        ▼                         ▼
                          email not found /        role = ADMIN               role = STUDENT
                          inactive / no profile          │                  (with student row)
                                    │                    │                         │
                                    ▼                    ▼                         ▼
                   7a. redirect :5173/login     7b. session created        7c. session created
                       ?error=unregistered_user     → :5173/admin/dashboard    → :5173/student/dashboard
                                                             │
                                           8. browser keeps HttpOnly JSESSIONID cookie;
                                              React calls GET /api/auth/me to learn who is logged in
```

### Step-by-Step Authentication Process

#### 1. Login button – `frontend/src/pages/LoginPage.jsx`
The login must start on the backend, so the button navigates the whole page to Spring Security's login URL.
```jsx
// config.js:  GOOGLE_LOGIN_URL = `${BACKEND_URL}/oauth2/authorization/google`
function handleGoogleLogin() {
  window.location.href = GOOGLE_LOGIN_URL;
}
```
The same page reads `?error=unregistered_user` (and other codes) and shows a friendly message.

#### 2. Security rules – `backend/.../config/SecurityConfig.java`
```java
http
  .authorizeHttpRequests(auth -> auth
      .requestMatchers("/", "/error", "/oauth2/**", "/login/**").permitAll()
      .requestMatchers("/api/admin/**").hasRole("ADMIN")
      .requestMatchers("/api/students/**", "/api/bills/**", "/api/receipts/**").hasRole("STUDENT")
      .anyRequest().authenticated())
  .oauth2Login(oauth -> oauth
      .userInfoEndpoint(u -> u.userService(customOAuth2UserService))
      .successHandler(loginSuccessHandler)
      .failureHandler(loginFailureHandler))
  .logout(logout -> logout.logoutUrl("/api/auth/logout").invalidateHttpSession(true)
      .deleteCookies("JSESSIONID"));
```

#### 3. Email → role lookup – `backend/.../config/CustomOAuth2UserService.java`
```java
OAuth2User googleUser = super.loadUser(userRequest);      // profile from Google
String email = googleUser.getAttribute("email");
Optional<User> user = userRepository.findByEmailIgnoreCase(email);
if (user.isEmpty())        throw loginError("unregistered_user", ...);
if (!user.get().isActive()) throw loginError("inactive_user", ...);
// STUDENT must also have a row in `students`, otherwise "profile_missing"
return new AppUserPrincipal(userId, email, fullName, role, googleUser.getAttributes());
```
`AppUserPrincipal.getAuthorities()` returns `ROLE_ADMIN` or `ROLE_STUDENT`, and that is what `hasRole(...)` checks.

#### 4. Redirect after login – `OAuth2LoginSuccessHandler.java` / `OAuth2LoginFailureHandler.java`
```java
String targetPage = "/student/dashboard";
if (user.getRole() == Role.ADMIN) { targetPage = "/admin/dashboard"; }
response.sendRedirect(frontendUrl + targetPage);
// failure → frontendUrl + "/login?error=" + errorCode
```

#### 5. Who am I? – `frontend/src/context/AuthContext.jsx`
```jsx
useEffect(() => { loadUser(); }, []);
async function loadUser() {
  try {
    const response = await getCurrentUser();     // GET /api/auth/me
    setUser(response.data);                      // { userId, email, fullName, role }
  } catch (error) {
    setUser(null);                               // 401 = not logged in
  } finally { setLoading(false); }
}
```

#### 6. Page guard – `frontend/src/components/ProtectedRoute.jsx`
```jsx
if (loading) return <Loading text="Checking your login..." />;
if (!user)   return <Navigate to="/login" replace />;
if (user.role !== role) return /* "Access denied (403)" card */;
return children;
```
This only hides pages. The backend rules in step 2 are the real protection.

---

## 💳 Bill & Payment Workflow

```
            ADMIN                                            STUDENT
              │                                                 │
   ┌──────────▼──────────┐                                      │
   │ Students → search    │                                     │
   │ roll no / name       │                                     │
   └──────────┬──────────┘                                      │
   ┌──────────▼──────────┐   POST /api/admin/bills              │
   │ Create Bill form     │ ───────────────────▶ bills table    │
   │ (amount, dates)      │                         │           │
   └─────────────────────┘                          │           │
                                                    ▼           │
                                     ┌──────────────────────────▼───┐
                                     │ Dashboard / Due Bills         │
                                     │ status = PENDING / OVERDUE /  │
                                     │ PARTIALLY_PAID (calculated)   │
                                     └──────────────┬───────────────┘
                                                    │ View
                                     ┌──────────────▼───────────────┐
                                     │ Bill Details                  │
                                     │ instalments, running total,   │
                                     │ remaining balance             │
                                     └──────────────┬───────────────┘
                                                    │ Pay Now
                                     ┌──────────────▼───────────────┐
                                     │ PayBill: amount + UPI/Card/   │
                                     │ Net banking → Confirm & Pay   │
                                     └──────────────┬───────────────┘
                              POST /api/bills/{id}/payments
                                                    │
                                     ┌──────────────▼───────────────┐
                                     │ payments table (+1 instalment)│
                                     └──────────────┬───────────────┘
                                                    │
                   ┌────────────────────────────────┼────────────────────────────┐
                   ▼                                ▼                            ▼
       Success screen + Download        balance = 0 → bill moves       Admin sees it in
       Receipt (PDF)                    to Paid Bills (PAID)           Payment History
```

### Complete Fee Lifecycle

```
 Bill created ──▶ PENDING ──(partial payment)──▶ PARTIALLY_PAID ──(rest paid)──▶ PAID
       │             │                                  │
       │             └──(due date passes, unpaid)──▶ OVERDUE ◀──(due date passes)
       │                                                 │
       └─────────────────────────────────────────────────┴──(paid in full)──▶ PAID
```
The status is **never stored**. It is recalculated from `payments` every time a bill is read.

### Detailed Steps

#### 1. Admin creates a bill – `CreateBill.jsx` → `AdminController.createBill()` → `BillService.createBill()`
```java
Student student = studentRepository.findById(request.getStudentId())
        .orElseThrow(() -> new ResourceNotFoundException("Student ... was not found."));
if (request.getDueDate().isBefore(request.getBillDate()))
    throw new BadRequestException("Due date cannot be earlier than the bill date.");
Bill saved = billRepository.save(bill);          // HTTP 201 Created
```

#### 2. Student sees due bills – `DueBills.jsx` → `BillController.getDueBills()` → `BillService`
```java
// student id comes from the SESSION, never from the URL
Long studentId = studentService.getStudentIdForUser(principal.getUserId());

BigDecimal total = BigDecimal.ZERO;
for (Payment p : bill.getPayments()) { total = total.add(p.getAmount()); }

if (balance <= 0)                 return PAID;
if (dueDate.isBefore(today))      return OVERDUE;
if (totalPaid > 0)                return PARTIALLY_PAID;
return PENDING;
```

#### 3. Instalment history – `BillDetails.jsx` + `InstalmentTable.jsx` ← `BillService.toDetailsDto()`
```java
BigDecimal runningTotal = BigDecimal.ZERO;
for (Payment payment : bill.getPayments()) {          // ordered by instalment_no
    runningTotal = runningTotal.add(payment.getAmount());
    // PaymentDto: amount, totalPaidAfter = runningTotal, balanceAfter = amount - runningTotal
}
```

#### 4. Student pays – `PayBill.jsx` → `BillController.payBill()` → `PaymentService.payAsStudent()`
```jsx
// PayBill.jsx
await payBill(billId, { amount: Number(amount), paymentMode: 'UPI' });   // POST /api/bills/{id}/payments
```
```java
// PaymentService.payAsStudent(...)
Bill bill = billService.findBillForStudent(billId, studentId);   // other student's bill → 404
// rules: mode ∈ {UPI, CARD, NET_BANKING}; bill not fully paid; amount > 0;
//        amount ≤ balance; today ≥ bill date
String reference = "ONL" + now("yyyyMMddHHmmss") + "B" + billId;   // server-generated
payment.setInstalmentNo(bill.getPayments().size() + 1);
payment.setPaymentDate(LocalDate.now());
paymentRepository.save(payment);                                  // HTTP 201
```
The admin has **no** payment endpoint, and `/api/bills/**` is STUDENT-only, so an admin cannot pay for a student.

#### 5. Receipt download – `utils/download.js` → `ReceiptController` → `ReceiptService.buildReceipt()`
```java
Document document = new Document(PageSize.A4, 40, 40, 40, 40);
PdfWriter.getInstance(document, out);
// institution, student, bill, payment, "Total paid up to this instalment", remaining balance
addRow(paymentTable, "Payment Date", DisplayDate.format(payment.getPaymentDate()));  // dd/MM/yyyy
return out.toByteArray();      // Content-Type: application/pdf, attachment
```
```js
const response = await downloadStudentReceipt(paymentId);   // responseType: 'blob'
const url = window.URL.createObjectURL(new Blob([response.data], { type: 'application/pdf' }));
// hidden <a download="Fee_Receipt_5001.pdf"> is clicked, then removed
```

---

## 📊 Data Flow Diagrams

### Request Flow for Protected Routes

```
 React page (e.g. DueBills.jsx)
     │  axios.get('/api/bills/due')     cookie: JSESSIONID, XSRF-TOKEN
     ▼
 Vite dev server :5173  ── proxy ──▶  Spring Boot :8080
                                          │
                              ┌───────────▼────────────┐
                              │ Session lookup          │  no session → 401 (SecurityErrorHandler)
                              │ JSESSIONID → principal  │
                              └───────────┬────────────┘
                              ┌───────────▼────────────┐
                              │ Role check              │  wrong role → 403
                              │ /api/bills/** = STUDENT │
                              └───────────┬────────────┘
                              ┌───────────▼────────────┐
                              │ BillController          │  @AuthenticationPrincipal → userId
                              └───────────┬────────────┘
                              ┌───────────▼────────────┐
                              │ BillService             │  queries include student_id
                              └───────────┬────────────┘
                              ┌───────────▼────────────┐
                              │ BillRepository → MySQL  │
                              └───────────┬────────────┘
                                          ▼
                              List<BillSummaryDto> → JSON → React table
```

### Payment Request Flow

```
 PayBill.jsx ── POST /api/bills/1006/payments { amount, paymentMode }
       │        header X-XSRF-TOKEN (Axios copies it from the cookie)
       ▼
 CSRF check ──fail──▶ 403 "security token missing or expired"
       │ ok
 Role STUDENT? ──no──▶ 403
       │ yes
 @Valid StudentPaymentRequest ──fail──▶ 400 + fieldErrors
       │ ok
 PaymentService.payAsStudent
       ├─ bill belongs to student?      no ──▶ 404 "Bill 1006 was not found."
       ├─ already paid?                 yes ─▶ 400 "already fully paid"
       ├─ amount > balance?             yes ─▶ 400 "cannot exceed the remaining balance"
       └─ save payment (transaction) ─────────▶ 201 + updated BillDetailsDto
       ▼
 Success screen → Download Receipt
```

### Error Flow

```
 Service throws ResourceNotFoundException / BadRequestException / DuplicateResourceException
       ▼
 GlobalExceptionHandler (@RestControllerAdvice)
       ▼
 { "status": 404, "error": "Not Found", "message": "Bill 9999 was not found.", "fieldErrors": {} }
       ▼
 utils/errors.js getErrorInfo() → <ErrorMessage /> red box
```

---

## 📁 Folder Structure

### Frontend Structure

```
frontend/
├── index.html
├── package.json
├── vite.config.js                 # /api proxy → http://localhost:8080
└── src/
    ├── main.jsx                   # BrowserRouter + AuthProvider + App
    ├── App.jsx                    # all routes (/login, /student/*, /admin/*)
    ├── config.js                  # BACKEND_URL, GOOGLE_LOGIN_URL
    ├── index.css                  # all styles
    ├── api/
    │   ├── axiosClient.js         # baseURL /api, cookies, CSRF header
    │   └── erpApi.js              # every backend call
    ├── context/
    │   └── AuthContext.jsx        # logged-in user, logout
    ├── components/
    │   ├── Layout.jsx             # Sidebar + Navbar + <Outlet/>
    │   ├── Sidebar.jsx            # menu per role
    │   ├── Navbar.jsx             # name, role badge, logout
    │   ├── ProtectedRoute.jsx     # login + role guard
    │   ├── InstalmentTable.jsx    # instalments + totals + receipt buttons
    │   ├── StatCard.jsx, StatusBadge.jsx, PageHeader.jsx
    │   └── ErrorMessage.jsx, SuccessMessage.jsx, Loading.jsx
    ├── pages/
    │   ├── LoginPage.jsx, NotFoundPage.jsx
    │   ├── student/
    │   │   ├── StudentDashboard.jsx, MyProfile.jsx
    │   │   ├── DueBills.jsx, PaidBills.jsx
    │   │   ├── BillDetails.jsx    # instalments + Pay Now
    │   │   └── PayBill.jsx        # online payment + success screen
    │   └── admin/
    │       ├── AdminDashboard.jsx, StudentList.jsx
    │       ├── StudentBills.jsx   # bills + instalments (view only)
    │       ├── CreateBill.jsx
    │       └── PaymentHistory.jsx
    └── utils/
        ├── format.js              # ₹ currency, dd/mm/yyyy dates, status labels
        ├── errors.js              # Axios error → readable message
        └── download.js            # save PDF blob as a file
```

### Backend Structure

```
backend/
├── pom.xml
├── env.sh.example                       # GOOGLE_CLIENT_ID / SECRET, DB user (copy to env.sh)
└── src/main/
    ├── resources/application.properties # DB URL, OAuth placeholders, frontend URL
    └── java/com/academicerp/
        ├── AcademicErpApplication.java
        ├── config/
        │   ├── SecurityConfig.java              # URL rules, OAuth login, CSRF, logout
        │   ├── CustomOAuth2UserService.java     # email → user + role
        │   ├── AppUserPrincipal.java            # logged-in user stored in the session
        │   ├── OAuth2LoginSuccessHandler.java   # redirect by role
        │   ├── OAuth2LoginFailureHandler.java   # /login?error=...
        │   └── SecurityErrorHandler.java        # JSON 401 / 403
        ├── controller/
        │   ├── AuthController.java              # /api/auth/me
        │   ├── StudentController.java           # /api/students/profile, /dashboard
        │   ├── BillController.java              # /api/bills/** (view + pay)
        │   ├── ReceiptController.java           # /api/receipts/{id}/download
        │   └── AdminController.java             # /api/admin/**
        ├── service/
        │   ├── BillService.java                 # totals, status, bill DTOs, create bill
        │   ├── PaymentService.java              # student payment rules, history
        │   ├── ReceiptService.java              # OpenPDF receipt
        │   └── StudentService.java              # profile, dashboard, admin search
        ├── repository/                          # UserRepository, StudentRepository,
        │                                        # BillRepository, PaymentRepository
        ├── entity/                              # User, Domain, Student, Bill, Payment,
        │                                        # Role, PaymentMode, BillStatus
        ├── dto/                                 # request/response objects
        ├── exception/                           # GlobalExceptionHandler + custom exceptions
        └── util/DisplayDate.java                # dd/MM/yyyy
```

---

## 🔧 Key Components Explained

### Frontend Components

#### 1. AuthContext (`context/AuthContext.jsx`)
**Purpose**: Single source of truth for "who is logged in".
- Calls `GET /api/auth/me` once when the app starts
- Exposes `user`, `loading`, `logout()` and `dashboardPathFor(user)`
- `logout()` calls `POST /api/auth/logout`, then clears the user

#### 2. ProtectedRoute (`components/ProtectedRoute.jsx`)
**Purpose**: Guards `/student/*` and `/admin/*` pages.
- Shows a spinner while the login check runs
- Not logged in → `/login`; wrong role → "Access denied (403)" card
- UX only: every API call is checked again by Spring Security

#### 3. PayBill (`pages/student/PayBill.jsx`)
**Purpose**: The student's online payment screen.
- Amount input with **Pay full amount**, and radio buttons for UPI / Card / Net Banking
- Two-step **Continue → Confirm & Pay** to avoid accidental payments
- Success screen with Payment ID, reference, remaining balance and **Download Receipt**

### Backend Components

#### 1. SecurityConfig (`config/SecurityConfig.java`)
**Purpose**: All security in one place.
- URL → role rules (RBAC), Google `oauth2Login`, logout
- CSRF with `CookieCsrfTokenRepository` (cookie `XSRF-TOKEN`, header `X-XSRF-TOKEN`)
- JSON 401/403 through `SecurityErrorHandler` instead of HTML redirects

#### 2. BillService (`service/BillService.java`)
**Purpose**: Bill calculations and bill views.
- `calculateTotalPaid()`, `calculateStatus()`: derived values, never stored
- `getDueBills()`, `getPaidBills()`, `findBillForStudent()` (ownership check)
- `toDetailsDto()`: instalments with running totals; `createBill()` for the admin

#### 3. PaymentService (`service/PaymentService.java`)
**Purpose**: The only place a payment is created.
- `payAsStudent()`: own bill, online modes, amount rules, today's date, unique reference
- `getAllPayments()`: admin's complete payment history
- `@Transactional`: the payment is saved completely or not at all

---

## 🌐 API Endpoints

### Public
- `GET /oauth2/authorization/google` - Start Google login
- `GET /login/oauth2/code/google` - Google callback (Spring Security)

### Protected (any logged-in user)
- `GET /api/auth/me` - Current user
- `POST /api/auth/logout` - Logout

### Student (`ROLE_STUDENT`)
- `GET /api/students/profile` - Own profile
- `GET /api/students/dashboard` - Own fee summary
- `GET /api/bills/due` - Own unpaid bills
- `GET /api/bills/paid` - Own paid bills
- `GET /api/bills/{billId}` - Own bill with instalments
- `POST /api/bills/{billId}/payments` - Pay own bill
- `GET /api/receipts/{paymentId}/download` - Own receipt PDF

### Admin (`ROLE_ADMIN`)
- `GET /api/admin/dashboard` - Totals
- `GET /api/admin/students?search=` - Students
- `GET /api/admin/students/{studentId}` - One student
- `GET /api/admin/students/{studentId}/bills` - Student's bills + instalments
- `POST /api/admin/bills` - Create bill
- `GET /api/admin/payments` - Payment history
- `GET /api/admin/payments/{paymentId}/receipt` - Any receipt PDF

---

## 🗄️ Database Schema

```sql
users (
    user_id     BIGINT PK AUTO_INCREMENT,
    email       VARCHAR(100) NOT NULL UNIQUE,
    full_name   VARCHAR(100) NOT NULL,
    role        VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN','STUDENT')),
    is_active   BOOLEAN      NOT NULL DEFAULT TRUE
)
```

```sql
domains (
    domain_id   BIGINT PK AUTO_INCREMENT,
    code        VARCHAR(20)  NOT NULL UNIQUE,     -- MT-CSE
    name        VARCHAR(100) NOT NULL UNIQUE      -- M.Tech CSE
)
```

```sql
students (
    student_id      BIGINT PK AUTO_INCREMENT,
    user_id         BIGINT NOT NULL UNIQUE  FK → users,     -- 1 : 1
    roll_number     VARCHAR(20) NOT NULL UNIQUE,            -- MT2025001
    domain_id       BIGINT NOT NULL         FK → domains,
    admission_year  INT NOT NULL CHECK (admission_year BETWEEN 2000 AND 2100)
)
```

```sql
bills (
    bill_id      BIGINT PK AUTO_INCREMENT (from 1001),
    student_id   BIGINT NOT NULL FK → students,
    description  VARCHAR(200) NOT NULL,
    bill_date    DATE NOT NULL,
    due_date     DATE NOT NULL CHECK (due_date >= bill_date),
    amount       DECIMAL(10,2) NOT NULL CHECK (amount > 0)
)
```

```sql
payments (
    payment_id             BIGINT PK AUTO_INCREMENT (from 5001),
    bill_id                BIGINT NOT NULL FK → bills,
    instalment_no          INT NOT NULL CHECK (instalment_no >= 1),
    payment_date           DATE NOT NULL,
    amount                 DECIMAL(10,2) NOT NULL CHECK (amount > 0),
    payment_mode           VARCHAR(20) NOT NULL CHECK (IN CASH, UPI, CARD, NET_BANKING, CHEQUE),
    transaction_reference  VARCHAR(50) NOT NULL UNIQUE,
    UNIQUE (bill_id, instalment_no)
)
```

**Not stored:** total paid, balance and status are always calculated from `payments`. All foreign keys are `ON DELETE RESTRICT`. The full design is in `documentation/Database_Design.pdf`.

---

## 🔄 Complete User Journey

1. **Admin** opens `http://localhost:5173` and clicks **Login with Google** using the admin Gmail
2. `CustomOAuth2UserService` finds role `ADMIN`, and the admin lands on the **Admin Dashboard**
3. Admin opens **Students**, searches for the roll number (e.g. `MT2025001`) and clicks **View Bills**
4. Admin clicks **+ Create Bill**, enters a description, amount, bill date and due date, then **Create Bill** → the bill is saved as `PENDING`
5. Admin logs out (the session is destroyed and the `JSESSIONID` cookie deleted)
6. **Student** logs in with their Gmail and lands on the **Student Dashboard**: total fees, paid, outstanding, bill counts
7. Student opens **Due Bills** and sees the new bill with a `PENDING` badge
8. Student clicks **Pay**, enters part of the amount, chooses **UPI**, then **Continue → Confirm & Pay**
9. The backend checks ownership and amount rules and saves **instalment #1** with reference `ONL…B<billId>`
10. The success screen shows the Payment ID and remaining balance; the student clicks **Download Receipt** (PDF, dates dd/mm/yyyy)
11. Student pays the rest later; the bill becomes `PAID` and moves to **Paid Bills**, with both instalments and running totals in Bill Details
12. Admin logs in again and sees both payments in **Payment History** and the updated totals on the dashboard

---

## 🛡️ Security Features

1. **Google OAuth 2.0**: no passwords stored; the client secret is read from environment variables (`env.sh`), never committed
2. **Database-driven roles**: the role comes from `users.role`, never from the browser
3. **Ownership checks**: student queries always include the session's `student_id`; another student's bill or payment returns 404
4. **Payment restriction**: only `ROLE_STUDENT` can pay, only for their own bills; the admin has no payment endpoint
5. **CSRF protection**: every POST needs the `X-XSRF-TOKEN` header that matches the cookie
6. **Safe errors**: JSON messages without stack traces or SQL; expected errors never return 500

---

## 📝 Important Notes

1. **Authentication is stateful**: the session lives in backend memory, so restarting the backend logs everyone out
2. **Payments are simulated**: no payment gateway and no real money; the server generates the transaction reference
3. **Totals and status are derived**: never stored, so they can never disagree with the payment records
4. **Every login account must exist in `users`** (and in `students` for a student), and be a Test user on the Google consent screen
5. **Hibernate does not change tables** (`ddl-auto=none`); the schema comes only from the SQL scripts in `database/`

---

## 🚀 Running the Project

### Database
```bash
sudo systemctl start mysql
# first time only:
sudo mysql < database/create_tables.sql
sudo mysql < database/alter_tables.sql
sudo mysql < database/insert_data.sql
```

### Backend (Terminal 1)
```bash
cd backend
source env.sh          # loads GOOGLE_CLIENT_ID / GOOGLE_CLIENT_SECRET
mvn spring-boot:run    # http://localhost:8080
```

### Frontend (Terminal 2)
```bash
cd frontend
npm install            # first time only
npm run dev            # http://localhost:5173
```

---

This guide covers how Academic ERP's fee module fits together, from Google login and role checks to bill calculations, student payments and PDF receipts. Use it alongside the `README.md` for setup and `documentation/VIVA_GUIDE.md` for simple explanations.
