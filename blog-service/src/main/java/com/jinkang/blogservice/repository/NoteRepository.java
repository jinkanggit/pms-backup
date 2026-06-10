package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Integer>, JpaSpecificationExecutor<Note> {

    List<Note> findByUserIdAndIsDeletedFalseOrderByIsPinnedDescUpdateTimeDesc(Integer userId);

    @Query("SELECT n FROM person_note n WHERE n.userId = :userId AND n.isDeleted = false " +
            "AND (n.title LIKE %:keyword% OR n.contentHtml LIKE %:keyword%) " +
            "ORDER BY n.isPinned DESC, n.updateTime DESC")
    List<Note> searchByKeyword(@Param("userId") Integer userId, @Param("keyword") String keyword);

    long countByUserIdAndIsDeletedFalse(Integer userId);

    List<Note> findByUserIdAndIsDeletedFalseOrderBySortOrderAscUpdateTimeDesc(Integer userId);

    List<Note> findByFolderId(Integer folderId);
}
