package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategroyRepository extends JpaRepository<Category, Integer> {

}
