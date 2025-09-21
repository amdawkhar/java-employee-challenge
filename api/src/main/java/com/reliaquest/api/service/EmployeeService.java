package com.reliaquest.api.service;

import com.reliaquest.api.exception.EmployeeNotFound;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeRequest;
import com.reliaquest.api.store.IStore;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final IStore<Employee> empStore;

    public List<Employee> getAllEmployees() {
        return empStore.getAll();
    }

    public List<Employee> getEmployeesByNameSearch(String name) {
        return empStore.getByName(name);
    }

    public Employee getEmployeeById(UUID id) {
        Optional<Employee> employee = empStore.findById(id);
        if (employee.isPresent()) {
            return employee.get();
        } else {
            throw new EmployeeNotFound(id);
        }
    }

    public Integer getHighestSalaryOfEmployees() {
        Optional<Employee> employee = empStore.getHighestSalaryOfEmployees();
        if (employee.isPresent()) {
            return employee.get().getSalary();
        } else {
            throw new EmployeeNotFound();
        }
    }

    public List<String> getTop10HighestEarningEmployeeNames() {
        return empStore.getTopSalaried(10).stream().map(Employee::getName).collect(Collectors.toList());
    }

    public Employee createEmployee(EmployeeRequest employeeRequest) {
        Employee employee = Employee.builder()
                .name(employeeRequest.getName())
                .age(employeeRequest.getAge())
                .salary(employeeRequest.getSalary())
                .email(employeeRequest.getEmail())
                .title(employeeRequest.getTitle())
                .id(employeeRequest.getId())
                .build();
        return empStore.create(employee);
    }

    public String deleteEmployee(UUID id) {
        Employee employee = empStore.deleteById(id);
        if (employee == null) {
            throw new EmployeeNotFound(id);
        }
        return employee.getName();
    }
}
