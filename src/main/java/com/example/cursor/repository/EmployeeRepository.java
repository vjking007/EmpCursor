package com.example.cursor.repository;

import com.example.cursor.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Employee entity
 * Provides CRUD operations and custom queries
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    // Repository interface for Employee CRUD operations
    
    /**
     * Find employees by department
     * @param department the department name
     * @return list of employees in the specified department
     */
    List<Employee> findByDepartment(String department);
    
    /**
     * Find employees by age range
     * @param minAge minimum age
     * @param maxAge maximum age
     * @return list of employees within the age range
     */
    List<Employee> findByAgeBetween(Integer minAge, Integer maxAge);
    
    /**
     * Find employees by name containing (case insensitive)
     * @param name the name to search for
     * @return list of employees with names containing the search term
     */
    List<Employee> findByNameContainingIgnoreCase(String name);
    
    /**
     * Find employee by name and department
     * @param name the employee name
     * @param department the department
     * @return optional employee
     */
    Optional<Employee> findByNameAndDepartment(String name, String department);
    
    /**
     * Count employees by department
     * @param department the department name
     * @return count of employees in the department
     */
    long countByDepartment(String department);
    
    /**
     * Custom query to find employees by age greater than specified value
     * @param age the minimum age
     * @return list of employees older than the specified age
     */
    @Query("SELECT e FROM Employee e WHERE e.age > :age ORDER BY e.age DESC")
    List<Employee> findEmployeesOlderThan(@Param("age") Integer age);
    
    /**
     * Custom query to find employees by department and age range
     * @param department the department name
     * @param minAge minimum age
     * @param maxAge maximum age
     * @return list of employees matching the criteria
     */
    @Query("SELECT e FROM Employee e WHERE e.department = :department AND e.age BETWEEN :minAge AND :maxAge")
    List<Employee> findByDepartmentAndAgeRange(@Param("department") String department, 
                                             @Param("minAge") Integer minAge, 
                                             @Param("maxAge") Integer maxAge);
}
