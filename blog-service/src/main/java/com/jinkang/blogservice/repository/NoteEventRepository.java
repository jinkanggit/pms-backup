package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.NoteEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteEventRepository extends JpaRepository<NoteEvent, Integer> {

    List<NoteEvent> findByNoteId(Integer noteId);

    void deleteByNoteIdAndEventId(Integer noteId, Integer eventId);

    List<NoteEvent> findByEventId(Integer eventId);
}
