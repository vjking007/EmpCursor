package com.example.cursor.util;

import com.example.cursor.dto.EmployeeDTO;
import com.example.cursor.entity.Employee;

import java.util.Arrays;
import java.util.List;

/**
 * Factory class for creating test data
 * Provides reusable test data objects for unit and integration tests
 */
public class TestDataFactory {

    /**
     * Creates a valid Employee entity for testing
     */
    public static Employee createValidEmployee() {
        Employee employee = new Employee("John Doe", 30, "Engineering");
        employee.setId(1L);
        return employee;
    }

    /**
     * Creates a valid EmployeeDTO for testing
     */
    public static EmployeeDTO createValidEmployeeDTO() {
        return new EmployeeDTO(1L, "John Doe", 30, "Engineering");
    }

    /**
     * Creates an EmployeeDTO without ID (for create operations)
     */
    public static EmployeeDTO createEmployeeDTOWithoutId() {
        return new EmployeeDTO("Jane Smith", 25, "Marketing");
    }

    /**
     * Creates a list of valid Employee entities
     */
    public static List<Employee> createValidEmployeeList() {
        Employee emp1 = new Employee("John Doe", 30, "Engineering");
        emp1.setId(1L);
        
        Employee emp2 = new Employee("Jane Smith", 25, "Marketing");
        emp2.setId(2L);
        
        Employee emp3 = new Employee("Bob Johnson", 35, "Engineering");
        emp3.setId(3L);
        
        return Arrays.asList(emp1, emp2, emp3);
    }

    /**
     * Creates a list of valid EmployeeDTOs
     */
    public static List<EmployeeDTO> createValidEmployeeDTOList() {
        return Arrays.asList(
            new EmployeeDTO(1L, "John Doe", 30, "Engineering"),
            new EmployeeDTO(2L, "Jane Smith", 25, "Marketing"),
            new EmployeeDTO(3L, "Bob Johnson", 35, "Engineering")
        );
    }

    /**
     * Creates an invalid EmployeeDTO for validation testing
     */
    public static EmployeeDTO createInvalidEmployeeDTO() {
        return new EmployeeDTO("", -5, ""); // Invalid: empty name, negative age, empty department
    }

    /**
     * Creates an EmployeeDTO with boundary values for validation testing
     */
    public static EmployeeDTO createBoundaryEmployeeDTO() {
        return new EmployeeDTO("A", 18, "X"); // Minimum valid values
    }

    /**
     * Creates an EmployeeDTO with maximum valid values
     */
    public static EmployeeDTO createMaxValidEmployeeDTO() {
        return new EmployeeDTO("A".repeat(100), 100, "A".repeat(50)); // Maximum valid values
    }

    /**
     * Creates an EmployeeDTO that exceeds maximum valid values
     */
    public static EmployeeDTO createExceedingMaxEmployeeDTO() {
        return new EmployeeDTO("A".repeat(101), 101, "A".repeat(51)); // Exceeds maximum values
    }

    /**
     * Creates an EmployeeDTO for update operations
     */
    public static EmployeeDTO createUpdateEmployeeDTO() {
        return new EmployeeDTO("John Updated", 31, "Engineering");
    }

    /**
     * Creates test data for department-based testing
     */
    public static List<Employee> createEmployeesByDepartment() {
        Employee eng1 = new Employee("Engineer 1", 30, "Engineering");
        eng1.setId(1L);
        
        Employee eng2 = new Employee("Engineer 2", 35, "Engineering");
        eng2.setId(2L);
        
        Employee marketing = new Employee("Marketer 1", 25, "Marketing");
        marketing.setId(3L);
        
        return Arrays.asList(eng1, eng2, marketing);
    }

    /**
     * Creates test data for age range testing
     */
    public static List<Employee> createEmployeesByAgeRange() {
        Employee young = new Employee("Young Employee", 22, "Engineering");
        young.setId(1L);
        
        Employee middle = new Employee("Middle Employee", 30, "Marketing");
        middle.setId(2L);
        
        Employee old = new Employee("Old Employee", 45, "HR");
        old.setId(3L);
        
        return Arrays.asList(young, middle, old);
    }

    /**
     * Creates test data for name search testing
     */
    public static List<Employee> createEmployeesForNameSearch() {
        Employee john1 = new Employee("John Doe", 30, "Engineering");
        john1.setId(1L);
        
        Employee john2 = new Employee("John Smith", 25, "Marketing");
        john2.setId(2L);
        
        Employee jane = new Employee("Jane Doe", 28, "HR");
        jane.setId(3L);
        
        return Arrays.asList(john1, john2, jane);
    }
}
