package com.techprep.repository;

import com.techprep.entity.CompanyQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompanyQuestionRepository extends JpaRepository<CompanyQuestion, Long> {
    List<CompanyQuestion> findByCompanyNameIgnoreCaseOrderByIdAsc(String companyName);
    long countByCompanyNameIgnoreCase(String companyName);
    boolean existsByCompanyNameIgnoreCaseAndQuestionText(String companyName, String questionText);
}

