package com.emp.demo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Setter
@Getter
@NoArgsConstructor
public class EmployeeRequest {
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