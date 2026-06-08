package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.RssSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RssSettingRepository extends JpaRepository<RssSetting, Integer> {

    Optional<RssSetting> findByConfigKey(String configKey);
}
