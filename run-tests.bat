@echo off
echo ========================================
echo Employee Management API - Test Runner
echo ========================================
echo.

echo Running all tests...
mvn clean test

echo.
echo ========================================
echo Test Results Summary
echo ========================================
echo.
echo Unit Tests:
echo - EmployeeServiceTest: Service layer business logic
echo - EmployeeControllerTest: REST endpoint testing
echo.
echo Integration Tests:
echo - EmployeeRepositoryTest: JPA repository testing
echo - EmployeeIntegrationTest: End-to-end workflow testing
echo.
echo Test Reports:
echo - Surefire Reports: target/surefire-reports/
echo - Coverage Reports: target/site/jacoco/ (if jacoco plugin enabled)
echo.
echo ========================================
echo Testing completed!
echo ========================================
pause
