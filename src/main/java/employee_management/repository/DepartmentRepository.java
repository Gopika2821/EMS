package employee_management.repository;

import employee_management.model.Department;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class DepartmentRepository {

    private final JdbcTemplate jdbcTemplate;

    public DepartmentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Department> getAllDepartments() {

        String sql = "SELECT * FROM departments";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Department department = new Department();

            department.setDepartmentId(rs.getInt("department_id"));
            department.setDepartmentName(rs.getString("department_name"));

            return department;
        });
    }
}