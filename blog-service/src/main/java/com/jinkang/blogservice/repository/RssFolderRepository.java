package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.RssFolder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RssFolderRepository extends JpaRepository<RssFolder, Integer> {

    List<RssFolder> findByParentId(Integer parentId);

    List<RssFolder> findByParentIdIsNull();

    List<RssFolder> findAllByOrderBySortOrderAsc();
}
