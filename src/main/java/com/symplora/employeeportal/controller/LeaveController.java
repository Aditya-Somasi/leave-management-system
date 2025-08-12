package com.symplora.employeeportal.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.symplora.employeeportal.dto.ApplyLeaveRequest;
import com.symplora.employeeportal.dto.LeaveResponse;
import com.symplora.employeeportal.model.LeaveRequest;
import com.symplora.employeeportal.service.LeaveService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;

    /**
     * Apply for leave (DTO version)
     */
    @PostMapping
    public ResponseEntity<LeaveResponse> applyLeave(@Valid @RequestBody ApplyLeaveRequest request) {
        LeaveRequest leaveRequest = leaveService.applyLeave(
                request.getEmployeeId(),
                request.getStartDate(),
                request.getEndDate(),
                request.getReason()
        );

        return ResponseEntity.ok(toLeaveResponse(leaveRequest));
    }

    /**
     * Approve leave
     */
    @PutMapping("/{leaveId}/approve")
    public ResponseEntity<LeaveResponse> approveLeave(@PathVariable Long leaveId, @RequestParam Long hrId) {
        LeaveRequest updated = leaveService.approveLeave(leaveId, hrId);
        return ResponseEntity.ok(toLeaveResponse(updated));
    }

    /**
     * Reject leave
     */
    @PutMapping("/{leaveId}/reject")
    public ResponseEntity<LeaveResponse> rejectLeave(@PathVariable Long leaveId, @RequestParam Long hrId) {
        LeaveRequest updated = leaveService.rejectLeave(leaveId, hrId);
        return ResponseEntity.ok(toLeaveResponse(updated));
    }

    /**
     * Get all leave requests (HR view)
     */
    @GetMapping
    public ResponseEntity<List<LeaveResponse>> getAllLeaves() {
        return ResponseEntity.ok(
                leaveService.getAllLeaves().stream()
                        .map(this::toLeaveResponse)
                        .collect(Collectors.toList())
        );
    }

    /**
     * Get leaves for a specific employee
     */
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<LeaveResponse>> getLeavesByEmployee(@PathVariable Long employeeId) {
        return ResponseEntity.ok(
                leaveService.getLeavesByEmployee(employeeId).stream()
                        .map(this::toLeaveResponse)
                        .collect(Collectors.toList())
        );
    }

    // Utility to convert entity → DTO
    private LeaveResponse toLeaveResponse(LeaveRequest leaveRequest) {
        return new LeaveResponse(
                leaveRequest.getId(),
                leaveRequest.getEmployee().getId(),
                leaveRequest.getEmployee().getName(),
                leaveRequest.getStartDate(),
                leaveRequest.getEndDate(),
                leaveRequest.getDays(),
                leaveRequest.getReason(),
                leaveRequest.getStatus(),
                leaveRequest.getAppliedAt(),
                leaveRequest.getApprovedBy() != null ? leaveRequest.getApprovedBy().getName() : null,
                leaveRequest.getApprovedAt()
        );
    }
}
