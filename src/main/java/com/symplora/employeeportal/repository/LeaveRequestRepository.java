package com.symplora.employeeportal.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.symplora.employeeportal.model.LeaveRequest;
import com.symplora.employeeportal.model.LeaveStatus;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    // Fetch all leave requests for a specific employee
    List<LeaveRequest> findByEmployeeId(Long employeeId);

    // Fetch leave requests by status
    List<LeaveRequest> findByStatus(LeaveStatus status);

    // Check for overlapping leave requests (pending or approved)
    @Query("""
           SELECT lr FROM LeaveRequest lr
           WHERE lr.employee.id = :employeeId
             AND lr.status IN ('PENDING', 'APPROVED')
             AND (
                 (lr.startDate <= :endDate AND lr.endDate >= :startDate)
             )
           """)
    List<LeaveRequest> findOverlappingLeaves(Long employeeId, LocalDate startDate, LocalDate endDate);

    // Fetch all pending leave requests for HR review
    List<LeaveRequest> findByStatusOrderByAppliedAtAsc(LeaveStatus status);
}
