package com.symplora.employeeportal.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.symplora.employeeportal.model.Employee;
import com.symplora.employeeportal.repository.EmployeeRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    /**
     * Add a new employee after checking if email is unique.
     */
    public Employee addEmployee(Employee employee) {
        if (employeeRepository.existsByEmail(employee.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + employee.getEmail());
        }
        // Ensure leave balance is set (default 20 if null)
        if (employee.getLeaveBalance() == null) {
            employee.setLeaveBalance(20);
        }
        return employeeRepository.save(employee);
    }

    /**
     * Get leave balance for an employee by ID.
     */
    @Transactional(readOnly = true)
    public Integer getLeaveBalance(Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found with id: " + employeeId));
        return employee.getLeaveBalance();
    }

    /**
     * Find employee by ID or throw exception.
     */
    @Transactional(readOnly = true)
    public Employee getEmployeeById(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found with id: " + employeeId));
    }
}
