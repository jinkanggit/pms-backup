package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.SystemConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SystemConfigRepository extends JpaRepository<SystemConfig, Integer> {

    Optional<SystemConfig> findByConfigKey(String configKey);

    List<SystemConfig> findByConfigType(String configType);

    List<SystemConfig> findByEnabledTrue();

    boolean existsByConfigKey(String configKey);
}
