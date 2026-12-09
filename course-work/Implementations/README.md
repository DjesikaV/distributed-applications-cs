# MotoStock

**Faculty number:** 2401261031

## Project description

MotoStock is a web-based inventory management system for motorcycle
workshops. The application provides functionality for managing
motorcycle parts, categories, suppliers and user accounts.

## Technologies

- Java 21
- Spring Boot
- Spring MVC
- Spring Data JPA
- Spring Security
- Thymeleaf
- PostgreSQL
- Liquibase
- Maven
- HTML and CSS

## Functionality

- CRUD operations for parts, categories, suppliers and users.
- Search by multiple criteria.
- Sorting in ascending and descending order.
- Pagination with configurable page size.
- User registration and authentication.
- Password hashing using BCrypt.
- Role-based access control.
- Administrator management of user accounts and permissions.
- Enabling and disabling user accounts.
- Input validation and duplicate record prevention.
- SKU normalization.
- Responsive user interface.

## Access levels

### Guest

- Browse motorcycle parts, categories and suppliers.
- Register an account.
- Log in.

### User

- Browse inventory records.
- Search, sort and paginate inventory records.

### Administrator

- Access all inventory functionality.
- Create, edit and delete inventory records.
- Create, edit and delete user accounts.
- Search, sort and paginate registered users.
- Change user roles.
- Enable and disable user accounts.

## Database structure

The application uses four main database tables:

- categories
- suppliers
- parts
- users

Each motorcycle part is associated with a category and a supplier.

The database structure is managed through Liquibase migrations.

## Installation instructions

### 1. Prerequisites

- JDK 21 or compatible newer version
- PostgreSQL
- Git
- IntelliJ IDEA (optional)

The project includes Maven Wrapper.

### 2. Clone the repository

```bash
git clone --branch feature/motostock https://github.com/DjesikaV/distributed-applications-cs.git
```

Navigate to the project directory:

```bash
cd distributed-applications-cs/course-work/Implementations/motostock
```

### 3. Configure the database

Create a PostgreSQL role and database if they do not already exist.

Execute the following SQL statements separately:

```sql
CREATE ROLE motostock_app WITH LOGIN PASSWORD 'YOUR_DB_PASSWORD';
```

```sql
CREATE DATABASE motostock OWNER motostock_app;
```

The application uses the following database configuration:

- Host: localhost
- Port: 5432
- Database: motostock
- Username: motostock_app

Configure the database password environment variable in PowerShell:

```powershell
$env:MOTOSTOCK_DB_PASSWORD = "YOUR_DB_PASSWORD"
```

### 4. Configure the initial administrator

For the first application startup with an empty users table,
set the following environment variables:

```powershell
$env:MOTOSTOCK_BOOTSTRAP_ADMIN = "true"
$env:MOTOSTOCK_ADMIN_USERNAME = "admin"
$env:MOTOSTOCK_ADMIN_EMAIL = "admin@example.com"
$env:MOTOSTOCK_ADMIN_PASSWORD = "YOUR_ADMIN_PASSWORD"
```

The administrator password must contain at least 12 characters
and must not exceed 72 UTF-8 bytes.

### 5. Start the application

Execute the following command in PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Liquibase will automatically create the required database tables.

After the initial administrator has been created, stop the
application using Ctrl+C and disable administrator bootstrapping:

```powershell
$env:MOTOSTOCK_BOOTSTRAP_ADMIN = "false"
Remove-Item Env:MOTOSTOCK_ADMIN_PASSWORD
```

Start the application again:

```powershell
.\mvnw.cmd spring-boot:run
```

Administrator bootstrapping should only be enabled when
the users table is empty.

### 6. Access the application

Open the following address in a web browser:

http://localhost:8080/

Alternatively, the application can be started through IntelliJ IDEA
by running the MotostockApplication class with the required
environment variables configured.