package com.symplora.employeeportal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.symplora.employeeportal.dto.AddEmployeeRequest;
import com.symplora.employeeportal.dto.EmployeeResponse;
import com.symplora.employeeportal.model.Employee;
import com.symplora.employeeportal.service.EmployeeService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    /**
     * Add a new employee (DTO version)
     */
    @PostMapping
    public ResponseEntity<EmployeeResponse> addEmployee(@Valid @RequestBody AddEmployeeRequest request) {
        Employee employee = new Employee();
        employee.setName(request.getName());
        employee.setEmail(request.getEmail());
        employee.setDepartment(request.getDepartment());
        employee.setJoiningDate(request.getJoiningDate());

        Employee saved = employeeService.addEmployee(employee);

        return ResponseEntity.ok(
                new EmployeeResponse(
                        saved.getId(),
                        saved.getName(),
                        saved.getEmail(),
                        saved.getDepartment(),
                        saved.getJoiningDate(),
                        saved.getLeaveBalance()
                )
        );
    }

    /**
     * Get leave balance for an employee
     */
    @GetMapping("/{id}/balance")
    public ResponseEntity<Integer> getLeaveBalance(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getLeaveBalance(id));
    }

    /**
     * Get employee details
     */
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> getEmployeeById(@PathVariable Long id) {
        Employee employee = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(
                new EmployeeResponse(
                        employee.getId(),
                        employee.getName(),
                        employee.getEmail(),
                        employee.getDepartment(),
                        employee.getJoiningDate(),
                        employee.getLeaveBalance()
                )
        );
    }
}
