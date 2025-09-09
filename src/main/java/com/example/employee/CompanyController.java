package com.example.employee;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

class Company {
    private Long id;
    private String name;

    public Company(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    // Getter + Setter
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

@RestController
@RequestMapping("/companies")
public class CompanyController {

    private List<Company> companies = new ArrayList<>();
    private AtomicLong idGenerator = new AtomicLong(1);

    // GET /companies —— 获取公司列表
    @GetMapping
    public ResponseEntity<List<Company>> getCompanies() {
        return ResponseEntity.ok(companies);
    }

    // GET /companies/1 —— 获取单个公司
    @GetMapping("/{id}")
    public ResponseEntity<Company> getCompany(@PathVariable Long id) {
        Optional<Company> company = companies.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();
        return company.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // GET /companies?page=1&size=5 —— 分页（简化模拟，仅返回全部）
    @GetMapping(params = {"page", "size"})
    public ResponseEntity<List<Company>> getCompaniesByPage(
            @RequestParam Integer page,
            @RequestParam Integer size) {
        return ResponseEntity.ok(companies);
    }

    // POST /companies —— 创建公司
    @PostMapping
    public ResponseEntity<Company> createCompany(@RequestBody Company company) {
        company.setId(idGenerator.getAndIncrement());
        companies.add(company);
        return ResponseEntity.ok(company);
    }

    // PUT /companies/1 —— 更新公司
    @PutMapping("/{id}")
    public ResponseEntity<Company> updateCompany(
            @PathVariable Long id,
            @RequestBody Company updatedCompany) {
        Optional<Company> existing = companies.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();
        if (existing.isPresent()) {
            Company company = existing.get();
            company.setName(updatedCompany.getName());
            return ResponseEntity.ok(company);
        }
        return ResponseEntity.notFound().build();
    }

    // DELETE /companies/1 —— 删除公司
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCompany(@PathVariable Long id) {
        boolean removed = companies.removeIf(c -> c.getId().equals(id));
        return removed ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}