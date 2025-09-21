package com.reliaquest.api.exception;

import java.util.UUID;

public class EmployeeNotFound extends RuntimeException {
    public EmployeeNotFound(UUID uuid) {
        super("Employee Not found with id" + uuid);
    }

    public EmployeeNotFound() {
        super("Empty Employee list");
    }
}
