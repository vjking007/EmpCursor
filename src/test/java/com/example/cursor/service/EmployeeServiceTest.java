package com.example.cursor.service;

import com.example.cursor.dto.EmployeeDTO;
import com.example.cursor.entity.Employee;
import com.example.cursor.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Unit tests for EmployeeService
 * Tests business logic and service layer functionality
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Employee Service Tests")
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee testEmployee;
    private EmployeeDTO testEmployeeDTO;

    @BeforeEach
    void setUp() {
        testEmployee = new Employee("John Doe", 30, "Engineering");
        testEmployee.setId(1L);
        
        testEmployeeDTO = new EmployeeDTO(1L, "John Doe", 30, "Engineering");
    }

    @Test
    @DisplayName("Should create employee successfully")
    void shouldCreateEmployeeSuccessfully() {
        // Given
        EmployeeDTO inputDTO = new EmployeeDTO("Jane Smith", 25, "Marketing");
        Employee savedEmployee = new Employee("Jane Smith", 25, "Marketing");
        savedEmployee.setId(2L);
        
        when(employeeRepository.save(any(Employee.class))).thenReturn(savedEmployee);

        // When
        EmployeeDTO result = employeeService.createEmployee(inputDTO);

        // Then
        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("Jane Smith", result.getName());
        assertEquals(25, result.getAge());
        assertEquals("Marketing", result.getDepartment());
        
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    @DisplayName("Should get all employees successfully")
    void shouldGetAllEmployeesSuccessfully() {
        // Given
        List<Employee> employees = Arrays.asList(
            new Employee("John Doe", 30, "Engineering"),
            new Employee("Jane Smith", 25, "Marketing")
        );
        employees.get(0).setId(1L);
        employees.get(1).setId(2L);
        
        when(employeeRepository.findAll()).thenReturn(employees);

        // When
        List<EmployeeDTO> result = employeeService.getAllEmployees();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("John Doe", result.get(0).getName());
        assertEquals("Jane Smith", result.get(1).getName());
        
        verify(employeeRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should get employee by ID when employee exists")
    void shouldGetEmployeeByIdWhenEmployeeExists() {
        // Given
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));

        // When
        Optional<EmployeeDTO> result = employeeService.getEmployeeById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals("John Doe", result.get().getName());
        assertEquals(30, result.get().getAge());
        assertEquals("Engineering", result.get().getDepartment());
        
        verify(employeeRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should return empty when employee not found by ID")
    void shouldReturnEmptyWhenEmployeeNotFoundById() {
        // Given
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<EmployeeDTO> result = employeeService.getEmployeeById(999L);

        // Then
        assertFalse(result.isPresent());
        verify(employeeRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should update employee successfully when employee exists")
    void shouldUpdateEmployeeSuccessfullyWhenEmployeeExists() {
        // Given
        EmployeeDTO updateDTO = new EmployeeDTO("John Updated", 31, "Engineering");
        Employee updatedEmployee = new Employee("John Updated", 31, "Engineering");
        updatedEmployee.setId(1L);
        
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));
        when(employeeRepository.save(any(Employee.class))).thenReturn(updatedEmployee);

        // When
        Optional<EmployeeDTO> result = employeeService.updateEmployee(1L, updateDTO);

        // Then
        assertTrue(result.isPresent());
        assertEquals("John Updated", result.get().getName());
        assertEquals(31, result.get().getAge());
        
        verify(employeeRepository, times(1)).findById(1L);
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    @DisplayName("Should return empty when updating non-existent employee")
    void shouldReturnEmptyWhenUpdatingNonExistentEmployee() {
        // Given
        EmployeeDTO updateDTO = new EmployeeDTO("John Updated", 31, "Engineering");
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<EmployeeDTO> result = employeeService.updateEmployee(999L, updateDTO);

        // Then
        assertFalse(result.isPresent());
        verify(employeeRepository, times(1)).findById(999L);
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    @DisplayName("Should delete employee successfully when employee exists")
    void shouldDeleteEmployeeSuccessfullyWhenEmployeeExists() {
        // Given
        when(employeeRepository.existsById(1L)).thenReturn(true);

        // When
        boolean result = employeeService.deleteEmployee(1L);

        // Then
        assertTrue(result);
        verify(employeeRepository, times(1)).existsById(1L);
        verify(employeeRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should return false when deleting non-existent employee")
    void shouldReturnFalseWhenDeletingNonExistentEmployee() {
        // Given
        when(employeeRepository.existsById(999L)).thenReturn(false);

        // When
        boolean result = employeeService.deleteEmployee(999L);

        // Then
        assertFalse(result);
        verify(employeeRepository, times(1)).existsById(999L);
        verify(employeeRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Should get employees by department successfully")
    void shouldGetEmployeesByDepartmentSuccessfully() {
        // Given
        List<Employee> employees = Arrays.asList(
            new Employee("John Doe", 30, "Engineering"),
            new Employee("Bob Smith", 35, "Engineering")
        );
        employees.get(0).setId(1L);
        employees.get(1).setId(2L);
        
        when(employeeRepository.findByDepartment("Engineering")).thenReturn(employees);

        // When
        List<EmployeeDTO> result = employeeService.getEmployeesByDepartment("Engineering");

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Engineering", result.get(0).getDepartment());
        assertEquals("Engineering", result.get(1).getDepartment());
        
        verify(employeeRepository, times(1)).findByDepartment("Engineering");
    }

    @Test
    @DisplayName("Should get employees by age range successfully")
    void shouldGetEmployeesByAgeRangeSuccessfully() {
        // Given
        List<Employee> employees = Arrays.asList(
            new Employee("John Doe", 30, "Engineering"),
            new Employee("Jane Smith", 25, "Marketing")
        );
        employees.get(0).setId(1L);
        employees.get(1).setId(2L);
        
        when(employeeRepository.findByAgeBetween(25, 35)).thenReturn(employees);

        // When
        List<EmployeeDTO> result = employeeService.getEmployeesByAgeRange(25, 35);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.get(0).getAge() >= 25 && result.get(0).getAge() <= 35);
        assertTrue(result.get(1).getAge() >= 25 && result.get(1).getAge() <= 35);
        
        verify(employeeRepository, times(1)).findByAgeBetween(25, 35);
    }

    @Test
    @DisplayName("Should search employees by name successfully")
    void shouldSearchEmployeesByNameSuccessfully() {
        // Given
        List<Employee> employees = Arrays.asList(
            new Employee("John Doe", 30, "Engineering"),
            new Employee("John Smith", 25, "Marketing")
        );
        employees.get(0).setId(1L);
        employees.get(1).setId(2L);
        
        when(employeeRepository.findByNameContainingIgnoreCase("John")).thenReturn(employees);

        // When
        List<EmployeeDTO> result = employeeService.searchEmployeesByName("John");

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.get(0).getName().contains("John"));
        assertTrue(result.get(1).getName().contains("John"));
        
        verify(employeeRepository, times(1)).findByNameContainingIgnoreCase("John");
    }

    @Test
    @DisplayName("Should get employee count by department successfully")
    void shouldGetEmployeeCountByDepartmentSuccessfully() {
        // Given
        when(employeeRepository.countByDepartment("Engineering")).thenReturn(3L);

        // When
        long result = employeeService.getEmployeeCountByDepartment("Engineering");

        // Then
        assertEquals(3L, result);
        verify(employeeRepository, times(1)).countByDepartment("Engineering");
    }

    @Test
    @DisplayName("Should handle empty results gracefully")
    void shouldHandleEmptyResultsGracefully() {
        // Given
        when(employeeRepository.findByDepartment("NonExistent")).thenReturn(Arrays.asList());

        // When
        List<EmployeeDTO> result = employeeService.getEmployeesByDepartment("NonExistent");

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(employeeRepository, times(1)).findByDepartment("NonExistent");
    }
}
