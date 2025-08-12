package com.symplora.employeeportal.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.symplora.employeeportal.model.Employee;
import com.symplora.employeeportal.model.LeaveRequest;
import com.symplora.employeeportal.model.LeaveStatus;
import com.symplora.employeeportal.repository.EmployeeRepository;
import com.symplora.employeeportal.repository.LeaveRequestRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;

    /**
     * Apply for leave with all edge case validations.
     */
    public LeaveRequest applyLeave(Long employeeId, LocalDate startDate, LocalDate endDate, String reason) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found with id: " + employeeId));

        // 1. Start date after joining date
        if (startDate.isBefore(employee.getJoiningDate())) {
            throw new IllegalArgumentException("Cannot apply for leave before joining date");
        }

        // 2. End date must be after or equal to start date
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date must be on or after start date");
        }

        // 3. Calculate days
        int requestedDays = (int) (endDate.toEpochDay() - startDate.toEpochDay()) + 1;

        // 4. Balance check
        if (requestedDays > employee.getLeaveBalance()) {
            throw new IllegalArgumentException("Requested days exceed available leave balance");
        }

        // 5. Overlap check (pending or approved leaves)
        List<LeaveRequest> overlaps = leaveRequestRepository.findOverlappingLeaves(employeeId, startDate, endDate);
        if (!overlaps.isEmpty()) {
            throw new IllegalArgumentException("Leave dates overlap with existing leave requests");
        }

        // Create and save
        LeaveRequest leaveRequest = LeaveRequest.builder()
                .employee(employee)
                .startDate(startDate)
                .endDate(endDate)
                .days(requestedDays)
                .reason(reason)
                .status(LeaveStatus.PENDING)
                .build();

        return leaveRequestRepository.save(leaveRequest);
    }

    /**
     * Approve a leave request and deduct days from balance.
     */
    public LeaveRequest approveLeave(Long leaveId, Long hrEmployeeId) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new EntityNotFoundException("Leave request not found with id: " + leaveId));

        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalArgumentException("Leave request is not pending");
        }

        // Deduct balance
        Employee employee = leaveRequest.getEmployee();
        if (leaveRequest.getDays() > employee.getLeaveBalance()) {
            throw new IllegalArgumentException("Insufficient balance at time of approval");
        }
        employee.setLeaveBalance(employee.getLeaveBalance() - leaveRequest.getDays());

        // Mark approved
        Employee hr = employeeRepository.findById(hrEmployeeId)
                .orElseThrow(() -> new EntityNotFoundException("HR employee not found with id: " + hrEmployeeId));

        leaveRequest.setStatus(LeaveStatus.APPROVED);
        leaveRequest.setApprovedBy(hr);
        leaveRequest.setApprovedAt(java.time.LocalDateTime.now());

        return leaveRequestRepository.save(leaveRequest);
    }

    /**
     * Reject a leave request.
     */
    public LeaveRequest rejectLeave(Long leaveId, Long hrEmployeeId) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new EntityNotFoundException("Leave request not found with id: " + leaveId));

        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalArgumentException("Leave request is not pending");
        }

        Employee hr = employeeRepository.findById(hrEmployeeId)
                .orElseThrow(() -> new EntityNotFoundException("HR employee not found with id: " + hrEmployeeId));

        leaveRequest.setStatus(LeaveStatus.REJECTED);
        leaveRequest.setApprovedBy(hr);
        leaveRequest.setApprovedAt(java.time.LocalDateTime.now());

        return leaveRequestRepository.save(leaveRequest);
    }

    /**
     * Get all leave requests (HR view).
     */
    @Transactional(readOnly = true)
    public List<LeaveRequest> getAllLeaves() {
        return leaveRequestRepository.findAll();
    }

    /**
     * Get leaves for an employee (Employee view).
     */
    @Transactional(readOnly = true)
    public List<LeaveRequest> getLeavesByEmployee(Long employeeId) {
        return leaveRequestRepository.findByEmployeeId(employeeId);
    }
}
