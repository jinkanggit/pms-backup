package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.model.NoteModel;
import com.jinkang.blogservice.query.NoteQuery;

public interface NoteService {

    PageResult<NoteModel> getNotePage(NoteQuery query);

    NoteModel getNoteById(Integer id);

    NoteModel createNote(NoteModel model);

    NoteModel updateNote(NoteModel model);

    void deleteNote(Integer id);

    NoteModel convertToArticle(Integer noteId);

    void linkEvent(Integer noteId, Integer eventId);

    void unlinkEvent(Integer noteId, Integer eventId);
}
