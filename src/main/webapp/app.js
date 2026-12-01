const healthIndicator = document.querySelector("[data-health]");
const loginScreen = document.querySelector("[data-login-screen]");
const loginForm = document.querySelector("[data-login-form]");
const loginFeedback = document.querySelector("[data-login-feedback]");
const loginSubmit = document.querySelector("[data-login-submit]");
const appShell = document.querySelector("[data-app-shell]");
const authNavigation = document.querySelector("[data-auth-nav]");
const accountControls = document.querySelector("[data-account-controls]");
const accountIdentity = document.querySelector("[data-account-identity]");
const departmentBody = document.querySelector("[data-department-body]");
const departmentTotal = document.querySelector("[data-department-total]");
const feedback = document.querySelector("[data-feedback]");
const departmentActionsHeader = document.querySelector(
  "[data-department-actions-header]",
);
const departmentForm = document.querySelector("[data-department-form]");
const createFeedback = document.querySelector("[data-create-feedback]");
const submitDepartmentButton = document.querySelector(
  "[data-submit-department]",
);
const employeeHeading = document.querySelector("[data-employee-heading]");
const employeeSubtitle = document.querySelector("[data-employee-subtitle]");
const employeeDirectory = document.querySelector("[data-employee-directory]");
const employeeFilters = document.querySelector("[data-employee-filters]");
const employeeBody = document.querySelector("[data-employee-body]");
const employeeCount = document.querySelector("[data-employee-count]");
const employeeFeedback = document.querySelector("[data-employee-feedback]");
const employeeSalaryColumn = document.querySelector("[data-salary-column]");
const employeeActionsColumn = document.querySelector("[data-actions-column]");
const employeeDialog = document.querySelector("[data-employee-dialog]");
const employeeForm = document.querySelector("[data-employee-form]");
const employeeDialogTitle = document.querySelector(
  "[data-employee-dialog-title]",
);
const employeeDialogFeedback = document.querySelector(
  "[data-employee-dialog-feedback]",
);
let selectedDepartment = null;
let editingEmployeeId = null;
let currentUser = null;

function setHealth(isHealthy) {
  healthIndicator.classList.toggle("is-down", !isHealthy);
  healthIndicator.querySelector("span:last-child").textContent = isHealthy
    ? "Service online"
    : "Service unavailable";
}

async function checkHealth() {
  try {
    const response = await fetch("./api/health", {
      headers: { Accept: "application/json" },
    });
    if (!response.ok) {
      throw new Error("Health check failed");
    }
    const health = await response.json();
    setHealth(health.status === "UP" && health.database === "UP");
  } catch (error) {
    setHealth(false);
  }
}

function showLoginScreen() {
  currentUser = null;
  loginScreen.hidden = false;
  appShell.hidden = true;
  authNavigation.hidden = true;
  accountControls.hidden = true;
  document.querySelectorAll("[data-requires-hr]").forEach((control) => {
    control.hidden = true;
  });
  employeeSalaryColumn.hidden = true;
  employeeActionsColumn.hidden = true;
  departmentActionsHeader.hidden = true;
  document.querySelector("[data-salary-field]").hidden = true;
  if (employeeDialog.open) {
    employeeDialog.close();
  }
}

function showAuthenticatedUser(session) {
  currentUser = session;
  loginScreen.hidden = true;
  appShell.hidden = false;
  authNavigation.hidden = false;
  accountControls.hidden = false;
  accountIdentity.textContent = `${session.username} / ${session.role}`;

  const canManage = session.role === "HR_ADMIN";
  document.querySelectorAll("[data-requires-hr]").forEach((control) => {
    control.hidden = !canManage;
  });
  employeeSalaryColumn.hidden = !canManage;
  employeeActionsColumn.hidden = !canManage;
  departmentActionsHeader.hidden = !canManage;
  document.querySelector("[data-salary-field]").hidden = !canManage;
}

async function initializeApp() {
  await checkHealth();
  try {
    const response = await fetch("./api/auth/session", {
      headers: { Accept: "application/json" },
    });
    if (!response.ok) {
      throw new Error("Session lookup failed");
    }
    const session = await response.json();
    if (!session.authenticated) {
      showLoginScreen();
      return;
    }
    showAuthenticatedUser(session);
    await loadDepartments();
  } catch (error) {
    showLoginScreen();
    loginFeedback.textContent =
      "StaffHub could not check your session. Refresh to try again.";
  }
}

async function login(event) {
  event.preventDefault();
  loginFeedback.textContent = "";
  loginSubmit.disabled = true;
  try {
    const response = await fetch("./api/auth/login", {
      method: "POST",
      headers: {
        Accept: "application/json",
        "Content-Type": "application/json",
      },
      body: JSON.stringify(Object.fromEntries(new FormData(loginForm))),
    });
    const payload = await response.json();
    if (!response.ok) {
      loginFeedback.textContent = payload.message || "Sign in failed.";
      return;
    }
    loginForm.reset();
    showAuthenticatedUser(payload);
    await loadDepartments();
  } catch (error) {
    loginFeedback.textContent =
      "StaffHub could not sign you in. Check the service and try again.";
  } finally {
    loginSubmit.disabled = false;
  }
}

async function logout() {
  try {
    await fetch("./api/auth/logout", { method: "POST" });
  } finally {
    showLoginScreen();
    loginForm.reset();
    loginFeedback.textContent = "You have signed out.";
  }
}

function createCell(value, className = "") {
  const cell = document.createElement("td");
  cell.textContent = value || "—";
  if (className) {
    cell.className = className;
  }
  return cell;
}

function renderDepartments(departments) {
  const canManage = currentUser?.role === "HR_ADMIN";
  departmentActionsHeader.hidden = !canManage;
  departmentTotal.textContent = String(departments.length);
  departmentBody.replaceChildren();

  if (departments.length === 0) {
    const row = document.createElement("tr");
    const cell = createCell("No departments found.", "table-message");
    cell.colSpan = 5;
    row.append(cell);
    departmentBody.append(row);
    return;
  }

  for (const department of departments) {
    const row = document.createElement("tr");
    const name = document.createElement("td");
    const departmentLink = document.createElement("button");
    departmentLink.className = "department-link";
    departmentLink.type = "button";
    departmentLink.textContent = department.name;
    departmentLink.setAttribute(
      "aria-label",
      `View employees in ${department.name}`,
    );
    departmentLink.addEventListener("click", () => openDepartment(department));
    name.append(departmentLink);
    const actions = document.createElement("td");
    actions.hidden = !canManage;
    if (canManage) {
      const deleteButton = document.createElement("button");
      deleteButton.className = "department-action";
      deleteButton.type = "button";
      deleteButton.dataset.deleteDepartment = "";
      deleteButton.setAttribute("aria-label", `Delete ${department.name}`);
      deleteButton.textContent = "Delete";
      deleteButton.addEventListener("click", () =>
        deleteDepartment(department),
      );
      actions.append(deleteButton);
    }
    row.append(
      name,
      createCell(department.code, "code-cell"),
      createCell(department.location),
      createCell(String(department.employeeCount), "numeric count-cell"),
      actions,
    );
    departmentBody.append(row);
  }
}

function renderEmployees(employees) {
  const canManage = currentUser?.role === "HR_ADMIN";
  employeeSalaryColumn.hidden = !canManage;
  employeeActionsColumn.hidden = !canManage;
  employeeCount.textContent = `${employees.length} ${employees.length === 1 ? "employee" : "employees"}`;
  employeeBody.replaceChildren();

  if (employees.length === 0) {
    const row = document.createElement("tr");
    const cell = createCell(
      "No employees match these filters.",
      "table-message",
    );
    cell.colSpan = canManage ? 8 : 6;
    row.append(cell);
    employeeBody.append(row);
    return;
  }

  const employmentLabels = {
    FULL_TIME: "Full time",
    PART_TIME: "Part time",
    CONTRACT: "Contract",
  };

  for (const employee of employees) {
    const row = document.createElement("tr");
    const name = createCell(employee.fullName, "department-name");
    const statusCell = document.createElement("td");
    const status = document.createElement("span");
    status.className = `status-label ${employee.active ? "is-active" : "is-inactive"}`;
    status.textContent = employee.active ? "Active" : "Inactive";
    statusCell.append(status);

    const salaryCell = createCell(
      employee.salary == null
        ? ""
        : new Intl.NumberFormat(undefined, {
            style: "currency",
            currency: "USD",
          }).format(Number(employee.salary)),
    );
    salaryCell.hidden = !canManage;
    const actionCell = document.createElement("td");
    actionCell.hidden = !canManage;
    if (canManage) {
      const actions = [
        {
          action: "toggle",
          label: employee.active ? "Deactivate" : "Reactivate",
          className: "employee-action",
        },
        {
          action: "edit",
          label: "Edit",
          className: "employee-action employee-action--edit",
        },
        {
          action: "delete",
          label: "Delete",
          className: "employee-action employee-action--delete",
        },
      ];
      for (const item of actions) {
        const button = document.createElement("button");
        button.className = item.className;
        button.type = "button";
        button.dataset.employeeAction = item.action;
        button.dataset.employeeId = String(employee.id);
        button.dataset.employeeName = employee.fullName;
        button.textContent = item.label;
        button.setAttribute("aria-label", `${item.label} ${employee.fullName}`);
        actionCell.append(button);
      }
    }

    row.append(
      name,
      createCell(employee.email),
      createCell(employee.jobTitle),
      createCell(
        employmentLabels[employee.employmentType] || employee.employmentType,
      ),
      salaryCell,
      statusCell,
      createCell(employee.hireDate),
      actionCell,
    );
    employeeBody.append(row);
  }
}

async function loadDepartments() {
  try {
    const response = await fetch("./api/departments", {
      headers: { Accept: "application/json" },
    });
    if (!response.ok) {
      throw new Error("Department request failed");
    }
    renderDepartments(await response.json());
    feedback.textContent = "";
  } catch (error) {
    departmentTotal.textContent = "--";
    departmentBody.replaceChildren();
    const row = document.createElement("tr");
    const cell = createCell(
      "Department data could not be loaded.",
      "table-message",
    );
    cell.colSpan = 5;
    row.append(cell);
    departmentBody.append(row);
    feedback.textContent =
      "Check that the StaffHub service is running, then refresh this page.";
  }
}

async function loadEmployees() {
  if (!selectedDepartment) {
    return;
  }

  const parameters = new URLSearchParams();
  for (const [name, value] of new FormData(employeeFilters)) {
    if (!value) {
      continue;
    }
    parameters.set(name, value);
  }

  const query = parameters.toString();
  const path = `./api/departments/${selectedDepartment.id}/employees`;
  try {
    const response = await fetch(query ? `${path}?${query}` : path, {
      headers: { Accept: "application/json" },
    });
    if (!response.ok) {
      throw new Error("Employee request failed");
    }
    renderEmployees(await response.json());
    employeeFeedback.textContent = "";
  } catch (error) {
    employeeCount.textContent = "-- employees";
    employeeBody.replaceChildren();
    const row = document.createElement("tr");
    const cell = createCell(
      "Employee data could not be loaded.",
      "table-message",
    );
    cell.colSpan = 7;
    row.append(cell);
    employeeBody.append(row);
    employeeFeedback.textContent =
      "Check the StaffHub service, then try again.";
  }
}

function showView(viewId) {
  const links = document.querySelectorAll("[data-view]");
  for (const view of document.querySelectorAll(".view")) {
    view.hidden = view.id !== viewId;
  }
  for (const link of links) {
    const isActive = link.dataset.view === viewId;
    link.classList.toggle("is-active", isActive);
    if (isActive) {
      link.setAttribute("aria-current", "page");
    } else {
      link.removeAttribute("aria-current");
    }
  }
}

async function openDepartment(department) {
  selectedDepartment = department;
  employeeHeading.textContent = department.name;
  employeeSubtitle.textContent = `${department.code} / ${department.location || "Location not set"}`;
  employeeFilters.reset();
  employeeDirectory.hidden = false;
  showView("employees");
  await loadEmployees();
}

function clearEmployeeFormErrors() {
  for (const control of employeeForm.querySelectorAll(
    "input[name], select[name]",
  )) {
    control.removeAttribute("aria-invalid");
  }
  for (const error of employeeForm.querySelectorAll("[data-employee-error]")) {
    error.textContent = "";
  }
  employeeDialogFeedback.textContent = "";
  employeeDialogFeedback.className = "dialog-feedback";
}

function showEmployeeFormErrors(payload) {
  for (const [name, message] of Object.entries(payload.fieldErrors || {})) {
    const control = employeeForm.elements.namedItem(name);
    const error = employeeForm.querySelector(`[data-employee-error="${name}"]`);
    if (control && error) {
      control.setAttribute("aria-invalid", "true");
      error.textContent = message;
    }
  }
  employeeDialogFeedback.textContent =
    payload.message || "The employee could not be saved.";
  employeeDialogFeedback.classList.add("is-error");
}

async function openEmployeeForm(employeeId = null) {
  if (!selectedDepartment) {
    return;
  }

  editingEmployeeId = employeeId;
  employeeForm.reset();
  clearEmployeeFormErrors();
  employeeForm.elements.namedItem("departmentId").value = String(
    selectedDepartment.id,
  );
  employeeForm.elements.namedItem("employmentType").value = "FULL_TIME";
  employeeForm.elements.namedItem("active").checked = true;
  employeeForm.elements.namedItem("hireDate").max = new Date()
    .toISOString()
    .slice(0, 10);
  employeeDialogTitle.textContent =
    employeeId === null ? "New Employee" : "Edit Employee";

  if (employeeId !== null) {
    try {
      const response = await fetch(`./api/employees/${employeeId}`, {
        headers: { Accept: "application/json" },
      });
      if (!response.ok) {
        throw new Error("Employee could not be loaded");
      }
      const employee = await response.json();
      for (const name of [
        "fullName",
        "email",
        "jobTitle",
        "employmentType",
        "salary",
        "hireDate",
      ]) {
        employeeForm.elements.namedItem(name).value = employee[name] ?? "";
      }
      employeeForm.elements.namedItem("active").checked = employee.active;
      employeeForm.elements.namedItem("departmentId").value = String(
        employee.departmentId,
      );
    } catch (error) {
      employeeFeedback.textContent = "Employee details could not be loaded.";
      return;
    }
  }

  employeeDialog.showModal();
}

async function saveEmployee(event) {
  event.preventDefault();
  clearEmployeeFormErrors();
  const values = Object.fromEntries(new FormData(employeeForm));
  const payload = {
    ...values,
    departmentId: Number(values.departmentId),
    salary: values.salary ? Number(values.salary) : null,
    active: employeeForm.elements.namedItem("active").checked,
  };
  const isEditing = editingEmployeeId !== null;
  const url = isEditing
    ? `./api/employees/${editingEmployeeId}`
    : "./api/employees";

  try {
    const response = await fetch(url, {
      method: isEditing ? "PUT" : "POST",
      headers: {
        Accept: "application/json",
        "Content-Type": "application/json",
      },
      body: JSON.stringify(payload),
    });
    const result = await response.json();
    if (!response.ok) {
      showEmployeeFormErrors(result);
      return;
    }

    employeeDialog.close();
    await loadEmployees();
    employeeFeedback.textContent = isEditing
      ? `${result.fullName} was updated.`
      : `${result.fullName} was added.`;
  } catch (error) {
    employeeDialogFeedback.textContent =
      "The employee could not be saved. Check the service and try again.";
    employeeDialogFeedback.className = "dialog-feedback is-error";
  }
}

async function deleteEmployee(employeeId, employeeName) {
  if (!window.confirm(`Delete ${employeeName}? This cannot be undone.`)) {
    return;
  }

  try {
    const response = await fetch(`./api/employees/${employeeId}`, {
      method: "DELETE",
    });
    if (!response.ok) {
      throw new Error("Employee could not be deleted");
    }
    await loadEmployees();
    employeeFeedback.textContent = `${employeeName} was deleted.`;
  } catch (error) {
    employeeFeedback.textContent = "Employee could not be deleted. Try again.";
  }
}

async function deleteDepartment(department) {
  if (!window.confirm(`Delete ${department.name}?`)) {
    return;
  }

  try {
    const response = await fetch(`./api/departments/${department.id}`, {
      method: "DELETE",
      headers: { Accept: "application/json" },
    });
    if (!response.ok) {
      const payload = await response.json().catch(() => ({}));
      feedback.textContent =
        payload.message || "Department could not be deleted.";
      return;
    }
    if (selectedDepartment?.id === department.id) {
      selectedDepartment = null;
    }
    await loadDepartments();
  } catch (error) {
    feedback.textContent = "Department could not be deleted. Try again.";
  }
}

function clearDepartmentFieldError(name) {
  const control = departmentForm.elements.namedItem(name);
  const error = departmentForm.querySelector(`[data-field-error="${name}"]`);
  control?.removeAttribute("aria-invalid");
  if (error) {
    error.textContent = "";
  }
}

function clearDepartmentErrors() {
  for (const input of departmentForm.querySelectorAll("input[name]")) {
    clearDepartmentFieldError(input.name);
  }
  createFeedback.textContent = "";
  createFeedback.className = "form-feedback";
}

function showDepartmentErrors(payload) {
  const fieldErrors = payload.fieldErrors || {};
  for (const [name, message] of Object.entries(fieldErrors)) {
    const control = departmentForm.elements.namedItem(name);
    const error = departmentForm.querySelector(`[data-field-error="${name}"]`);
    if (control && error) {
      control.setAttribute("aria-invalid", "true");
      error.textContent = message;
    }
  }
  createFeedback.textContent =
    payload.message || "The department could not be created.";
  createFeedback.classList.add("is-error");
}

async function createDepartment(event) {
  event.preventDefault();
  clearDepartmentErrors();
  submitDepartmentButton.disabled = true;

  try {
    const formData = new FormData(departmentForm);
    const response = await fetch("./api/departments", {
      method: "POST",
      headers: {
        Accept: "application/json",
        "Content-Type": "application/json",
      },
      body: JSON.stringify(Object.fromEntries(formData)),
    });
    const payload = await response.json();
    if (!response.ok) {
      showDepartmentErrors(payload);
      return;
    }

    departmentForm.reset();
    await loadDepartments();
    createFeedback.textContent = `${payload.name} was added to the directory.`;
    createFeedback.className = "form-feedback is-success";
  } catch (error) {
    createFeedback.textContent =
      "The department could not be saved. Check the service and try again.";
    createFeedback.className = "form-feedback is-error";
  } finally {
    submitDepartmentButton.disabled = false;
  }
}

departmentForm.addEventListener("submit", createDepartment);
for (const input of departmentForm.querySelectorAll("input[name]")) {
  input.addEventListener("input", () => clearDepartmentFieldError(input.name));
}

function setupNavigation() {
  const links = document.querySelectorAll("[data-view]");

  for (const link of links) {
    link.addEventListener("click", () => {
      const selectedView = link.dataset.view;
      showView(selectedView);
      if (selectedView === "departments") {
        void loadDepartments();
      }
      if (selectedView === "employees" && selectedDepartment) {
        employeeDirectory.hidden = false;
        void loadEmployees();
      } else if (selectedView === "employees") {
        employeeDirectory.hidden = true;
        employeeHeading.textContent = "Employees";
        employeeSubtitle.textContent =
          "Choose a department from Departments to view its employees.";
      }
    });
  }
}

document
  .querySelector("[data-back-departments]")
  .addEventListener("click", () => {
    showView("departments");
    void loadDepartments();
  });

employeeFilters.addEventListener("submit", (event) => {
  event.preventDefault();
  void loadEmployees();
});

document.querySelector("[data-clear-filters]").addEventListener("click", () => {
  employeeFilters.reset();
  void loadEmployees();
});

employeeBody.addEventListener("click", async (event) => {
  const action = event.target.closest("[data-employee-action]");
  if (!action) {
    return;
  }

  const { employeeId, employeeName } = action.dataset;
  if (action.dataset.employeeAction === "edit") {
    await openEmployeeForm(Number(employeeId));
    return;
  }
  if (action.dataset.employeeAction === "delete") {
    await deleteEmployee(Number(employeeId), employeeName);
    return;
  }

  action.disabled = true;
  employeeFeedback.textContent = "";
  try {
    const response = await fetch(`./api/employees/${employeeId}/active`, {
      method: "PATCH",
      headers: { Accept: "application/json" },
    });
    if (!response.ok) {
      throw new Error("Employee status update failed");
    }
    await loadEmployees();
  } catch (error) {
    employeeFeedback.textContent =
      "Employee status could not be updated. Try again.";
    action.disabled = false;
  }
});

document.querySelector("[data-new-employee]").addEventListener("click", () => {
  void openEmployeeForm();
});

employeeForm.addEventListener("submit", saveEmployee);
employeeForm.addEventListener("input", (event) => {
  const name = event.target.name;
  if (!name) {
    return;
  }
  event.target.removeAttribute("aria-invalid");
  const error = employeeForm.querySelector(`[data-employee-error="${name}"]`);
  if (error) {
    error.textContent = "";
  }
});

document
  .querySelector("[data-close-employee-dialog]")
  .addEventListener("click", () => employeeDialog.close());
document
  .querySelector("[data-cancel-employee]")
  .addEventListener("click", () => employeeDialog.close());

loginForm.addEventListener("submit", login);
document.querySelector("[data-logout]").addEventListener("click", () => {
  void logout();
});

setupNavigation();
void initializeApp();
