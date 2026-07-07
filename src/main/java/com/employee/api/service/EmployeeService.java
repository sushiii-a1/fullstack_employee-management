package com.employee.api.service;

import com.employee.api.dto.EmployeeDTO;
import com.employee.api.model.Employee;
import com.employee.api.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository repository;

    public List<Employee> getAll() {
        return repository.findAll();
    }

    public Employee getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
    }

    public Employee create(EmployeeDTO dto) {
        if (repository.existsByEmail(dto.getEmail()))
            throw new RuntimeException("Email already exists");

        Employee emp = Employee.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .department(dto.getDepartment())
                .role(dto.getRole())
                .salary(dto.getSalary())
                .joinDate(dto.getJoinDate())
                .status(Employee.Status.valueOf(dto.getStatus().replace(" ", "_")))
                .build();

        return repository.save(emp);
    }

    public Employee update(Long id, EmployeeDTO dto) {
        Employee emp = getById(id);

        if (repository.existsByEmailAndIdNot(dto.getEmail(), id))
            throw new RuntimeException("Email already exists");

        emp.setName(dto.getName());
        emp.setEmail(dto.getEmail());
        emp.setDepartment(dto.getDepartment());
        emp.setRole(dto.getRole());
        emp.setSalary(dto.getSalary());
        emp.setJoinDate(dto.getJoinDate());
        emp.setStatus(Employee.Status.valueOf(dto.getStatus().replace(" ", "_")));

        return repository.save(emp);
    }

    public void delete(Long id) {
        if (!repository.existsById(id))
            throw new RuntimeException("Employee not found with id: " + id);
        repository.deleteById(id);
    }
}