# StaffHub - Cross-Stack Full-Stack Learning Specification

## 1. Purpose
Build the same **Employee Management ("StaffHub")** across several distinct architectures.
Goal: compare server-side MVC, decoupled REST + Vanilla JS, and modern SPA + Spring Boot patterns using one identical domain.

## 2. Domain Data Model
### Entity 1: `Department` (table `departments`)
- `id`: Long (PK, auto-increment)
- `code`: String (Required; unique; 2-8 characters; pattern `^[A-Z0-9]+$`; uppercase alphanumeric, e.g. ENG)
- `name`: String (Required; 2-80 characters)
- `location`: String (Optional; max 100 characters)

### Entity 2: `Employee` (table `employees`)
- `id`: Long (PK, auto-increment)
- `departmentId`: Long (Required; FK -> `Department.id`)
- `fullName`: String (Required; 3-100 characters)
- `email`: String (Required; unique; max 120 characters; pattern `^[^@\s]+@[^@\s]+$`)
- `jobTitle`: String (Optional; max 80 characters)
- `employmentType`: Enum (Required; one of `FULL_TIME`, `PART_TIME`, `CONTRACT`; default `FULL_TIME`)
- `salary`: Decimal (Optional; min value 0)
- `active`: Boolean (Optional; default `True`)
- `hireDate`: Date (Required; must not be in the future)

## 3. Incremental Build Milestones
### Milestone 1: Health Check, Layout & Read-Only Seed Data
- Load `schema.sql` and `data.sql` on startup into H2.
- Render a shared navigation bar (`Departments` | `Employees`) and a table of Departments with employee counts.

### Milestone 2: Create & Validate a Department (Form Handling)
- Add a "New Department" form (`code`, `name`, `location`).
- Reject duplicate `code` or blank `name` with clear field-level error messages.
- Redirect or refresh the list upon success (Post-Redirect-Get).

### Milestone 3: Employee Directory & Filtering (Master-Detail + Query Params)
- Clicking a Department opens its employee list.
- Filter employees by `employmentType` and `active`, and search by name or email.
- Add a "Deactivate / Reactivate" quick action on each employee.

### Milestone 4: Full Employee CRUD & Delete Confirmation
- Create and edit employees (validate unique `email`, `hireDate` not in the future, `salary` >= 0).
- Delete an employee with a confirmation prompt.
- Prevent deleting a Department that still has employees and show a friendly error.

### Milestone 5: Simple Session / Token Authentication
- Use the demo users listed in the Demo Authentication section.
- `hr` can create/edit/delete; `viewer` can read only; salary is hidden from `viewer`.

## 4. Demo Authentication
| Username | Password | Role | Permissions |
| :--- | :--- | :--- | :--- |
| `hr` | `hr123` | HR_ADMIN | read, create, edit, delete, see salary |
| `viewer` | `viewer123` | VIEWER | read only, salary hidden |
