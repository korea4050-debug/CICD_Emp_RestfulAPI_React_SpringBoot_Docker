package com.emp.demo.service;

import com.emp.demo.domain.Employees;
import com.emp.demo.dto.EmployeeRequest;
import com.emp.demo.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional(readOnly = true)
public class EmployeeService {
    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<Employees> findAll() {
        return employeeRepository.findAllOrderByIdDesc();
    }

    @Transactional
    public Employees create(EmployeeRequest employeeRequest) {
        Employees employee = new Employees();
        employee.setName(employeeRequest.getName());
        employee.setAge(employeeRequest.getAge());
        employee.setJob(employeeRequest.getJob());
        employee.setLanguage(employeeRequest.getLanguage());
        employee.setPay(employeeRequest.getPay());
        return employeeRepository.save(employee);
    }

    @Transactional
    public Employees update(Long id, EmployeeRequest employeeRequest) {
        Employees employee = employeeRepository.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Employee not found"));
        employee.setName(employeeRequest.getName());
        employee.setAge(employeeRequest.getAge());
        employee.setJob(employeeRequest.getJob());
        employee.setLanguage(employeeRequest.getLanguage());
        employee.setPay(employeeRequest.getPay());
        employeeRepository.save(employee);
        return employee;
    }

    @Transactional
    public Boolean delete(Long id) {
        Employees employee = employeeRepository.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Employee not found"));
        employeeRepository.delete(employee);
        return true;
    }
}
