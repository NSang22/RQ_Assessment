package com.challenge.api.service;

import static org.junit.jupiter.api.Assertions.*;

import com.challenge.api.model.Employee;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class EmployeeServiceImplTest {

    private EmployeeServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new EmployeeServiceImpl();
        service.initMockData();
    }

    @Test
    void shouldReturnAllEmployees() {
        List<Employee> employees = service.getAllEmployees();
        assertEquals(3, employees.size());
    }

    @Test
    void shouldFindEmployeeByUuid() {
        Employee expected = service.getAllEmployees().get(0);

        Employee result = service.getEmployeeByUuid(expected.getUuid());

        assertEquals(expected.getUuid(), result.getUuid());
        assertEquals(expected.getFirstName(), result.getFirstName());
    }

    @Test
    void shouldThrow404ForUnknownUuid() {
        UUID randomUuid = UUID.randomUUID();

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class, () -> service.getEmployeeByUuid(randomUuid));

        assertEquals(404, exception.getStatusCode().value());
    }

    @Test
    void shouldCreateAndReturnNewEmployee() {
        Employee created = service.createEmployee("Alice", "Williams", 90000, 32, "Tech Lead", "alice@company.com");

        assertNotNull(created.getUuid());
        assertEquals("Alice", created.getFirstName());
        assertEquals("Williams", created.getLastName());
        assertEquals("Alice Williams", created.getFullName());
        assertEquals(90000, created.getSalary());
        assertNotNull(created.getContractHireDate());
    }

    @Test
    void creatingEmployeeShouldIncreaseListSize() {
        int sizeBefore = service.getAllEmployees().size();

        service.createEmployee("Alice", "Williams", 90000, 32, "Tech Lead", "alice@company.com");

        assertEquals(sizeBefore + 1, service.getAllEmployees().size());
    }
}
