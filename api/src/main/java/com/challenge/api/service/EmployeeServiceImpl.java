package com.challenge.api.service;

import com.challenge.api.model.Employee;
import com.challenge.api.model.EmployeeEntity;
import jakarta.annotation.PostConstruct;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final List<Employee> employees = new ArrayList<>();

    @PostConstruct
    void initMockData() {
        employees.add(EmployeeEntity.builder()
                .uuid(UUID.randomUUID())
                .firstName("Marcus")
                .lastName("Chen")
                .salary(78000)
                .age(29)
                .jobTitle("Software Engineer")
                .email("marcus.chen@company.com")
                .contractHireDate(Instant.parse("2022-03-21T00:00:00Z"))
                .build());

        employees.add(EmployeeEntity.builder()
                .uuid(UUID.randomUUID())
                .firstName("Priya")
                .lastName("Patel")
                .salary(92000)
                .age(34)
                .jobTitle("Senior Developer")
                .email("priya.patel@company.com")
                .contractHireDate(Instant.parse("2020-08-15T00:00:00Z"))
                .build());

        employees.add(EmployeeEntity.builder()
                .uuid(UUID.randomUUID())
                .firstName("Tomás")
                .lastName("Rivera")
                .salary(64000)
                .age(26)
                .jobTitle("Junior Developer")
                .email("tomas.rivera@company.com")
                .contractHireDate(Instant.parse("2023-05-02T00:00:00Z"))
                .build());
    }

    @Override
    public List<Employee> getAllEmployees() {
        return new ArrayList<>(employees);
    }

    @Override
    public Employee getEmployeeByUuid(UUID uuid) {
        return employees.stream()
                .filter(e -> e.getUuid().equals(uuid))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
    }

    @Override
    public Employee createEmployee(
            String firstName, String lastName, Integer salary, Integer age, String jobTitle, String email) {
        EmployeeEntity employee = EmployeeEntity.builder()
                .uuid(UUID.randomUUID())
                .firstName(firstName)
                .lastName(lastName)
                .salary(salary)
                .age(age)
                .jobTitle(jobTitle)
                .email(email)
                .contractHireDate(Instant.now())
                .build();

        employees.add(employee);
        return employee;
    }
}
