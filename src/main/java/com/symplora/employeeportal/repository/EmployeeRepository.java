package com.symplora.employeeportal.repository;

import com.symplora.employeeportal.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // Find by email (used for checking duplicates or login)
    Optional<Employee> findByEmail(String email);

    // Check if email already exists (quick validation)
    boolean existsByEmail(String email);
}
