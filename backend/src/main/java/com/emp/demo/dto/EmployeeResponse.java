package com.emp.demo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class EmployeeResponse {
    private Long id;
    @NotBlank
    private String name;
    @Min(0)
    private Integer age;
    @NotBlank
    private String job;
    @NotBlank
    private String language;
    @Min(0)
    private Integer pay;
}
