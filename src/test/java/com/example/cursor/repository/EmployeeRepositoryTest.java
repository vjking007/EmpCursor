package com.example.cursor.repository;

import com.example.cursor.entity.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for EmployeeRepository
 * Tests JPA repository methods with actual database operations
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Employee Repository Tests")
class EmployeeRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmployeeRepository employeeRepository;

    private Employee testEmployee1;
    private Employee testEmployee2;
    private Employee testEmployee3;

    @BeforeEach
    void setUp() {
        // Clear the database before each test
        employeeRepository.deleteAll();
        
        // Create test employees
        testEmployee1 = new Employee("John Doe", 30, "Engineering");
        testEmployee2 = new Employee("Jane Smith", 25, "Marketing");
        testEmployee3 = new Employee("Bob Johnson", 35, "Engineering");
        
        // Persist test data
        entityManager.persistAndFlush(testEmployee1);
        entityManager.persistAndFlush(testEmployee2);
        entityManager.persistAndFlush(testEmployee3);
    }

    @Test
    @DisplayName("Should find all employees")
    void shouldFindAllEmployees() {
        // When
        List<Employee> employees = employeeRepository.findAll();

        // Then
        assertEquals(3, employees.size());
        assertTrue(employees.stream().anyMatch(e -> e.getName().equals("John Doe")));
        assertTrue(employees.stream().anyMatch(e -> e.getName().equals("Jane Smith")));
        assertTrue(employees.stream().anyMatch(e -> e.getName().equals("Bob Johnson")));
    }

    @Test
    @DisplayName("Should find employee by ID")
    void shouldFindEmployeeById() {
        // When
        Optional<Employee> employee = employeeRepository.findById(testEmployee1.getId());

        // Then
        assertTrue(employee.isPresent());
        assertEquals("John Doe", employee.get().getName());
        assertEquals(30, employee.get().getAge());
        assertEquals("Engineering", employee.get().getDepartment());
    }

    @Test
    @DisplayName("Should return empty when employee not found by ID")
    void shouldReturnEmptyWhenEmployeeNotFoundById() {
        // When
        Optional<Employee> employee = employeeRepository.findById(999L);

        // Then
        assertFalse(employee.isPresent());
    }

    @Test
    @DisplayName("Should save new employee")
    void shouldSaveNewEmployee() {
        // Given
        Employee newEmployee = new Employee("Alice Brown", 28, "HR");

        // When
        Employee savedEmployee = employeeRepository.save(newEmployee);

        // Then
        assertNotNull(savedEmployee.getId());
        assertEquals("Alice Brown", savedEmployee.getName());
        assertEquals(28, savedEmployee.getAge());
        assertEquals("HR", savedEmployee.getDepartment());
        
        // Verify it's persisted
        Optional<Employee> found = employeeRepository.findById(savedEmployee.getId());
        assertTrue(found.isPresent());
        assertEquals("Alice Brown", found.get().getName());
    }

    @Test
    @DisplayName("Should update existing employee")
    void shouldUpdateExistingEmployee() {
        // Given
        testEmployee1.setName("John Updated");
        testEmployee1.setAge(31);

        // When
        Employee updatedEmployee = employeeRepository.save(testEmployee1);

        // Then
        assertEquals("John Updated", updatedEmployee.getName());
        assertEquals(31, updatedEmployee.getAge());
        assertEquals(testEmployee1.getId(), updatedEmployee.getId());
        
        // Verify the update
        Optional<Employee> found = employeeRepository.findById(testEmployee1.getId());
        assertTrue(found.isPresent());
        assertEquals("John Updated", found.get().getName());
        assertEquals(31, found.get().getAge());
    }

    @Test
    @DisplayName("Should delete employee by ID")
    void shouldDeleteEmployeeById() {
        // Given
        Long employeeId = testEmployee1.getId();

        // When
        employeeRepository.deleteById(employeeId);

        // Then
        Optional<Employee> deleted = employeeRepository.findById(employeeId);
        assertFalse(deleted.isPresent());
        
        // Verify other employees still exist
        List<Employee> remaining = employeeRepository.findAll();
        assertEquals(2, remaining.size());
    }

    @Test
    @DisplayName("Should find employees by department")
    void shouldFindEmployeesByDepartment() {
        // When
        List<Employee> engineeringEmployees = employeeRepository.findByDepartment("Engineering");
        List<Employee> marketingEmployees = employeeRepository.findByDepartment("Marketing");

        // Then
        assertEquals(2, engineeringEmployees.size());
        assertTrue(engineeringEmployees.stream().allMatch(e -> e.getDepartment().equals("Engineering")));
        
        assertEquals(1, marketingEmployees.size());
        assertTrue(marketingEmployees.stream().allMatch(e -> e.getDepartment().equals("Marketing")));
    }

    @Test
    @DisplayName("Should find employees by age range")
    void shouldFindEmployeesByAgeRange() {
        // When
        List<Employee> employees25To30 = employeeRepository.findByAgeBetween(25, 30);
        List<Employee> employees30To40 = employeeRepository.findByAgeBetween(30, 40);

        // Then
        assertEquals(2, employees25To30.size());
        assertTrue(employees25To30.stream().allMatch(e -> e.getAge() >= 25 && e.getAge() <= 30));
        
        assertEquals(2, employees30To40.size());
        assertTrue(employees30To40.stream().allMatch(e -> e.getAge() >= 30 && e.getAge() <= 40));
    }

    @Test
    @DisplayName("Should find employees by name containing (case insensitive)")
    void shouldFindEmployeesByNameContainingIgnoreCase() {
        // When
        List<Employee> johnEmployees = employeeRepository.findByNameContainingIgnoreCase("john");
        List<Employee> smithEmployees = employeeRepository.findByNameContainingIgnoreCase("smith");

        // Then
        assertEquals(1, johnEmployees.size());
        assertTrue(johnEmployees.stream().anyMatch(e -> e.getName().toLowerCase().contains("john")));
        
        assertEquals(1, smithEmployees.size());
        assertTrue(smithEmployees.stream().anyMatch(e -> e.getName().toLowerCase().contains("smith")));
    }

    @Test
    @DisplayName("Should find employee by name and department")
    void shouldFindEmployeeByNameAndDepartment() {
        // When
        Optional<Employee> found = employeeRepository.findByNameAndDepartment("John Doe", "Engineering");
        Optional<Employee> notFound = employeeRepository.findByNameAndDepartment("John Doe", "Marketing");

        // Then
        assertTrue(found.isPresent());
        assertEquals("John Doe", found.get().getName());
        assertEquals("Engineering", found.get().getDepartment());
        
        assertFalse(notFound.isPresent());
    }

    @Test
    @DisplayName("Should count employees by department")
    void shouldCountEmployeesByDepartment() {
        // When
        long engineeringCount = employeeRepository.countByDepartment("Engineering");
        long marketingCount = employeeRepository.countByDepartment("Marketing");
        long hrCount = employeeRepository.countByDepartment("HR");

        // Then
        assertEquals(2, engineeringCount);
        assertEquals(1, marketingCount);
        assertEquals(0, hrCount);
    }

    @Test
    @DisplayName("Should find employees older than specified age")
    void shouldFindEmployeesOlderThan() {
        // When
        List<Employee> olderThan30 = employeeRepository.findEmployeesOlderThan(30);

        // Then
        assertEquals(1, olderThan30.size());
        assertTrue(olderThan30.stream().allMatch(e -> e.getAge() > 30));
        assertEquals("Bob Johnson", olderThan30.get(0).getName());
    }

    @Test
    @DisplayName("Should find employees by department and age range")
    void shouldFindEmployeesByDepartmentAndAgeRange() {
        // When
        List<Employee> engineering25To35 = employeeRepository.findByDepartmentAndAgeRange("Engineering", 25, 35);

        // Then
        assertEquals(2, engineering25To35.size());
        assertTrue(engineering25To35.stream().allMatch(e -> 
            e.getDepartment().equals("Engineering") && 
            e.getAge() >= 25 && 
            e.getAge() <= 35));
    }

    @Test
    @DisplayName("Should handle empty results gracefully")
    void shouldHandleEmptyResultsGracefully() {
        // When
        List<Employee> nonExistentDept = employeeRepository.findByDepartment("NonExistent");
        List<Employee> nonExistentAge = employeeRepository.findByAgeBetween(100, 200);

        // Then
        assertTrue(nonExistentDept.isEmpty());
        assertTrue(nonExistentAge.isEmpty());
    }

    @Test
    @DisplayName("Should verify employee exists by ID")
    void shouldVerifyEmployeeExistsById() {
        // When
        boolean exists = employeeRepository.existsById(testEmployee1.getId());
        boolean notExists = employeeRepository.existsById(999L);

        // Then
        assertTrue(exists);
        assertFalse(notExists);
    }

    @Test
    @DisplayName("Should handle case insensitive search correctly")
    void shouldHandleCaseInsensitiveSearchCorrectly() {
        // When
        List<Employee> upperCase = employeeRepository.findByNameContainingIgnoreCase("JOHN");
        List<Employee> lowerCase = employeeRepository.findByNameContainingIgnoreCase("john");
        List<Employee> mixedCase = employeeRepository.findByNameContainingIgnoreCase("JoHn");

        // Then
        assertEquals(1, upperCase.size());
        assertEquals(1, lowerCase.size());
        assertEquals(1, mixedCase.size());
        assertEquals(upperCase.get(0).getId(), lowerCase.get(0).getId());
        assertEquals(lowerCase.get(0).getId(), mixedCase.get(0).getId());
    }
}
