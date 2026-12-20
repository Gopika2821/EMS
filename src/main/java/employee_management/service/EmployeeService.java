package employee_management.service;

import employee_management.model.Employee;
import employee_management.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import employee_management.controller.exception.DuplicateEmailException;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // GET: Retrieve all employees
    public List<Employee> getAllEmployees() {
        return employeeRepository.getAllEmployees();
    }

    // POST: Add a new employee
    public void addEmployee(Employee employee) {
        employeeRepository.addEmployee(employee);
    }
    // PUT: Update employee details
public int updateEmployee(int id, Employee employee) {

    if (employeeRepository.existsByEmailAndNotId(employee.getEmail(), id)) {
       throw new DuplicateEmailException("Email already exists for another employee");
    }

    return employeeRepository.updateEmployee(id, employee);
}

// DELETE: Remove employee
public int deleteEmployee(int id) {
    return employeeRepository.deleteEmployee(id);
}

// Check whether email already exists
public boolean existsByEmail(String email) {
    return employeeRepository.existsByEmail(email);
}
}
