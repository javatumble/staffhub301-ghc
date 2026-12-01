# StaffHub Learning Log - P3: Vanilla + Spring REST 5.3

Study notes and architectural takeaways recorded per milestone.

## Milestone 1: Health Check, Layout & Read-Only Seed Data

### Files touched

- `src/main/java/com/staffhub/config/StaffHubWebAppInitializer.java` registers Spring MVC's `DispatcherServlet` for the WAR.
- `src/main/java/com/staffhub/config/AppConfig.java` enables MVC component scanning and configures Jackson with `JavaTimeModule`.
- `src/main/java/com/staffhub/config/DatabaseConfig.java` creates the H2 data source and loads `schema.sql` followed by `data.sql` at startup.
- `src/main/java/com/staffhub/model/DepartmentSummary.java`, `repository/DepartmentRepository.java`, and `service/DepartmentService.java` represent and retrieve departments with employee counts.
- `src/main/java/com/staffhub/web/HealthController.java` and `DepartmentController.java` expose the health and read-only department APIs.
- `src/main/webapp/index.html`, `app.js`, and `styles.css` provide the shared navigation, API status, and responsive department table.

### Request, data, and rendering flow

Tomcat discovers the servlet initializer and creates Spring MVC. The database initializer executes the classpath schema and seed scripts before the JDBC template is used. The browser's ES module calls relative `./api/health` and `./api/departments` endpoints with `fetch` and `async`/`await`. Spring binds the request to controller mappings, the repository runs a left join so departments without employees still appear with a zero count, and Jackson serializes the response as JSON. The frontend creates table cells with DOM APIs and `textContent`, avoiding HTML interpretation of returned values.

### Local test on Windows

Run `mvn test-compile` from the repository root to verify compilation. Deploy with `./run-local.ps1` (or build and copy `target/staffhub-rest5.war` to Tomcat 9), start Tomcat, then open `http://localhost:8080/staffhub-rest5/`. The API can also be checked at `http://localhost:8080/staffhub-rest5/api/health` and `http://localhost:8080/staffhub-rest5/api/departments`.

## Milestone 2: Create & Validate a Department

### Files touched

- `src/main/java/com/staffhub/model/DepartmentRequest.java` defines the validated JSON request fields; `ApiError.java` defines a consistent validation response.
- `src/main/java/com/staffhub/config/AppConfig.java` wires Hibernate Validator with literal message interpolation so EL is not required from the Maven mirror.
- `src/main/java/com/staffhub/repository/DepartmentRepository.java` inserts a department and returns its generated ID; `DepartmentService.java` exposes the create operation.
- `src/main/java/com/staffhub/web/DepartmentController.java` binds `POST /api/departments` requests and returns HTTP 201; `ApiExceptionHandler.java` maps invalid fields to HTTP 400 and duplicate codes to HTTP 409.
- `src/main/webapp/index.html`, `app.js`, and `styles.css` add the responsive create form, submit JSON, show field-level feedback, and reload the directory on success.

### Request binding, validation, and rendering

The form serializes `code`, `name`, and optional `location` as JSON with `fetch`. Spring binds the request body to `DepartmentRequest`, then `@Valid` applies `javax.validation` constraints before the controller runs. The repository enforces code uniqueness through the database constraint; the advice converts that conflict into a `code` field error. The frontend maps returned `fieldErrors` to each input using `textContent` and `aria-invalid`, preserving entered values on failure. A successful response returns HTTP 201, resets the form, and reloads the table, providing the REST/JavaScript equivalent of Post-Redirect-Get.

### Local test on Windows

Run `mvn test-compile`, then deploy with `./run-local.ps1` and open `http://localhost:8080/staffhub-rest5/`. Submit a valid department and confirm the row appears with zero employees. Submit an existing code such as `ENG` and confirm the code field shows a duplicate message; submit a blank name and confirm its field-level message appears. The JSON endpoint is `POST http://localhost:8080/staffhub-rest5/api/departments`.

## Milestone 3: Employee Directory & Filtering

### Files touched

- `src/main/java/com/staffhub/model/EmploymentType.java` and `EmployeeSummary.java` define the employee response fields without exposing salary.
- `src/main/java/com/staffhub/repository/EmployeeRepository.java` performs department-scoped employee reads, applies optional filters/search with JDBC parameters, and toggles active status.
- `src/main/java/com/staffhub/service/EmployeeService.java` provides the employee operations; `src/main/java/com/staffhub/web/EmployeeController.java` binds the directory query and status PATCH endpoint.
- `src/main/webapp/index.html`, `app.js`, and `styles.css` make department names drill-down controls, add filterable employee results, render status and actions, and provide responsive layouts.

### Query binding, filtering, and rendering

Selecting a department requests `GET /api/departments/{id}/employees`. Spring binds optional `employmentType`, `active`, and `search` query parameters to controller arguments. The repository builds a parameterized SQL query constrained to that department, matching search text against lower-cased name and email. The ES module serializes filter controls with `URLSearchParams`, constructs result rows with DOM APIs and `textContent`, and uses `PATCH /api/employees/{id}/active` for the Deactivate/Reactivate action before refreshing the current result set.

### Local test on Windows

Run `mvn test-compile`, deploy with `./run-local.ps1`, and open `http://localhost:8080/staffhub-rest5/`. Select Engineering and try `?employmentType=FULL_TIME`, `?active=true`, or `?search=ada` on `http://localhost:8080/staffhub-rest5/api/departments/1/employees`. Use the row action and confirm its status changes; apply an Active filter and deactivate an employee to confirm the refreshed result honors the filter.

## Milestone 4: Full Employee CRUD & Delete Confirmation

### Files touched

- `src/main/java/com/staffhub/model/EmployeeRequest.java` adds request constraints; `EmployeeDetail.java` returns editable employee fields including optional salary.
- `src/main/java/com/staffhub/repository/EmployeeRepository.java` adds employee lookup, insert, update, and delete queries; `EmployeeService.java` normalizes optional values and applies domain defaults.
- `src/main/java/com/staffhub/web/EmployeeController.java` exposes GET-one, POST, PUT, and DELETE routes; `DepartmentRepository.java`, `DepartmentService.java`, and `DepartmentController.java` add department deletion.
- `src/main/java/com/staffhub/web/ApiExceptionHandler.java` maps duplicate emails to an email field error and restricted department deletes to a friendly HTTP 409 response.
- `src/main/webapp/index.html`, `app.js`, and `styles.css` add the employee create/edit dialog, validation feedback, confirmed delete actions, and department delete control.

### Request binding, validation, and rendering

The dialog sends JSON to `POST /api/employees` or `PUT /api/employees/{id}`. Spring binds it to `EmployeeRequest` and `@Valid` checks name/email constraints, hire date not in the future, and non-negative salary. The repository persists validated values with JDBC; duplicate email constraints are translated into an email field error. The frontend maps the returned field errors to the dialog and uses `window.confirm` before employee deletion. Deleting a department with employees violates the foreign key and is translated by the advice into a friendly conflict response shown on the department list.

### Local test on Windows

Run `mvn test-compile`, deploy with `./run-local.ps1`, and open `http://localhost:8080/staffhub-rest5/`. From a department, create an employee, edit the record, then delete it and accept the confirmation. Try a duplicate email, a future hire date, and a negative salary to check field errors. Attempt to delete Engineering while its employees remain and confirm the friendly conflict message; an empty department can be deleted successfully.

## Milestone 5: Simple Session Authentication

### Files touched

- `src/main/java/com/staffhub/model/AppRole.java`, `AuthenticatedUser.java`, `AuthSession.java`, and `LoginRequest.java` define roles, session identity, and login binding.
- `src/main/java/com/staffhub/service/AuthService.java` validates the two demo accounts; `src/main/java/com/staffhub/web/AuthController.java` handles login, session restore, and logout.
- `src/main/java/com/staffhub/web/AuthInterceptor.java` protects API routes, allowing reads to both roles and write methods only to `HR_ADMIN`; `ApiExceptionHandler.java` maps missing sessions and forbidden writes to JSON 401/403 responses.
- `src/main/java/com/staffhub/config/AppConfig.java` registers the interceptor. `EmployeeSummary.java`, `EmployeeDetail.java`, `EmployeeRepository.java`, and `EmployeeController.java` expose salary only to HR responses.
- `src/main/webapp/index.html`, `app.js`, and `styles.css` add sign-in/session UI, hide write controls for viewers, display salary to HR, and repair the employee dialog styling.

### Request binding, authorization, and rendering

The login form sends JSON to `POST /api/auth/login`; Spring binds it to `LoginRequest` and validates required credentials. A successful login creates an `HttpSession` containing the username and role. Subsequent same-origin `fetch` calls carry the session cookie. The MVC interceptor protects `/api/**` except login/session/logout and health, denies non-read methods to `VIEWER`, and attaches the authenticated identity to requests. Employee read controllers redact salary for viewers, and Jackson omits the null salary field; the frontend additionally hides salary and management controls based on `/api/auth/session`.

### Local test on Windows

Run `mvn test-compile`, deploy with `./run-local.ps1`, start Tomcat, and open `http://localhost:8080/staffhub-rest5/`. Sign in as `hr / hr123` and confirm employee salary and write controls are visible. Sign out and sign in as `viewer / viewer123`; confirm salary and write controls are absent. Verify `GET /api/departments` works for both, and that viewer `POST`, `PUT`, `PATCH`, or `DELETE` requests return HTTP 403 while requests without a session return HTTP 401.
