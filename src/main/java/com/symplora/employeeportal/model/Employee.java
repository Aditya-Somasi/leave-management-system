package com.symplora.employeeportal.model;

import lombok.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "employees", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String name;

    @Email
    @NotBlank
    @Column(nullable = false, length = 150, unique = true)
    private String email;

    @NotBlank
    @Column(nullable = false, length = 50)
    private String department;

    @NotNull
    @Column(name = "joining_date", nullable = false)
    private LocalDate joiningDate;

    @NotNull
    @Column(name = "leave_balance", nullable = false)
    private Integer leaveBalance = 20; // Default for new employees

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<LeaveRequest> leaveRequests = new ArrayList<>();

    // Convenience methods for bidirectional relationship
    public void addLeaveRequest(LeaveRequest leaveRequest) {
        leaveRequests.add(leaveRequest);
        leaveRequest.setEmployee(this);
    }

    public void removeLeaveRequest(LeaveRequest leaveRequest) {
        leaveRequests.remove(leaveRequest);
        leaveRequest.setEmployee(null);
    }
}
