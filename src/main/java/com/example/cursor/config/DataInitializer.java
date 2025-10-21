package com.example.cursor.config;

import com.example.cursor.entity.Employee;
import com.example.cursor.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Data initializer to populate sample employee data
 */
@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Override
    public void run(String... args) throws Exception {
        // Create sample employees if none exist
        if (employeeRepository.count() == 0) {
            createSampleEmployees();
        }
    }
    
    private void createSampleEmployees() {
        Employee emp1 = new Employee("John Doe", 30, "Engineering");
        Employee emp2 = new Employee("Jane Smith", 25, "Marketing");
        Employee emp3 = new Employee("Bob Johnson", 35, "Engineering");
        Employee emp4 = new Employee("Alice Brown", 28, "HR");
        Employee emp5 = new Employee("Charlie Wilson", 32, "Finance");
        
        employeeRepository.save(emp1);
        employeeRepository.save(emp2);
        employeeRepository.save(emp3);
        employeeRepository.save(emp4);
        employeeRepository.save(emp5);
        
        System.out.println("Sample employee data created successfully!");
    }
}
