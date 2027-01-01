package com.bookflow.categories.repository;

import com.bookflow.categories.entity.CategoriesEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriesRepository extends JpaRepository<Long, CategoriesEntity> {
}
