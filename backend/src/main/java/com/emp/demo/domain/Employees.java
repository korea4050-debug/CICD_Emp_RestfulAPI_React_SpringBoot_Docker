package com.emp.demo.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "employees")
@Getter
@Setter
@NoArgsConstructor
public class Employees {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String name;

    @Min(0)
    @Column(nullable = false)
    private Integer age;


    @NotBlank
    @Column(nullable = false, length = 100)
    private String job;


    @NotBlank
    @Column(nullable = false, length = 100)
    private String language;

    @Min(0)
    @Column(nullable = false)
    private Integer pay;
}
