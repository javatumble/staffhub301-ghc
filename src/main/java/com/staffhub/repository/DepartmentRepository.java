package com.staffhub.repository;

import com.staffhub.model.DepartmentSummary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Statement;
import java.util.List;

@Repository
public class DepartmentRepository {
    private final JdbcTemplate jdbcTemplate;

    public DepartmentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<DepartmentSummary> findAllWithEmployeeCounts() {
        String sql = """
                SELECT d.id, d.code, d.name, d.location, COUNT(e.id) AS employee_count
                FROM departments d
                LEFT JOIN employees e ON e.department_id = d.id
                GROUP BY d.id, d.code, d.name, d.location
                ORDER BY d.name, d.id
                """;
        return jdbcTemplate.query(sql, (resultSet, rowNumber) -> new DepartmentSummary(
                resultSet.getLong("id"),
                resultSet.getString("code"),
                resultSet.getString("name"),
                resultSet.getString("location"),
                resultSet.getLong("employee_count")
        ));
    }

    public DepartmentSummary create(String code, String name, String location) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        PreparedStatementCreator statementCreator = connection -> {
            var statement = connection.prepareStatement(
                    "INSERT INTO departments (code, name, location) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            statement.setString(1, code);
            statement.setString(2, name);
            statement.setString(3, location);
            return statement;
        };

        jdbcTemplate.update(statementCreator, keyHolder);
        long id = keyHolder.getKey().longValue();
        return new DepartmentSummary(id, code, name, location, 0);
    }

    public boolean deleteById(long departmentId) {
        return jdbcTemplate.update("DELETE FROM departments WHERE id = ?", departmentId) > 0;
    }
}