package com.emp.demo.web;

import com.emp.demo.domain.Employees;
import com.emp.demo.dto.EmployeeRequest;
import com.emp.demo.dto.EmployeeResponse;
import com.emp.demo.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class EmployeeController {
    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @GetMapping("/emp/")
    public List<Employees> findAll() {
        return service.findAll();
    }

    @PostMapping("/emp/")
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse create(@Valid @RequestBody EmployeeRequest emp) {
        Employees e = service.create(emp);
        return new EmployeeResponse(e.getId(), e.getName(), e.getAge(), e.getJob(), e.getLanguage(), e.getPay());
    }

    @PutMapping("/emp/{id}/")
    public EmployeeResponse update(@PathVariable Long id, @Valid @RequestBody EmployeeRequest emp) {
        Employees e = service.update(id, emp);
        return new EmployeeResponse(e.getId(), e.getName(), e.getAge(), e.getJob(), e.getLanguage(), e.getPay());
    }

    @DeleteMapping("/emp/{id}/")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Boolean delete(@PathVariable Long id) {
        return service.delete(id);
    }

}
