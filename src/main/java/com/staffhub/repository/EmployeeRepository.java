package com.staffhub.repository;

import com.staffhub.model.EmployeeSummary;
import com.staffhub.model.EmployeeDetail;
import com.staffhub.model.EmployeeRequest;
import com.staffhub.model.EmploymentType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Repository
public class EmployeeRepository {
    private static final String EMPLOYEE_COLUMNS = """
            SELECT e.id, e.department_id, e.full_name, e.email, e.job_title,
                 e.employment_type, e.salary, COALESCE(e.active, TRUE) AS active, e.hire_date
            FROM employees e
            """;
        private static final String EMPLOYEE_DETAIL_COLUMNS = """
             SELECT e.id, e.department_id, e.full_name, e.email, e.job_title,
                 e.employment_type, e.salary, COALESCE(e.active, TRUE) AS active, e.hire_date
             FROM employees e
             """;

    private final JdbcTemplate jdbcTemplate;

    public EmployeeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<EmployeeSummary> findByDepartment(
            long departmentId,
            EmploymentType employmentType,
            Boolean active,
            String search
    ) {
        StringBuilder sql = new StringBuilder(EMPLOYEE_COLUMNS)
                .append(" WHERE e.department_id = ?");
        List<Object> parameters = new ArrayList<>();
        parameters.add(departmentId);

        if (employmentType != null) {
            sql.append(" AND e.employment_type = ?");
            parameters.add(employmentType.name());
        }
        if (active != null) {
            sql.append(" AND COALESCE(e.active, TRUE) = ?");
            parameters.add(active);
        }
        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
            sql.append(" AND (LOWER(e.full_name) LIKE ? OR LOWER(e.email) LIKE ?)");
            parameters.add(pattern);
            parameters.add(pattern);
        }

        sql.append(" ORDER BY LOWER(e.full_name), e.id");
        return jdbcTemplate.query(sql.toString(), employeeRowMapper(), parameters.toArray());
    }

    public Optional<EmployeeSummary> toggleActive(long employeeId) {
        int updated = jdbcTemplate.update(
                "UPDATE employees SET active = NOT COALESCE(active, TRUE) WHERE id = ?",
                employeeId
        );
        if (updated == 0) {
            return Optional.empty();
        }

        EmployeeSummary employee = jdbcTemplate.queryForObject(
                EMPLOYEE_COLUMNS + " WHERE e.id = ?",
                employeeRowMapper(),
                employeeId
        );
        return Optional.of(employee);
    }

    public Optional<EmployeeDetail> findById(long employeeId) {
        return findDetail(EMPLOYEE_DETAIL_COLUMNS + " WHERE e.id = ?", employeeId);
    }

    public EmployeeDetail create(EmployeeRequest request) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        PreparedStatementCreator statementCreator = connection -> {
            var statement = connection.prepareStatement(
                    """
                    INSERT INTO employees
                        (department_id, full_name, email, job_title, employment_type, salary, active, hire_date)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """,
                    Statement.RETURN_GENERATED_KEYS
            );
            bindRequest(statement, request);
            return statement;
        };

        jdbcTemplate.update(statementCreator, keyHolder);
        return findById(keyHolder.getKey().longValue()).orElseThrow();
    }

    public Optional<EmployeeDetail> update(long employeeId, EmployeeRequest request) {
        int updated = jdbcTemplate.update(
                """
                UPDATE employees
                SET department_id = ?, full_name = ?, email = ?, job_title = ?, employment_type = ?,
                    salary = ?, active = ?, hire_date = ?
                WHERE id = ?
                """,
                request.getDepartmentId(),
                request.getFullName(),
                request.getEmail(),
                request.getJobTitle(),
                request.getEmploymentType().name(),
                request.getSalary(),
                request.getActive(),
                Date.valueOf(request.getHireDate()),
                employeeId
        );
        return updated == 0 ? Optional.empty() : findById(employeeId);
    }

    public boolean deleteById(long employeeId) {
        return jdbcTemplate.update("DELETE FROM employees WHERE id = ?", employeeId) > 0;
    }

    private void bindRequest(java.sql.PreparedStatement statement, EmployeeRequest request) throws java.sql.SQLException {
        statement.setLong(1, request.getDepartmentId());
        statement.setString(2, request.getFullName());
        statement.setString(3, request.getEmail());
        statement.setString(4, request.getJobTitle());
        statement.setString(5, request.getEmploymentType().name());
        statement.setBigDecimal(6, request.getSalary());
        statement.setBoolean(7, request.getActive());
        statement.setDate(8, Date.valueOf(request.getHireDate()));
    }

    private Optional<EmployeeDetail> findDetail(String sql, long employeeId) {
        List<EmployeeDetail> matches = jdbcTemplate.query(sql, employeeDetailRowMapper(), employeeId);
        return matches.stream().findFirst();
    }

    private RowMapper<EmployeeSummary> employeeRowMapper() {
        return (resultSet, rowNumber) -> new EmployeeSummary(
                resultSet.getLong("id"),
                resultSet.getLong("department_id"),
                resultSet.getString("full_name"),
                resultSet.getString("email"),
                resultSet.getString("job_title"),
                EmploymentType.valueOf(resultSet.getString("employment_type")),
                resultSet.getBigDecimal("salary"),
                resultSet.getBoolean("active"),
                resultSet.getDate("hire_date").toLocalDate()
        );
    }

    private RowMapper<EmployeeDetail> employeeDetailRowMapper() {
        return (resultSet, rowNumber) -> new EmployeeDetail(
                resultSet.getLong("id"),
                resultSet.getLong("department_id"),
                resultSet.getString("full_name"),
                resultSet.getString("email"),
                resultSet.getString("job_title"),
                EmploymentType.valueOf(resultSet.getString("employment_type")),
                resultSet.getBigDecimal("salary"),
                resultSet.getBoolean("active"),
                resultSet.getDate("hire_date").toLocalDate()
        );
    }
}