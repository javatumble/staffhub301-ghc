MERGE INTO departments (id, code, name, location) KEY(id) VALUES
(1, 'ENG', 'Engineering', 'Building A'),
(2, 'HR', 'Human Resources', 'Building B'),
(3, 'FIN', 'Finance', 'Building B');

ALTER TABLE departments ALTER COLUMN id RESTART WITH 4;

MERGE INTO employees (id, department_id, full_name, email, job_title, employment_type, salary, active, hire_date) KEY(id) VALUES
(1, 1, 'Ada Lovelace', 'ada@staffhub.example', 'Principal Engineer', 'FULL_TIME', 145000, TRUE, DATEADD('DAY', -900, CURRENT_DATE)),
(2, 1, 'Liam O''Connor', 'liam@staffhub.example', 'Backend Developer', 'FULL_TIME', 98000, TRUE, DATEADD('DAY', -300, CURRENT_DATE)),
(3, 2, 'Maria Garcia', 'maria@staffhub.example', 'HR Manager', 'FULL_TIME', 87000, TRUE, DATEADD('DAY', -1500, CURRENT_DATE)),
(4, 3, 'Chen Wei', 'chen@staffhub.example', 'Accounting Contractor', 'CONTRACT', 60000, FALSE, DATEADD('DAY', -120, CURRENT_DATE));

ALTER TABLE employees ALTER COLUMN id RESTART WITH 5;
