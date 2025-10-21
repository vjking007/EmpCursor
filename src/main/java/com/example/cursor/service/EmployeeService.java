package com.example.cursor.service;

import com.example.cursor.dto.EmployeeDTO;
import com.example.cursor.entity.Employee;
import com.example.cursor.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for Employee business logic
 * Handles CRUD operations and business rules
 */
@Service
@Transactional
public class EmployeeService {
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    /**
     * Create a new employee
     * @param employeeDTO the employee data
     * @return the created employee DTO
     */
    public EmployeeDTO createEmployee(EmployeeDTO employeeDTO) {
        Employee employee = convertToEntity(employeeDTO);
        Employee savedEmployee = employeeRepository.save(employee);
        return convertToDTO(savedEmployee);
    }
    
    /**
     * Get all employees
     * @return list of all employee DTOs
     */
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getAllEmployees() {
        List<Employee> employees = employeeRepository.findAll();
        return employees.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get employee by ID
     * @param id the employee ID
     * @return optional employee DTO
     */
    @Transactional(readOnly = true)
    public Optional<EmployeeDTO> getEmployeeById(Long id) {
        Optional<Employee> employee = employeeRepository.findById(id);
        return employee.map(this::convertToDTO);
    }
    
    /**
     * Update an existing employee
     * @param id the employee ID
     * @param employeeDTO the updated employee data
     * @return optional updated employee DTO
     */
    public Optional<EmployeeDTO> updateEmployee(Long id, EmployeeDTO employeeDTO) {
        Optional<Employee> existingEmployee = employeeRepository.findById(id);
        
        if (existingEmployee.isPresent()) {
            Employee employee = existingEmployee.get();
            employee.setName(employeeDTO.getName());
            employee.setAge(employeeDTO.getAge());
            employee.setDepartment(employeeDTO.getDepartment());
            
            Employee updatedEmployee = employeeRepository.save(employee);
            return Optional.of(convertToDTO(updatedEmployee));
        }
        
        return Optional.empty();
    }
    
    /**
     * Delete an employee by ID
     * @param id the employee ID
     * @return true if deleted, false if not found
     */
    public boolean deleteEmployee(Long id) {
        if (employeeRepository.existsById(id)) {
            employeeRepository.deleteById(id);
            return true;
        }
        return false;
    }
    
    /**
     * Get employees by department
     * @param department the department name
     * @return list of employees in the department
     */
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getEmployeesByDepartment(String department) {
        List<Employee> employees = employeeRepository.findByDepartment(department);
        return employees.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get employees by age range
     * @param minAge minimum age
     * @param maxAge maximum age
     * @return list of employees in the age range
     */
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getEmployeesByAgeRange(Integer minAge, Integer maxAge) {
        List<Employee> employees = employeeRepository.findByAgeBetween(minAge, maxAge);
        return employees.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Search employees by name
     * @param name the name to search for
     * @return list of employees matching the name
     */
    @Transactional(readOnly = true)
    public List<EmployeeDTO> searchEmployeesByName(String name) {
        List<Employee> employees = employeeRepository.findByNameContainingIgnoreCase(name);
        return employees.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get employee count by department
     * @param department the department name
     * @return count of employees in the department
     */
    @Transactional(readOnly = true)
    public long getEmployeeCountByDepartment(String department) {
        return employeeRepository.countByDepartment(department);
    }
    
    /**
     * Convert Entity to DTO
     * @param employee the employee entity
     * @return employee DTO
     */
    private EmployeeDTO convertToDTO(Employee employee) {
        return new EmployeeDTO(
                employee.getId(),
                employee.getName(),
                employee.getAge(),
                employee.getDepartment()
        );
    }
    
    /**
     * Convert DTO to Entity
     * @param employeeDTO the employee DTO
     * @return employee entity
     */
    private Employee convertToEntity(EmployeeDTO employeeDTO) {
        Employee employee = new Employee();
        employee.setName(employeeDTO.getName());
        employee.setAge(employeeDTO.getAge());
        employee.setDepartment(employeeDTO.getDepartment());
        return employee;
    }
}
