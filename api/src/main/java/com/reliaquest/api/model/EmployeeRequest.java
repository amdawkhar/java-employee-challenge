package com.reliaquest.api.model;

import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder(toBuilder = true)
public class EmployeeRequest {
    private UUID id;
    private String firstName;
    private String name;
    private Integer salary;
    private Integer age;
    private String title;
    private String email;
}
