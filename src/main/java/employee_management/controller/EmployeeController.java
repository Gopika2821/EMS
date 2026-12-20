package employee_management.controller;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import employee_management.model.Employee;
import employee_management.service.EmployeeService;
import org.springframework.web.bind.annotation.*;
import employee_management.model.ApiResponse;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // GET: Retrieve all employees
    @GetMapping
    public List<Employee> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    // POST: Add a new employee
   @PostMapping
public ResponseEntity<ApiResponse> addEmployee(
        @Valid @RequestBody Employee employee) {

    if (employeeService.existsByEmail(employee.getEmail())) {
        ApiResponse response =
                new ApiResponse("Email already exists!", 409);

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(response);
    }

    employeeService.addEmployee(employee);

    ApiResponse response =
            new ApiResponse("Employee added successfully!", 201);

    return ResponseEntity.status(HttpStatus.CREATED)
            .body(response);
}
    // PUT: Update employee details
@PutMapping("/{id}")
public ResponseEntity<ApiResponse> updateEmployee(
        @PathVariable int id,
        @Valid @RequestBody Employee employee) {

    int rowsUpdated = employeeService.updateEmployee(id, employee);

    if (rowsUpdated == 0) {
        ApiResponse response = new ApiResponse("Employee not found!", 404);

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(response);
    }

    ApiResponse response =
            new ApiResponse("Employee updated successfully!", 200);

    return ResponseEntity.ok(response);
}
// DELETE: Remove employee
@DeleteMapping("/{id}")
public ResponseEntity<ApiResponse> deleteEmployee(@PathVariable int id) {

    int rowsDeleted = employeeService.deleteEmployee(id);

    if (rowsDeleted == 0) {
        ApiResponse response = new ApiResponse("Employee not found!", 404);

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(response);
    }

    ApiResponse response =
            new ApiResponse("Employee deleted successfully!", 200);

    return ResponseEntity.ok(response);
}
}

