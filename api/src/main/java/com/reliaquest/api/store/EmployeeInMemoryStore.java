package com.reliaquest.api.store;

import com.reliaquest.api.comparator.EmployeeSalaryComparator;
import com.reliaquest.api.exception.DuplicateIdException;
import com.reliaquest.api.model.Employee;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Repository
@Slf4j
public final class EmployeeInMemoryStore implements IStore<Employee> {
    private final Map<UUID, Employee> employeeById;
    private final TreeSet<Employee> employeeSet;
    private final Map<String, Set<Employee>> empSetByToken;

    public EmployeeInMemoryStore() {
        this.employeeById = new ConcurrentHashMap<>();
        this.employeeSet = new TreeSet(new EmployeeSalaryComparator());
        this.empSetByToken = new HashMap<>();
    }

    @Override
    public Optional<Employee> findById(@NonNull UUID uuid) {
        log.debug("searching for employee by uuid {}", uuid);
        Employee employee = employeeById.get(uuid);
        if (employee == null) {
            log.info("employee with uuid {} not found", uuid);
        } else {
            employee = employee.clone();
        }
        return Optional.ofNullable(employee);
    }

    @Override
    public List<Employee> getByName(@NonNull String name) {
        String[] tokens = name.toLowerCase().split("\\s+");
        Set<Employee> employeesSet = new HashSet<>();
        for (String token : tokens) {
            log.debug("searching for employee with token name: {}", name);
            if (empSetByToken.containsKey(token)) {
                employeesSet.addAll(empSetByToken.get(token));
            }
        }
        return cloneToResult(employeesSet);
    }

    @Override
    public synchronized Employee deleteById(@NonNull UUID uuid) {
        log.info("deleting employee by uuid {}", uuid);
        Employee e = employeeById.get(uuid);
        if (e != null) {
            employeeSet.remove(e);
            removeFromEmployeeSet(e);
            employeeById.remove(uuid);
        }
        return e;
    }

    @Override
    public synchronized Employee create(@NonNull Employee employee) {
        Employee e = employeeById.get(employee.getId());
        if (e != null) {
            throw new DuplicateIdException(employee.getId());
        }
        Employee newEmployee = employee.clone();
        employeeSet.add(newEmployee);
        employeeById.put(employee.getId(), newEmployee);
        addToEmployeeSet(employee);
        return employee;
    }

    @Override
    public List<Employee> getAll() {
        return cloneToResult(employeeSet);
    }

    @Override
    public Optional<Employee> getHighestSalaryOfEmployees() {
        Employee highestSalary = null;
        if (!employeeSet.isEmpty()) {
            Employee employee = employeeSet.first();
            highestSalary = employee.clone();
        } else {
            log.info("No employees found");
        }
        return Optional.ofNullable(highestSalary);
    }

    @Override
    public List<Employee> getTopSalaried(int level) {
        return cloneToResult(employeeSet.stream().limit(level).collect(Collectors.toList()));
    }

    private void addToEmployeeSet(Employee employee) {
        String[] tokens = employee.getName().toLowerCase().split("\\s+");
        for (String token : tokens) {
            empSetByToken.computeIfAbsent(token, k -> new HashSet<>()).add(employee);
        }
    }

    private void removeFromEmployeeSet(Employee employee) {
        String[] tokens = employee.getName().toLowerCase().split("\\s+");
        for (String token : tokens) {
            Set<Employee> set = empSetByToken.get(token);
            if (set != null) {
                set.remove(employee);
                if (set.isEmpty()) {
                    empSetByToken.remove(token);
                }
            }
        }
    }

    private List<Employee> cloneToResult(Collection<Employee> employees) {
        List<Employee> result = new ArrayList<>();
        if (employees != null) {
            for (Employee employee : employees) {
                Employee CloneEmp = employee.clone();
                result.add(CloneEmp);
            }
        }
        return result;
    }
}
