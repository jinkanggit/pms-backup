package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.DatabaseBackup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DatabaseBackupRepository extends JpaRepository<DatabaseBackup, String>,
        QuerydslPredicateExecutor<DatabaseBackup>, PagingAndSortingRepository<DatabaseBackup, String> {

}
