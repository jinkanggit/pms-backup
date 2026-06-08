package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.NoteTag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteTagRepository extends JpaRepository<NoteTag, Integer> {

    List<NoteTag> findByNoteId(Integer noteId);

    void deleteByNoteId(Integer noteId);

    List<NoteTag> findByTagId(Integer tagId);
}
