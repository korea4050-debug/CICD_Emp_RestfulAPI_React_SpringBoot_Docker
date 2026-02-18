package com.emp.demo.repository;

import com.emp.demo.domain.Employees;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface EmployeeRepository extends JpaRepository<Employees, Long> {
    default List<Employees> findAllOrderByIdDesc() {
        return findAll(Sort.by(Sort.Direction.DESC, "id"));
    }
}
