package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.NoteFolder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteFolderRepository extends JpaRepository<NoteFolder, Integer> {

    List<NoteFolder> findByUserIdAndParentIdOrderBySortOrder(Integer userId, Integer parentId);

    List<NoteFolder> findByUserIdOrderBySortOrder(Integer userId);

    List<NoteFolder> findByParentId(Integer parentId);

    void deleteByParentId(Integer parentId);
}
