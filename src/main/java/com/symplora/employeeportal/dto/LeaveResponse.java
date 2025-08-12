package com.symplora.employeeportal.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.symplora.employeeportal.model.LeaveStatus;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LeaveResponse {
    private Long id;
    private Long employeeId;
    private String employeeName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer days;
    private String reason;
    private LeaveStatus status;
    private LocalDateTime appliedAt;
    private String approvedByName;
    private LocalDateTime approvedAt;
}
