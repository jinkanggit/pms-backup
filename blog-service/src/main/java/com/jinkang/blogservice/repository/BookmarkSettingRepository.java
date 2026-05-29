package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.BookmarkSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookmarkSettingRepository extends JpaRepository<BookmarkSetting, Integer> {

    Optional<BookmarkSetting> findByConfigKey(String configKey);
}
