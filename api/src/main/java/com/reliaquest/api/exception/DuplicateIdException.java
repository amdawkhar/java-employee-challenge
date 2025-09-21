package com.reliaquest.api.exception;

import java.util.UUID;

public class DuplicateIdException extends RuntimeException {
    public DuplicateIdException(UUID uuid) {
        super("Employee with uuid " + uuid + " already exists");
    }
}
