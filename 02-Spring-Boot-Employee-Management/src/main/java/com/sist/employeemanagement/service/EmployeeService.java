package com.sist.employeemanagement.service;

import com.sist.employeemanagement.dto.EmployeeRequestDto;
import com.sist.employeemanagement.dto.EmployeeResponseDto;
import com.sist.employeemanagement.exception.ResourceNotFoundException;
import com.sist.employeemanagement.model.Employee;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class EmployeeService {
    private final Map<Long, Employee> store = new LinkedHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public EmployeeService() {
        EmployeeRequestDto emp = new EmployeeRequestDto();
        emp.setName("Divya Menon");
        emp.setEmail("divya@example.com");
        emp.setDepartment("Engineering");
        emp.setSalary(65000.0);
        createEmployee(emp);
    }

    public List<EmployeeResponseDto> getAllEmployees() {
        return store.values().stream().map(this::toDto).toList();
    }

    public EmployeeResponseDto getEmployeeById(Long id) {
        return toDto(findOrThrow(id));
    }

    public EmployeeResponseDto createEmployee(EmployeeRequestDto dto) {
        Long id = idGenerator.getAndIncrement();
        Employee employee = new Employee(id, dto.getName(), dto.getEmail(), dto.getDepartment(), dto.getSalary());
        store.put(id, employee);
        return toDto(employee);
    }

    public EmployeeResponseDto updateEmployee(Long id, EmployeeRequestDto dto) {
        Employee existing = findOrThrow(id);
        existing.setName(dto.getName());
        existing.setEmail(dto.getEmail());
        existing.setDepartment(dto.getDepartment());
        existing.setSalary(dto.getSalary());
        return toDto(existing);
    }

    public void deleteEmployee(Long id) {
        findOrThrow(id);
        store.remove(id);
    }

    private Employee findOrThrow(Long id) {
        Employee employee = store.get(id);
        if (employee == null) {
            throw new ResourceNotFoundException("Employee not found with id: " + id);
        }
        return employee;
    }

    private EmployeeResponseDto toDto(Employee e) {
        return new EmployeeResponseDto(e.getId(), e.getName(), e.getEmail(), e.getDepartment(), e.getSalary());
    }
}
