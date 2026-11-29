package com.techprep.controller;

import com.techprep.entity.CompanyQuestion;
import com.techprep.repository.CompanyQuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/company-prep")
@RequiredArgsConstructor
public class CompanyPrepController {

    private final CompanyQuestionRepository companyQuestionRepository;

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/companies")
    public ResponseEntity<List<Map<String, Object>>> getCompanies() {
        List<Map<String, Object>> companies = List.of(
                companyCard("TCS", "TCS NQT", "Numerical Ability, Reasoning, Verbal & Pseudocode", "#2563eb"),
                companyCard("Accenture", "Accenture Cognitive & Tech", "Pseudocode Tracing, Bitwise Logic, MS Office & Aptitude", "#7c3aed"),
                companyCard("Infosys", "Infosys Campus Drive", "Pseudocode, Cryptarithmetic, Reasoning & Quantitative", "#0284c7"),
                companyCard("Wipro", "Wipro NLTH", "Core CS, OOPs, Quantitative Aptitude & Coding Logic", "#059669"),
                companyCard("Capgemini", "Capgemini Exceller", "Pseudocode, Data Structures, Cloud/CS & Aptitude", "#0d9488")
        );
        return ResponseEntity.ok(companies);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{companyName}")
    public ResponseEntity<List<CompanyQuestion>> getCompanyQuestions(@PathVariable String companyName) {
        return ResponseEntity.ok(companyQuestionRepository.findByCompanyNameIgnoreCaseOrderByIdAsc(companyName));
    }

    private Map<String, Object> companyCard(String name, String subtitle, String pattern, String color) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("name", name);
        map.put("subtitle", subtitle);
        map.put("pattern", pattern);
        map.put("color", color);
        map.put("questionCount", companyQuestionRepository.countByCompanyNameIgnoreCase(name));
        return map;
    }
}

