package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.BookmarkTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BookmarkTagRepository extends JpaRepository<BookmarkTag, Integer> {

    List<BookmarkTag> findByBookmarkId(Integer bookmarkId);

    List<BookmarkTag> findByTagName(String tagName);

    void deleteByBookmarkId(Integer bookmarkId);

    List<BookmarkTag> findByBookmarkIdIn(List<Integer> bookmarkIds);

    @Query(value = "SELECT DISTINCT tag_name FROM bookmark_tag WHERE tag_name IS NOT NULL", nativeQuery = true)
    List<String> findDistinctTagNames();
}
