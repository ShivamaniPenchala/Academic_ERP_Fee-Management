# Academic ERP - Student Fee Management System (Use Case 6.3)

A full-stack web application where students sign in with Google to view their fee bills, see every instalment and the remaining balance, pay their own bills online, and download PDF fee receipts, while an admin creates bills and tracks payments.

## 🚀 Features

- **Google OAuth 2.0 Login**: Students and admins sign in with their Google accounts. There are no passwords to manage.
- **Role-Based Access Control**: `ADMIN` and `STUDENT` roles come from the database, never from the browser, and each role gets its own dashboard and menus.
- **Student Dashboard**: Name, roll number, course/domain, total fees, amount paid, outstanding amount, and paid/pending bill counts.
- **Due & Paid Bills**: Outstanding bills with status badges (`PENDING`, `PARTIALLY PAID`, `PAID`, `OVERDUE`) and a separate list of fully paid bills.
- **Instalment History**: Every payment towards a bill with its date, mode and reference, plus a running total, the balance after each instalment, and a total row.
- **Online Bill Payment (simulated)**: Students pay all or part of their own bill by UPI, card or net banking and get a receipt immediately.
- **PDF Fee Receipts**: A downloadable receipt for every instalment, showing the amount paid so far and the remaining balance.
- **Admin Panel**: Search students by roll number or name, create bills, view each student's bills and instalments, and browse the full payment history. Admins **cannot** pay on a student's behalf.
- **Robust Error Handling**: Clear messages for invalid input, unauthorised access and a database that is down. Expected errors never return HTTP 500.
- **Clean, Responsive UI**: Sidebar and top bar layout, dashboard cards and tables that work on laptop and mobile. Dates are shown as **dd/mm/yyyy**.

## 📋 Prerequisites

- **Java 17** (JDK)
- **Maven 3.8+**
- **Node.js 20+** and npm
- **MySQL 8.0.16+** (needed for CHECK constraints)
- A **Google Cloud** project with an OAuth 2.0 Client ID
- Two Google accounts: one for the **Admin** and one for a **Student**

## 🛠️ Setup Instructions

### 1. Clone the Repository

```bash
git clone <your-repository-url>
cd Academic-ERP
```

### 2. Backend Setup

#### Configure Database

Create the MySQL user:

```bash
sudo mysql
```

```sql
CREATE USER IF NOT EXISTS 'erp_user'@'localhost' IDENTIFIED BY 'erp_password';
GRANT ALL PRIVILEGES ON academic_erp.* TO 'erp_user'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

Put your own two Gmail addresses into the sample data, then run the scripts **in this order**:

```bash
sed -i 's/your.admin.email@gmail.com/<admin-gmail>/'     database/insert_data.sql
sed -i 's/your.student.email@gmail.com/<student-gmail>/' database/insert_data.sql

sudo mysql < database/create_tables.sql
sudo mysql < database/alter_tables.sql
sudo mysql < database/insert_data.sql
```

The connection settings are in `backend/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/academic_erp
spring.datasource.username=${DB_USERNAME:erp_user}
spring.datasource.password=${DB_PASSWORD:erp_password}
spring.jpa.hibernate.ddl-auto=none
```

#### Configure Google OAuth

1. In [Google Cloud Console](https://console.cloud.google.com/), go to **APIs & Services → OAuth consent screen**, choose **External**, and add both Gmail accounts as **Test users**.
2. Go to **Credentials → Create Credentials → OAuth client ID → Web application**.
3. Add the authorised JavaScript origins `http://localhost:5173` and `http://localhost:8080`.
4. Add the authorised redirect URI **`http://localhost:8080/login/oauth2/code/google`**.
5. Copy the Client ID and Client Secret into `backend/env.sh`:

```bash
cd backend
cp env.sh.example env.sh
nano env.sh        # set GOOGLE_CLIENT_ID and GOOGLE_CLIENT_SECRET
```

#### Run Backend

```bash
cd backend
source env.sh
mvn spring-boot:run
```

The backend runs on `http://localhost:8080`. Check it with `curl -i http://localhost:8080/api/auth/me`: a **401** response means it is working and you are simply not logged in.

### 3. Frontend Setup

Open a **second terminal**:

```bash
cd frontend
npm install
npm run dev
```

Open **http://localhost:5173** (use `localhost`, not `127.0.0.1`).

### 4. Environment Variables (Optional)

Backend (`backend/env.sh`):

```
GOOGLE_CLIENT_ID=<your-client-id>.apps.googleusercontent.com
GOOGLE_CLIENT_SECRET=<your-client-secret>
DB_USERNAME=erp_user
DB_PASSWORD=erp_password
FRONTEND_URL=http://localhost:5173
```

Frontend (`frontend/.env`, only needed if the backend is not on port 8080):

```
VITE_BACKEND_URL=http://localhost:8080
```

## 📁 Project Structure

```
Academic-ERP/
├── backend/                         # Spring Boot (Java 17, Maven)
│   ├── pom.xml
│   ├── env.sh.example               # template for secrets (copy to env.sh)
│   └── src/main/
│       ├── resources/application.properties
│       └── java/com/academicerp/
│           ├── config/              # Security, Google OAuth, RBAC, 401/403 handlers
│           ├── controller/          # REST endpoints (Auth, Student, Bill, Receipt, Admin)
│           ├── service/             # Business logic: totals, status, payments, PDF receipts
│           ├── repository/          # Spring Data JPA repositories
│           ├── entity/              # User, Domain, Student, Bill, Payment + enums
│           ├── dto/                 # Request/response objects
│           ├── exception/           # Global exception handler + custom exceptions
│           └── util/                # DisplayDate (dd/MM/yyyy)
├── frontend/                        # React + Vite
│   ├── vite.config.js               # proxies /api to localhost:8080
│   └── src/
│       ├── api/                     # Axios client + all API calls
│       ├── context/                 # AuthContext (logged-in user)
│       ├── components/              # Layout, Sidebar, Navbar, tables, badges, cards
│       ├── pages/student/           # Dashboard, Profile, Due/Paid Bills, Bill Details, Pay Bill
│       ├── pages/admin/             # Dashboard, Students, Student Bills, Create Bill, Payment History
│       └── utils/                   # date/currency formatting, errors, PDF download
├── database/
│   ├── create_tables.sql            # tables + primary keys
│   ├── alter_tables.sql             # foreign keys, UNIQUE, CHECK, indexes
│   └── insert_data.sql              # sample data
├── documentation/
│   ├── Database_Design.pdf          # UML class diagram, OR mapping, SQL scripts
│   ├── SETUP_GUIDE.md               # detailed beginner guide + demo scenarios
│   └── VIVA_GUIDE.md                # how everything works, explained simply
├── PROJECT_WORKFLOW_GUIDE.md        # architecture & workflow guide
└── README.md
```

## 🔐 Authentication Flow

1. The user clicks **Login with Google** and is sent to `http://localhost:8080/oauth2/authorization/google`.
2. Spring Security redirects to Google, where the user signs in.
3. Google redirects back to `/login/oauth2/code/google` with an authorisation code.
4. The backend exchanges the code for the user's Google profile and reads the **email address**.
5. `CustomOAuth2UserService` looks up that email in the `users` table:
   - **Email not found** → login refused, redirected to `/login?error=unregistered_user`
   - **Account deactivated** (`is_active = false`) → login refused
   - **ADMIN** → redirected to `/admin/dashboard`
   - **STUDENT** with a student profile → redirected to `/student/dashboard`
6. A server-side session is created. The browser keeps only an `HttpOnly` `JSESSIONID` cookie, so authentication is **stateful**.
7. **Logout** (`POST /api/auth/logout`) invalidates the session immediately.

## 📝 API Endpoints

### Public

- `GET /oauth2/authorization/google` - Start Google login
- `GET /login/oauth2/code/google` - Google OAuth callback (handled by Spring Security)

### Protected (Require Authentication)

- `GET /api/auth/me` - Current user (id, email, name, role)
- `POST /api/auth/logout` - Log out and destroy the session

### Student Only (`ROLE_STUDENT`)

- `GET /api/students/profile` - Own profile
- `GET /api/students/dashboard` - Own fee summary
- `GET /api/bills/due` - Own bills with a balance left
- `GET /api/bills/paid` - Own fully paid bills
- `GET /api/bills/{billId}` - One own bill with all instalments
- `POST /api/bills/{billId}/payments` - Pay (part of) an own bill online
- `GET /api/receipts/{paymentId}/download` - PDF receipt of an own payment

### Admin Only (`ROLE_ADMIN`)

- `GET /api/admin/dashboard` - Institute-wide totals
- `GET /api/admin/students?search=` - List or search students by roll number or name
- `GET /api/admin/students/{studentId}` - One student's profile
- `GET /api/admin/students/{studentId}/bills` - That student's bills and instalments
- `POST /api/admin/bills` - Create a bill for a student
- `GET /api/admin/payments` - Complete payment history
- `GET /api/admin/payments/{paymentId}/receipt` - PDF receipt of any payment

## 🧾 Bill Status Rules

Status is **calculated every time** from the payments and is never stored:

```
total paid = sum of all instalments of the bill
balance    = bill amount - total paid
```

- **PAID**: balance is 0
- **OVERDUE**: due date has passed and the balance is above 0
- **PARTIALLY PAID**: something has been paid, the due date has not passed
- **PENDING**: nothing paid yet, the due date has not passed

## 💳 Payments & Receipts

Only the **student** can pay, and only for **their own** bills. The payment is **simulated**: no payment gateway is connected and no real money moves. The date is always today, the mode is UPI, card or net banking, and the server generates the transaction reference (for example `ONL20261208153012B1006`). A payment cannot exceed the remaining balance, cannot be zero, and cannot be made on a fully paid bill. Every instalment gets its own **PDF receipt**, generated with OpenPDF, showing the institution, student, bill, payment details, the total paid up to that instalment, and the remaining balance.

## 🎓 Roll Number Format

Roll numbers in the sample data follow `<PROGRAMME><YEAR><SEQUENCE>`:
- `MT` = M.Tech, `IMT` = iM.Tech, `MS` = M.Sc
- `2025` = admission year
- `001` = serial number within the batch

Example: `MT2025001`. Roll numbers are unique in the database.

## 🛡️ Security Features

- Google OAuth 2.0 login; the client secret is read from environment variables and never hard-coded
- Roles are read only from the database (`users.role`) and checked on every request by Spring Security
- Students can only reach their own data: the student id is taken from the session, never from the URL
- Another student's bill or payment returns **404**, so the student cannot even tell that it exists
- Students get **403** on admin APIs, and admins get **403** on student and payment APIs
- CSRF protection on every POST request (`XSRF-TOKEN` cookie + `X-XSRF-TOKEN` header)
- `HttpOnly` session cookie; logout invalidates the server-side session immediately
- Error responses never include stack traces or SQL

## 📚 Documentation

- [Project Workflow & Architecture Guide](PROJECT_WORKFLOW_GUIDE.md): architecture, login flow, bill and payment workflow, data flows and key components
- [Detailed Setup & Demo Guide](documentation/SETUP_GUIDE.md): step-by-step beginner setup, sample data, every test scenario and troubleshooting
- [Viva Guide](documentation/VIVA_GUIDE.md): how React, Axios, REST, JPA, OAuth, RBAC, payments and exceptions work
- [Database Design (PDF)](documentation/Database_Design.pdf): UML class diagram, OR mapping and SQL scripts

## 🧪 Development

### Backend

```bash
cd backend
source env.sh
mvn spring-boot:run
```

### Frontend

```bash
cd frontend
npm run dev
```

### Build for Production

```bash
# Backend: creates target/academic-erp-backend-1.0.0.jar
cd backend
mvn clean package
java -jar target/academic-erp-backend-1.0.0.jar

# Frontend: creates the dist/ folder
cd frontend
npm run build
```

## ⚠️ Important Notes

1. **Never commit `backend/env.sh`.** It contains your Google client secret and is already listed in `.gitignore`.
2. **The redirect URI must match exactly**: `http://localhost:8080/login/oauth2/code/google`.
3. **Every Gmail that logs in must be a Test user** on the Google consent screen and must exist in the `users` table.
4. **A new student needs two rows**: one in `users` (role `STUDENT`) and one in `students` (roll number and domain).
5. **Do not re-run `insert_data.sql` on a database you have changed.** It empties the tables before inserting the sample data.
6. **Payments are simulated**: no real money is charged.
7. **Use `http://localhost:5173`**, not `127.0.0.1`, or the login cookie will not be sent.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/your-feature`)
3. Commit your changes (`git commit -m "Add your feature"`)
4. Push to the branch (`git push origin feature/your-feature`)
5. Open a Pull Request
6. Describe what you changed and how you tested it
