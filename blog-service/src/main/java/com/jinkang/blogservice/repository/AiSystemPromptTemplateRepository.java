package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.AiSystemPromptTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiSystemPromptTemplateRepository extends JpaRepository<AiSystemPromptTemplate, Integer> {

    List<AiSystemPromptTemplate> findAllByOrderBySortOrderAsc();

    Optional<AiSystemPromptTemplate> findByIsDefaultTrue();
}
