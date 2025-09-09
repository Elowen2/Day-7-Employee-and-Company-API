package com.example.employee;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("employees")
public class EmployeeController {
    private List<Employee> employees = new ArrayList<>();
    private int id = 0;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Employee create(@RequestBody Employee employee) {
        int id = ++this.id;
        Employee newEmployee = new Employee(id, employee.name(), employee.age(), employee.gender(), employee.salary());
        employees.add(newEmployee);
        return newEmployee;
    }

    @GetMapping("{id}")
    public Employee get(@PathVariable int id) {

        for (Employee e : employees) {
            if (e.id().equals(id)) {
                return e;
            }
        }
        return null;
    }

    @PutMapping("{id}")
    public Employee updateEmployee(@PathVariable int id, @RequestBody Employee updatedEmployee) {
        for (int i = 0; i < employees.size(); i++) {
            Employee employee = employees.get(i);
            if (employee.id() == id) {
                Employee newEmployee = new Employee(
                        id,
                        updatedEmployee.name(),
                        updatedEmployee.age(),
                        updatedEmployee.gender(),
                        updatedEmployee.salary()
                );
                employees.set(i, newEmployee);
                return newEmployee;
            }
        }
        return null;
    }

    @DeleteMapping("{id}")
    public void deleteEmployee(@PathVariable int id) {
            for (int i = 0; i < employees.size(); i++) {
                Employee employee = employees.get(i);
                if (employee.id() == id) {
                    employees.remove(i);
                }
            }
    }

    @GetMapping()
    public List<Employee> index(@RequestParam(required = false) String gender,@RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        if (page == null || size == null) {
            return employees;
        }
        if (gender == null) {
            return employees.stream()
                    .skip((long) (page - 1) * size)
                    .limit(size)
                    .toList();
        }

        return employees.stream().filter(employee -> employee.gender().compareToIgnoreCase(gender) == 0)
                .toList();
    }


    public void clear() {
        employees.clear();
    }
}
