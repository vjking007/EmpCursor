package com.example.cursor.controller;

import com.example.cursor.dto.EmployeeDTO;
import com.example.cursor.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for EmployeeController
 * Tests REST endpoints and HTTP responses
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Employee Controller Tests")
class EmployeeControllerTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private EmployeeController employeeController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private EmployeeDTO testEmployeeDTO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(employeeController).build();
        objectMapper = new ObjectMapper();
        
        testEmployeeDTO = new EmployeeDTO(1L, "John Doe", 30, "Engineering");
    }

    @Test
    @DisplayName("Should create employee successfully")
    void shouldCreateEmployeeSuccessfully() throws Exception {
        // Given
        EmployeeDTO inputDTO = new EmployeeDTO("Jane Smith", 25, "Marketing");
        EmployeeDTO createdDTO = new EmployeeDTO(2L, "Jane Smith", 25, "Marketing");
        
        when(employeeService.createEmployee(any(EmployeeDTO.class))).thenReturn(createdDTO);

        // When & Then
        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(2L))
                .andExpect(jsonPath("$.name").value("Jane Smith"))
                .andExpect(jsonPath("$.age").value(25))
                .andExpect(jsonPath("$.department").value("Marketing"));
    }

    @Test
    @DisplayName("Should return bad request for invalid employee data")
    void shouldReturnBadRequestForInvalidEmployeeData() throws Exception {
        // Given
        EmployeeDTO invalidDTO = new EmployeeDTO("", -5, ""); // Invalid data
        
        when(employeeService.createEmployee(any(EmployeeDTO.class)))
                .thenThrow(new RuntimeException("Validation failed"));

        // When & Then
        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should get all employees successfully")
    void shouldGetAllEmployeesSuccessfully() throws Exception {
        // Given
        List<EmployeeDTO> employees = Arrays.asList(
            new EmployeeDTO(1L, "John Doe", 30, "Engineering"),
            new EmployeeDTO(2L, "Jane Smith", 25, "Marketing")
        );
        
        when(employeeService.getAllEmployees()).thenReturn(employees);

        // When & Then
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("John Doe"))
                .andExpect(jsonPath("$[1].name").value("Jane Smith"));
    }

    @Test
    @DisplayName("Should get employee by ID successfully")
    void shouldGetEmployeeByIdSuccessfully() throws Exception {
        // Given
        when(employeeService.getEmployeeById(1L)).thenReturn(Optional.of(testEmployeeDTO));

        // When & Then
        mockMvc.perform(get("/api/employees/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.age").value(30))
                .andExpect(jsonPath("$.department").value("Engineering"));
    }

    @Test
    @DisplayName("Should return not found when employee doesn't exist")
    void shouldReturnNotFoundWhenEmployeeDoesNotExist() throws Exception {
        // Given
        when(employeeService.getEmployeeById(999L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/employees/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should update employee successfully")
    void shouldUpdateEmployeeSuccessfully() throws Exception {
        // Given
        EmployeeDTO updateDTO = new EmployeeDTO("John Updated", 31, "Engineering");
        EmployeeDTO updatedDTO = new EmployeeDTO(1L, "John Updated", 31, "Engineering");
        
        when(employeeService.updateEmployee(1L, updateDTO)).thenReturn(Optional.of(updatedDTO));

        // When & Then
        mockMvc.perform(put("/api/employees/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("John Updated"))
                .andExpect(jsonPath("$.age").value(31));
    }

    @Test
    @DisplayName("Should return not found when updating non-existent employee")
    void shouldReturnNotFoundWhenUpdatingNonExistentEmployee() throws Exception {
        // Given
        EmployeeDTO updateDTO = new EmployeeDTO("John Updated", 31, "Engineering");
        
        when(employeeService.updateEmployee(999L, updateDTO)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(put("/api/employees/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should delete employee successfully")
    void shouldDeleteEmployeeSuccessfully() throws Exception {
        // Given
        when(employeeService.deleteEmployee(1L)).thenReturn(true);

        // When & Then
        mockMvc.perform(delete("/api/employees/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Should return not found when deleting non-existent employee")
    void shouldReturnNotFoundWhenDeletingNonExistentEmployee() throws Exception {
        // Given
        when(employeeService.deleteEmployee(999L)).thenReturn(false);

        // When & Then
        mockMvc.perform(delete("/api/employees/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should get employees by department successfully")
    void shouldGetEmployeesByDepartmentSuccessfully() throws Exception {
        // Given
        List<EmployeeDTO> employees = Arrays.asList(
            new EmployeeDTO(1L, "John Doe", 30, "Engineering"),
            new EmployeeDTO(2L, "Bob Smith", 35, "Engineering")
        );
        
        when(employeeService.getEmployeesByDepartment("Engineering")).thenReturn(employees);

        // When & Then
        mockMvc.perform(get("/api/employees/department/Engineering"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].department").value("Engineering"))
                .andExpect(jsonPath("$[1].department").value("Engineering"));
    }

    @Test
    @DisplayName("Should get employees by age range successfully")
    void shouldGetEmployeesByAgeRangeSuccessfully() throws Exception {
        // Given
        List<EmployeeDTO> employees = Arrays.asList(
            new EmployeeDTO(1L, "John Doe", 30, "Engineering"),
            new EmployeeDTO(2L, "Jane Smith", 25, "Marketing")
        );
        
        when(employeeService.getEmployeesByAgeRange(25, 35)).thenReturn(employees);

        // When & Then
        mockMvc.perform(get("/api/employees/age-range")
                .param("minAge", "25")
                .param("maxAge", "35"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("Should search employees by name successfully")
    void shouldSearchEmployeesByNameSuccessfully() throws Exception {
        // Given
        List<EmployeeDTO> employees = Arrays.asList(
            new EmployeeDTO(1L, "John Doe", 30, "Engineering"),
            new EmployeeDTO(2L, "John Smith", 25, "Marketing")
        );
        
        when(employeeService.searchEmployeesByName("John")).thenReturn(employees);

        // When & Then
        mockMvc.perform(get("/api/employees/search")
                .param("name", "John"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("John Doe"))
                .andExpect(jsonPath("$[1].name").value("John Smith"));
    }

    @Test
    @DisplayName("Should get employee count by department successfully")
    void shouldGetEmployeeCountByDepartmentSuccessfully() throws Exception {
        // Given
        when(employeeService.getEmployeeCountByDepartment("Engineering")).thenReturn(3L);

        // When & Then
        mockMvc.perform(get("/api/employees/count/department/Engineering"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").value(3));
    }

    @Test
    @DisplayName("Should handle validation errors for create employee")
    void shouldHandleValidationErrorsForCreateEmployee() throws Exception {
        // Given - Invalid employee data (empty name, invalid age)
        String invalidJson = """
            {
                "name": "",
                "age": -5,
                "department": ""
            }
            """;

        // When & Then
        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should handle validation errors for update employee")
    void shouldHandleValidationErrorsForUpdateEmployee() throws Exception {
        // Given - Invalid employee data
        String invalidJson = """
            {
                "name": "A",
                "age": 200,
                "department": "X"
            }
            """;

        // When & Then
        mockMvc.perform(put("/api/employees/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should handle empty search results gracefully")
    void shouldHandleEmptySearchResultsGracefully() throws Exception {
        // Given
        when(employeeService.searchEmployeesByName("NonExistent")).thenReturn(Arrays.asList());

        // When & Then
        mockMvc.perform(get("/api/employees/search")
                .param("name", "NonExistent"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
