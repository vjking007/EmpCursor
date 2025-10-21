package com.example.cursor.controller;

import com.example.cursor.dto.EmployeeDTO;
import com.example.cursor.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * REST Controller for Employee operations
 * Provides CRUD endpoints for employee management
 */
@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*")
@Tag(name = "Employee Management", description = "APIs for managing employees")
public class EmployeeController {
    
    @Autowired
    private EmployeeService employeeService;
    
    /**
     * Create a new employee
     * POST /api/employees
     */
    @Operation(
            summary = "Create a new employee",
            description = "Creates a new employee with the provided information. All fields are required and validated."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Employee created successfully",
                    content = @Content(schema = @Schema(implementation = EmployeeDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content)
    })
    @PostMapping
    public ResponseEntity<EmployeeDTO> createEmployee(
            @Parameter(description = "Employee data to create", required = true)
            @Valid @RequestBody EmployeeDTO employeeDTO) {
        try {
            EmployeeDTO createdEmployee = employeeService.createEmployee(employeeDTO);
            return new ResponseEntity<>(createdEmployee, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }
    
    /**
     * Get all employees
     * GET /api/employees
     */
    @Operation(
            summary = "Get all employees",
            description = "Retrieves a list of all employees in the system"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved all employees",
                    content = @Content(schema = @Schema(implementation = EmployeeDTO.class)))
    })
    @GetMapping
    public ResponseEntity<List<EmployeeDTO>> getAllEmployees() {
        List<EmployeeDTO> employees = employeeService.getAllEmployees();
        return new ResponseEntity<>(employees, HttpStatus.OK);
    }
    
    /**
     * Get employee by ID
     * GET /api/employees/{id}
     */
    @Operation(
            summary = "Get employee by ID",
            description = "Retrieves a specific employee by their unique identifier"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employee found",
                    content = @Content(schema = @Schema(implementation = EmployeeDTO.class))),
            @ApiResponse(responseCode = "404", description = "Employee not found",
                    content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDTO> getEmployeeById(
            @Parameter(description = "Employee ID", required = true, example = "1")
            @PathVariable Long id) {
        Optional<EmployeeDTO> employee = employeeService.getEmployeeById(id);
        return employee.map(employeeDTO -> new ResponseEntity<>(employeeDTO, HttpStatus.OK))
                      .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
    
    /**
     * Update an existing employee
     * PUT /api/employees/{id}
     */
    @Operation(
            summary = "Update an existing employee",
            description = "Updates an existing employee with new information. All fields are required and validated."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employee updated successfully",
                    content = @Content(schema = @Schema(implementation = EmployeeDTO.class))),
            @ApiResponse(responseCode = "404", description = "Employee not found",
                    content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeDTO> updateEmployee(
            @Parameter(description = "Employee ID to update", required = true, example = "1")
            @PathVariable Long id, 
            @Parameter(description = "Updated employee data", required = true)
            @Valid @RequestBody EmployeeDTO employeeDTO) {
        Optional<EmployeeDTO> updatedEmployee = employeeService.updateEmployee(id, employeeDTO);
        return updatedEmployee.map(updatedEmp -> new ResponseEntity<>(updatedEmp, HttpStatus.OK))
                            .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
    
    /**
     * Delete an employee by ID
     * DELETE /api/employees/{id}
     */
    @Operation(
            summary = "Delete an employee",
            description = "Deletes an employee by their unique identifier"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Employee deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(
            @Parameter(description = "Employee ID to delete", required = true, example = "1")
            @PathVariable Long id) {
        boolean deleted = employeeService.deleteEmployee(id);
        return deleted ? new ResponseEntity<>(HttpStatus.NO_CONTENT) 
                      : new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    
    /**
     * Get employees by department
     * GET /api/employees/department/{department}
     */
    @Operation(
            summary = "Get employees by department",
            description = "Retrieves all employees belonging to a specific department"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved employees by department",
                    content = @Content(schema = @Schema(implementation = EmployeeDTO.class)))
    })
    @GetMapping("/department/{department}")
    public ResponseEntity<List<EmployeeDTO>> getEmployeesByDepartment(
            @Parameter(description = "Department name", required = true, example = "Engineering")
            @PathVariable String department) {
        List<EmployeeDTO> employees = employeeService.getEmployeesByDepartment(department);
        return new ResponseEntity<>(employees, HttpStatus.OK);
    }
    
    /**
     * Get employees by age range
     * GET /api/employees/age-range?minAge={minAge}&maxAge={maxAge}
     */
    @Operation(
            summary = "Get employees by age range",
            description = "Retrieves all employees within a specified age range"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved employees by age range",
                    content = @Content(schema = @Schema(implementation = EmployeeDTO.class)))
    })
    @GetMapping("/age-range")
    public ResponseEntity<List<EmployeeDTO>> getEmployeesByAgeRange(
            @Parameter(description = "Minimum age", required = true, example = "25")
            @RequestParam Integer minAge, 
            @Parameter(description = "Maximum age", required = true, example = "35")
            @RequestParam Integer maxAge) {
        List<EmployeeDTO> employees = employeeService.getEmployeesByAgeRange(minAge, maxAge);
        return new ResponseEntity<>(employees, HttpStatus.OK);
    }
    
    /**
     * Search employees by name
     * GET /api/employees/search?name={name}
     */
    @Operation(
            summary = "Search employees by name",
            description = "Searches for employees whose names contain the specified search term (case-insensitive)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found employees matching the search term",
                    content = @Content(schema = @Schema(implementation = EmployeeDTO.class)))
    })
    @GetMapping("/search")
    public ResponseEntity<List<EmployeeDTO>> searchEmployeesByName(
            @Parameter(description = "Name to search for", required = true, example = "John")
            @RequestParam String name) {
        List<EmployeeDTO> employees = employeeService.searchEmployeesByName(name);
        return new ResponseEntity<>(employees, HttpStatus.OK);
    }
    
    /**
     * Get employee count by department
     * GET /api/employees/count/department/{department}
     */
    @Operation(
            summary = "Get employee count by department",
            description = "Returns the total number of employees in a specific department"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved employee count",
                    content = @Content(schema = @Schema(implementation = Long.class)))
    })
    @GetMapping("/count/department/{department}")
    public ResponseEntity<Long> getEmployeeCountByDepartment(
            @Parameter(description = "Department name", required = true, example = "Engineering")
            @PathVariable String department) {
        long count = employeeService.getEmployeeCountByDepartment(department);
        return new ResponseEntity<>(count, HttpStatus.OK);
    }
}
