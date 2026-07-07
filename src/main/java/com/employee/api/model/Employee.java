 package com.employee.api.model;

import jakarta.persistence.*;
        import lombok.*;
        import java.time.LocalDate;

@Entity
@Table(name = "employees")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    private String department;
    private String role;
    private Double salary;
    private LocalDate joinDate;

    @Enumerated(EnumType.STRING)
    private Status status;

    public enum Status {
        Active, On_leave, Inactive
    }
}
