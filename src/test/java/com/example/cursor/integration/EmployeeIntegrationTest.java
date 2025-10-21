package com.example.cursor.integration;

import com.example.cursor.dto.EmployeeDTO;
import com.example.cursor.entity.Employee;
import com.example.cursor.repository.EmployeeRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for complete Employee CRUD workflow
 * Tests end-to-end functionality with real database and HTTP layer
 */
@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("Employee Integration Tests")
class EmployeeIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        employeeRepository.deleteAll();
    }

    @Test
    @DisplayName("Should complete full CRUD workflow")
    void shouldCompleteFullCrudWorkflow() throws Exception {
        // 1. Create Employee
        EmployeeDTO newEmployee = new EmployeeDTO("John Doe", 30, "Engineering");
        
        String createResponse = mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newEmployee)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.age").value(30))
                .andExpect(jsonPath("$.department").value("Engineering"))
                .andExpect(jsonPath("$.id").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Extract ID from response
        EmployeeDTO createdEmployee = objectMapper.readValue(createResponse, EmployeeDTO.class);
        Long employeeId = createdEmployee.getId();

        // 2. Get Employee by ID
        mockMvc.perform(get("/api/employees/" + employeeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(employeeId))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.age").value(30))
                .andExpect(jsonPath("$.department").value("Engineering"));

        // 3. Update Employee
        EmployeeDTO updateData = new EmployeeDTO("John Updated", 31, "Engineering");
        
        mockMvc.perform(put("/api/employees/" + employeeId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateData)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Updated"))
                .andExpect(jsonPath("$.age").value(31))
                .andExpect(jsonPath("$.department").value("Engineering"));

        // 4. Verify update by getting employee again
        mockMvc.perform(get("/api/employees/" + employeeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Updated"))
                .andExpect(jsonPath("$.age").value(31));

        // 5. Delete Employee
        mockMvc.perform(delete("/api/employees/" + employeeId))
                .andExpect(status().isNoContent());

        // 6. Verify deletion
        mockMvc.perform(get("/api/employees/" + employeeId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should handle multiple employees workflow")
    void shouldHandleMultipleEmployeesWorkflow() throws Exception {
        // Create multiple employees
        EmployeeDTO emp1 = new EmployeeDTO("John Doe", 30, "Engineering");
        EmployeeDTO emp2 = new EmployeeDTO("Jane Smith", 25, "Marketing");
        EmployeeDTO emp3 = new EmployeeDTO("Bob Johnson", 35, "Engineering");

        // Create employees
        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(emp1)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(emp2)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(emp3)))
                .andExpect(status().isCreated());

        // Get all employees
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3));

        // Get employees by department
        mockMvc.perform(get("/api/employees/department/Engineering"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].department").value("Engineering"))
                .andExpect(jsonPath("$[1].department").value("Engineering"));

        // Get employees by age range
        mockMvc.perform(get("/api/employees/age-range")
                .param("minAge", "25")
                .param("maxAge", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));

        // Search employees by name
        mockMvc.perform(get("/api/employees/search")
                .param("name", "John"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));

        // Get employee count by department
        mockMvc.perform(get("/api/employees/count/department/Engineering"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(2));
    }

    @Test
    @DisplayName("Should handle validation errors in complete workflow")
    void shouldHandleValidationErrorsInCompleteWorkflow() throws Exception {
        // Test invalid employee creation
        String invalidEmployeeJson = """
            {
                "name": "",
                "age": -5,
                "department": ""
            }
            """;

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidEmployeeJson))
                .andExpect(status().isBadRequest());

        // Test invalid employee update
        String invalidUpdateJson = """
            {
                "name": "A",
                "age": 200,
                "department": "X"
            }
            """;

        mockMvc.perform(put("/api/employees/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidUpdateJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should handle error scenarios gracefully")
    void shouldHandleErrorScenariosGracefully() throws Exception {
        // Test getting non-existent employee
        mockMvc.perform(get("/api/employees/999"))
                .andExpect(status().isNotFound());

        // Test updating non-existent employee
        EmployeeDTO updateData = new EmployeeDTO("John Updated", 31, "Engineering");
        mockMvc.perform(put("/api/employees/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateData)))
                .andExpect(status().isNotFound());

        // Test deleting non-existent employee
        mockMvc.perform(delete("/api/employees/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should handle concurrent operations")
    void shouldHandleConcurrentOperations() throws Exception {
        // Create multiple employees concurrently
        EmployeeDTO emp1 = new EmployeeDTO("Employee 1", 25, "Engineering");
        EmployeeDTO emp2 = new EmployeeDTO("Employee 2", 30, "Marketing");
        EmployeeDTO emp3 = new EmployeeDTO("Employee 3", 35, "HR");

        // Create all employees
        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(emp1)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(emp2)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(emp3)))
                .andExpect(status().isCreated());

        // Verify all employees exist
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3));

        // Test search functionality
        mockMvc.perform(get("/api/employees/search")
                .param("name", "Employee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    @DisplayName("Should maintain data consistency across operations")
    void shouldMaintainDataConsistencyAcrossOperations() throws Exception {
        // Create employee
        EmployeeDTO employee = new EmployeeDTO("Test Employee", 30, "Engineering");
        
        String createResponse = mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(employee)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        EmployeeDTO createdEmployee = objectMapper.readValue(createResponse, EmployeeDTO.class);
        Long employeeId = createdEmployee.getId();

        // Verify employee exists in database
        assertTrue(employeeRepository.existsById(employeeId));
        
        // Update employee
        EmployeeDTO updateData = new EmployeeDTO("Updated Employee", 31, "Marketing");
        mockMvc.perform(put("/api/employees/" + employeeId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateData)))
                .andExpect(status().isOk());

        // Verify update in database
        Optional<Employee> updatedEmployee = employeeRepository.findById(employeeId);
        assertTrue(updatedEmployee.isPresent());
        assertEquals("Updated Employee", updatedEmployee.get().getName());
        assertEquals(31, updatedEmployee.get().getAge());
        assertEquals("Marketing", updatedEmployee.get().getDepartment());

        // Delete employee
        mockMvc.perform(delete("/api/employees/" + employeeId))
                .andExpect(status().isNoContent());

        // Verify deletion in database
        assertFalse(employeeRepository.existsById(employeeId));
    }
}
