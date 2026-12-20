
// Store the ID of the employee being edited
let editingEmployeeId = null;
let allEmployees = [];

// GET: Load all employees
function loadEmployees() {

    fetch('/api/employees')
        .then(response => {
            if (!response.ok) {
                throw new Error('Failed to fetch employees');
            }
            return response.json();
        })
        .then(employees => {
            allEmployees = employees;

            const total = document.getElementById('totalEmployees');

total.textContent = employees.length;

displayEmployees(employees);

        })
        .catch(error => {
            console.error('Error:', error);
            alert('Unable to load employee details');
        });
}

// DISPLAY EMPLOYEES IN TABLE
function displayEmployees(employees) {

    const table = document.getElementById('employeeTable');
    table.innerHTML = '';

    employees.forEach(employee => {

        const row = `
            <tr>
                <td>${employee.employeeId}</td>
                <td>${employee.employeeName}</td>
                <td>${employee.email}</td>
                <td>${employee.phone}</td>
                <td>₹${employee.salary}</td>
                <td>${employee.departmentName}</td>
                <td>
                    <button class="btn btn-warning btn-sm"
                        onclick="editEmployee(${employee.employeeId})">
                        Edit
                    </button>

                    <button class="btn btn-danger btn-sm"
                        onclick="deleteEmployee(${employee.employeeId})">
                        Delete
                    </button>
                </td>
            </tr>
        `;

        table.innerHTML += row;
    });
}


// EDIT: Load selected employee details
function editEmployee(id) {

    fetch('/api/employees')
        .then(response => response.json())
        .then(employees => {

            const employee = employees.find(emp => emp.employeeId === id);

            if (!employee) {
                alert('Employee not found!');
                return;
            }

            document.getElementById('employeeName').value = employee.employeeName;
            document.getElementById('email').value = employee.email;
            document.getElementById('phone').value = employee.phone;
            document.getElementById('salary').value = employee.salary;
            document.getElementById('departmentId').value = employee.departmentId;

            editingEmployeeId = id;

            document.querySelector('#employeeForm button[type="submit"]').textContent =
                'Update Employee';
            document.getElementById('cancelEditButton').style.display = 'inline-block';
console.log("Cancel button is being displayed");
            document.getElementById('employeeForm').scrollIntoView({
                behavior: 'smooth'
            });
        })
        .catch(error => {
            console.error(error);
            alert('Unable to load employee details');
        });
}


// POST and PUT: Add or Update employee
document.getElementById('employeeForm').addEventListener('submit', function(event) {

    event.preventDefault();

    const employee = {
        employeeName: document.getElementById('employeeName').value,
        email: document.getElementById('email').value,
        phone: document.getElementById('phone').value,
        salary: Number(document.getElementById('salary').value),
        departmentId: Number(document.getElementById('departmentId').value)
    };

    const url = editingEmployeeId
        ? `/api/employees/${editingEmployeeId}`
        : '/api/employees';

    const method = editingEmployeeId ? 'PUT' : 'POST';

    fetch(url, {
        method: method,
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(employee)
    })
        .then(response => {
            if (!response.ok) {
                throw new Error('Operation failed');
            }
            return response.json();
        })
        .then(data => {

    document.getElementById('formMessage').textContent = data.message;

            document.getElementById('employeeForm').reset();

            editingEmployeeId = null;
            document.getElementById('cancelEditButton').style.display = 'none';

            document.getElementById('submitButton').textContent = 'Add Employee';

            loadEmployees();
        })
        .catch(error => {
            console.error(error);
            document.getElementById('formMessage').textContent =
                'Error saving employee!';
        });
});


// DELETE: Remove employee
function deleteEmployee(id) {

    if (!confirm('Are you sure you want to delete this employee?')) {
        return;
    }

    fetch(`/api/employees/${id}`, {
        method: 'DELETE'
    })
        .then(response => {
            if (!response.ok) {
                throw new Error('Failed to delete employee');
            }
            return response.json();
        })
        .then(data => {
    alert(data.message);
    loadEmployees();
    loadDepartmentStats();
})
        .catch(error => {
            console.error(error);
            alert('Error deleting employee!');
        });
}


// Run when page loads
window.onload = function() {
    loadEmployees();
    loadDepartments();
    loadDepartmentStats();
};

// SEARCH: Filter employees by name or email
// SEARCH AND DEPARTMENT FILTER
function applyEmployeeFilters() {

    const searchValue = document.getElementById('searchInput').value.toLowerCase();

    const departmentValue = document.getElementById('departmentFilter').value;

    const rows = document.querySelectorAll('#employeeTable tr');

    rows.forEach(row => {

        const name = row.cells[1].textContent.toLowerCase();
        const email = row.cells[2].textContent.toLowerCase();
        const department = row.cells[5].textContent;

        const matchesSearch =
            name.includes(searchValue) || email.includes(searchValue);

        const matchesDepartment =
            departmentValue === '' || department ===
            document.querySelector('#departmentFilter option:checked').textContent;

        row.style.display =
            matchesSearch && matchesDepartment ? '' : 'none';
    });
}

document.getElementById('searchInput')
    .addEventListener('input', applyEmployeeFilters);

document.getElementById('departmentFilter')
    .addEventListener('change', applyEmployeeFilters);
// LOAD DEPARTMENTS FROM DATABASE
function loadDepartments() {
    fetch('/api/departments')
        .then(response => response.json())
        .then(departments => {
            document.getElementById('totalDepartments').textContent = departments.length;
            const dropdown = document.getElementById('departmentId');
            const filterDropdown = document.getElementById('departmentFilter');
filterDropdown.innerHTML = '<option value="">All Departments</option>';

            dropdown.innerHTML = '<option value="">Select Department</option>';

            departments.forEach(department => {
                const option = document.createElement('option');

                option.value = department.departmentId;
                option.textContent = department.departmentName;

                dropdown.appendChild(option);
                const filterOption = document.createElement('option');
filterOption.value = department.departmentId;
filterOption.textContent = department.departmentName;
filterDropdown.appendChild(filterOption);
            });
        })
        .catch(error => {
            console.error('Error loading departments:', error);
            alert('Unable to load departments');
        });
}
// LOAD DEPARTMENT-WISE EMPLOYEE STATISTICS
function loadDepartmentStats() {

    Promise.all([
        fetch('/api/employees').then(response => response.json()),
        fetch('/api/departments').then(response => response.json())
    ])
    .then(([employees, departments]) => {

        const table = document.getElementById('departmentStats');
        table.innerHTML = '';

        departments.forEach(department => {

            const count = employees.filter(employee =>
                employee.departmentId === department.departmentId
            ).length;

            const row = `
                <tr>
                    <td>${department.departmentName}</td>
                    <td>${count}</td>
                </tr>
            `;

            table.innerHTML += row;
        });

    })
    .catch(error => {
        console.error('Error loading department statistics:', error);
    });
}

// SORT EMPLOYEES
function sortEmployees() {

    const sortValue = document.getElementById('sortEmployees').value;

    let sortedEmployees = [...allEmployees];

    if (sortValue === 'nameAsc') {
        sortedEmployees.sort((a, b) =>
            a.employeeName.localeCompare(b.employeeName)
        );
    }
    else if (sortValue === 'nameDesc') {
        sortedEmployees.sort((a, b) =>
            b.employeeName.localeCompare(a.employeeName)
        );
    }
    else if (sortValue === 'salaryAsc') {
        sortedEmployees.sort((a, b) =>
            a.salary - b.salary
        );
    }
    else if (sortValue === 'salaryDesc') {
        sortedEmployees.sort((a, b) =>
            b.salary - a.salary
        );
    }

    displayEmployees(sortedEmployees);
}

// SORTING EVENT
document.getElementById('sortEmployees')
    .addEventListener('change', sortEmployees);

    // CANCEL EDIT
function cancelEdit() {

    // Clear the form
    document.getElementById('employeeForm').reset();

    // Exit edit mode
    editingEmployeeId = null;

    // Restore Add Employee button
    document.getElementById('submitButton').textContent = 'Add Employee';

    // Hide Cancel button
    document.getElementById('cancelEditButton').style.display = 'none';

    // Clear message
    document.getElementById('formMessage').textContent = '';
}