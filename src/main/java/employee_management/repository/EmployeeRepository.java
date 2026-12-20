
package employee_management.repository;

import employee_management.model.Employee;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class EmployeeRepository {

    private final JdbcTemplate jdbcTemplate;

    public EmployeeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    
public List<Employee> getAllEmployees() {
    String sql = "SELECT e.*, d.department_name " +
                 "FROM employees e " +
                 "JOIN departments d " +
                 "ON e.department_id = d.department_id " +
                 "ORDER BY e.employee_id ASC";

    return jdbcTemplate.query(sql, (rs, rowNum) -> {
        Employee employee = new Employee();

        employee.setEmployeeId(rs.getInt("employee_id"));
        employee.setEmployeeName(rs.getString("employee_name"));
        employee.setEmail(rs.getString("email"));
        employee.setPhone(rs.getString("phone"));
        employee.setSalary(rs.getDouble("salary"));
        employee.setDepartmentId(rs.getInt("department_id"));
        employee.setDepartmentName(rs.getString("department_name"));

        return employee;
    });
}


    public void addEmployee(Employee employee) {
        String sql = "INSERT INTO employees " +
                "(employee_name, email, phone, salary, department_id) " +
                "VALUES (?, ?, ?, ?, ?)";

        jdbcTemplate.update(sql,
                employee.getEmployeeName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getSalary(),
                employee.getDepartmentId());
    }

    public int updateEmployee(int id, Employee employee) {
        String sql = "UPDATE employees SET employee_name = ?, email = ?, " +
                "phone = ?, salary = ?, department_id = ? " +
                "WHERE employee_id = ?";

        return jdbcTemplate.update(sql,
                employee.getEmployeeName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getSalary(),
                employee.getDepartmentId(),
                id);
    }

    public int deleteEmployee(int id) {
        String sql = "DELETE FROM employees WHERE employee_id = ?";
        return jdbcTemplate.update(sql, id);
    }
    public boolean existsByEmail(String email) {

    String sql = "SELECT COUNT(*) FROM employees WHERE email = ?";

    Integer count = jdbcTemplate.queryForObject(
            sql, Integer.class, email
    );

    return count != null && count > 0;
}

public boolean existsByEmailAndNotId(String email, int id) {

    String sql = "SELECT COUNT(*) FROM employees WHERE email = ? AND employee_id != ?";

    Integer count = jdbcTemplate.queryForObject(
            sql, Integer.class, email, id
    );

    return count != null && count > 0;
}
}