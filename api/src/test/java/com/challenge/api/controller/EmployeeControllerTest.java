package com.challenge.api.controller;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.challenge.api.model.Employee;
import com.challenge.api.service.EmployeeService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeService employeeService;

    @Test
    void shouldReturnAllEmployees() throws Exception {
        mockMvc.perform(get("/api/v1/employee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))));
    }

    @Test
    void shouldReturnEmployeeByUuid() throws Exception {
        Employee employee = employeeService.getAllEmployees().get(0);

        mockMvc.perform(get("/api/v1/employee/{uuid}", employee.getUuid()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(employee.getUuid().toString()))
                .andExpect(jsonPath("$.firstName").value(employee.getFirstName()));
    }

    @Test
    void shouldReturn404ForUnknownUuid() throws Exception {
        mockMvc.perform(get("/api/v1/employee/{uuid}", UUID.randomUUID())).andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn400ForInvalidUuid() throws Exception {
        mockMvc.perform(get("/api/v1/employee/{uuid}", "not-a-uuid")).andExpect(status().isBadRequest());
    }

    @Test
    void shouldCreateEmployee() throws Exception {
        String json =
                """
                {
                    "firstName": "Test",
                    "lastName": "User",
                    "salary": 70000,
                    "age": 25,
                    "jobTitle": "QA Engineer",
                    "email": "test.user@company.com"
                }
                """;

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.uuid").exists())
                .andExpect(jsonPath("$.firstName").value("Test"))
                .andExpect(jsonPath("$.fullName").value("Test User"));
    }

    @Test
    void shouldRejectEmptyRequestBody() throws Exception {
        String json = """
                {
                    "firstName": ""
                }
                """;

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectNegativeSalary() throws Exception {
        String json =
                """
                {
                    "firstName": "Test",
                    "lastName": "User",
                    "salary": -1,
                    "age": 25,
                    "jobTitle": "QA Engineer",
                    "email": "test@company.com"
                }
                """;

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectInvalidEmail() throws Exception {
        String json =
                """
                {
                    "firstName": "Test",
                    "lastName": "User",
                    "salary": 70000,
                    "age": 25,
                    "jobTitle": "QA Engineer",
                    "email": "not-an-email"
                }
                """;

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}
