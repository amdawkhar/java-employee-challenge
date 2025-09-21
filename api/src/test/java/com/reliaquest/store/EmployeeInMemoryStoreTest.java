package com.reliaquest.store;

import static org.junit.jupiter.api.Assertions.*;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.store.EmployeeInMemoryStore;
import com.reliaquest.api.store.IStore;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class EmployeeInMemoryStoreTest {
    private IStore repository;
    UUID[] uuids = new UUID[] {
        UUID.randomUUID(),
        UUID.randomUUID(),
        UUID.randomUUID(),
        UUID.randomUUID(),
        UUID.randomUUID(),
        UUID.randomUUID(),
        UUID.randomUUID(),
        UUID.randomUUID(),
        UUID.randomUUID(),
        UUID.randomUUID(),
        UUID.randomUUID(),
        UUID.randomUUID(),
        UUID.randomUUID()
    };
    int[] salary = new int[] {
        111, 222, 333, 444, 555, 666, 777, 888, 9999, 11111, 22222, 33333, 44444,
    };

    String[] names = {
        "Amol Dawkhar", "Priya Dawkhar", "Rohan Gupta", "Sneha Kulkarni",
        "Vikram Singh", "Anjali Mehta", "Karan Joshi", "Neha Patil",
        "Amit Reddy", "Pooja Verma", "Siddharth Rao", "Ritika Kapoor",
        "Manish Choudhary"
    };

    @BeforeEach
    void setUp() {
        repository = new EmployeeInMemoryStore();
        int index = 0;
        for (UUID uuid : uuids) {
            repository.create(Employee.builder()
                    .id(uuid)
                    .age(36)
                    .title("software engineer")
                    .email("test@gmail.com")
                    .name(names[index])
                    .salary(salary[index])
                    .build());
            index++;
        }
    }

    @Test
    void testFindById() {
        Optional<Employee> found = repository.findById(uuids[12]);
        assertTrue(found.isPresent());
        assertEquals("Manish Choudhary", found.get().getName());
    }

    @Test
    void testFindByIdNotFound() {
        Optional<Employee> found = repository.findById(UUID.randomUUID());
        assertTrue(found.isEmpty());
    }

    @Test
    void testGetByName() {
        List<Employee> employees = repository.getByName("Anjali Mehta");
        assertEquals(1, employees.size());
        assertEquals("Anjali Mehta", employees.iterator().next().getName());
    }

    @Test
    void testGetByNameForSureName() {
        List<Employee> employees = repository.getByName("Dawkhar");
        assertEquals(2, employees.size());
    }

    @Test
    void testGetByNameNotFound() {
        List<Employee> employees = repository.getByName("Test Employee");
        assertTrue(employees.isEmpty());
    }

    @Test
    void testGetHighestSalaryOfEmployees() {
        Optional<Employee> employee = repository.getHighestSalaryOfEmployees();
        assertTrue(employee.isPresent());
        assertEquals(44444, employee.get().getSalary());
    }

    @Test
    void testGetTopSalaried() {
        Set<Integer> topFiveSalary = Set.of(44444, 33333, 9999, 11111, 22222);
        List<Employee> employeeSet = repository.getTopSalaried(5);
        assertTrue(employeeSet.size() == 5);
        for (Employee employee : employeeSet) {
            assertTrue(topFiveSalary.contains(employee.getSalary()));
        }
    }
}
