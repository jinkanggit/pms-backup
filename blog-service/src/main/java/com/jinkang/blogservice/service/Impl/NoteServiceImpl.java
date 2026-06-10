package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Article;
import com.jinkang.blogservice.entity.Note;
import com.jinkang.blogservice.entity.NoteFolder;
import com.jinkang.blogservice.model.NoteModel;
import com.jinkang.blogservice.query.NoteQuery;
import com.jinkang.blogservice.repository.ArticleRepository;
import com.jinkang.blogservice.repository.NoteFolderRepository;
import com.jinkang.blogservice.repository.NoteRepository;
import com.jinkang.blogservice.service.NoteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class NoteServiceImpl implements NoteService {

    @Resource
    private NoteRepository noteRepository;

    @Resource
    private NoteFolderRepository noteFolderRepository;

    @Resource
    private ArticleRepository articleRepository;

    @Resource
    private com.jinkang.blogservice.service.UserService userService;

    @Override
    public PageResult<NoteModel> getNotePage(NoteQuery query) {
        Specification<Note> spec = (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("isDeleted"), false));
            if (query.getUserId() != null) {
                predicates.add(cb.equal(root.get("userId"), query.getUserId()));
            }
            if (query.getFolderId() != null) {
                predicates.add(cb.equal(root.get("folderId"), query.getFolderId()));
            }
            if (query.getIsPinned() != null && query.getIsPinned()) {
                predicates.add(cb.equal(root.get("isPinned"), true));
            }
            if (query.getKeyword() != null && !query.getKeyword().trim().isEmpty()) {
                String kw = "%" + query.getKeyword().trim() + "%";
                predicates.add(cb.or(
                        cb.like(root.get("title"), kw),
                        cb.like(root.get("contentHtml"), kw)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        PageRequest pageRequest = PageRequest.of(
                query.getPageRequest().getPageNumber(),
                query.getPageRequest().getPageSize(),
                Sort.by(Sort.Order.desc("isPinned"), Sort.Order.desc("updateTime"))
        );
        Page<Note> page = noteRepository.findAll(spec, pageRequest);
        List<NoteModel> models = page.getContent().stream().map(this::entityToModel).collect(java.util.stream.Collectors.toList());
        return new PageResult<>(models, pageRequest, page.getTotalElements());
    }

    @Override
    public NoteModel getNoteById(Integer id) {
        Note note = noteRepository.findById(id).orElse(null);
        if (note == null || note.getIsDeleted()) {
            return null;
        }
        return entityToModel(note);
    }

    @Override
    @Transactional
    public NoteModel createNote(NoteModel model) {
        Note note = new Note();
        note.setUserId(model.getUserId());
        note.setTitle(model.getTitle() != null ? model.getTitle() : "无标题");
        note.setContent(model.getContent());
        note.setContentHtml(model.getContentHtml());
        note.setIsPinned(model.getIsPinned() != null ? model.getIsPinned() : false);
        note.setIsDeleted(false);
        note.setFolderId(model.getFolderId() != null ? model.getFolderId() : 0);
        note.setSortOrder(model.getSortOrder() != null ? model.getSortOrder() : 0);
        note = noteRepository.save(note);
        return entityToModel(note);
    }

    @Override
    @Transactional
    public NoteModel updateNote(NoteModel model) {
        Note note = noteRepository.findById(model.getNoteId()).orElse(null);
        if (note == null || note.getIsDeleted()) {
            return null;
        }
        if (model.getTitle() != null) note.setTitle(model.getTitle());
        if (model.getContent() != null) note.setContent(model.getContent());
        if (model.getContentHtml() != null) note.setContentHtml(model.getContentHtml());
        if (model.getIsPinned() != null) note.setIsPinned(model.getIsPinned());
        if (model.getFolderId() != null) note.setFolderId(model.getFolderId());
        if (model.getSortOrder() != null) note.setSortOrder(model.getSortOrder());
        note = noteRepository.save(note);
        return entityToModel(note);
    }

    @Override
    @Transactional
    public void deleteNote(Integer id) {
        Note note = noteRepository.findById(id).orElse(null);
        if (note != null) {
            note.setIsDeleted(true);
            noteRepository.save(note);
        }
    }

    @Override
    @Transactional
    public NoteModel convertToArticle(Integer noteId) {
        Note note = noteRepository.findById(noteId).orElse(null);
        if (note == null || note.getIsDeleted()) {
            return null;
        }
        Article article = new Article();
        article.setTitle(note.getTitle() != null ? note.getTitle() : "");
        article.setContent(note.getContentHtml());
        article.setUserId(note.getUserId());
        // 设置作者名称
        com.jinkang.blogservice.entity.User user = userService.getUserByUserName(
                (String) org.apache.shiro.SecurityUtils.getSubject().getPrincipal());
        if (user != null) {
            article.setAuthor(user.getUserName());
        } else {
            article.setAuthor("");
        }
        article.setArtStatus(com.jinkang.blogservice.enumerate.ArticleArtStatusEnum.DRAFT);
        article.setViews(0L);
        article.setCategoryId(0);
        article.setDescription("");
        article.setImageUrl("");
        article.setTotalWords((long) (note.getContent() != null ? note.getContent().length() : 0));
        articleRepository.save(article);
        log.info("笔记[id={}]已转为文章[id={}]", noteId, article.getId());

        note.setIsDeleted(true);
        noteRepository.save(note);
        return entityToModel(note);
    }

    @Override
    @Transactional
    public void moveNote(Integer noteId, Integer folderId) {
        Note note = noteRepository.findById(noteId).orElse(null);
        if (note != null) {
            note.setFolderId(folderId != null ? folderId : 0);
            noteRepository.save(note);
        }
    }

    @Override
    @Transactional
    public void sortNotes(List<Integer> noteIds) {
        for (int i = 0; i < noteIds.size(); i++) {
            Note note = noteRepository.findById(noteIds.get(i)).orElse(null);
            if (note != null) {
                note.setSortOrder(i);
                noteRepository.save(note);
            }
        }
    }

    private NoteModel entityToModel(Note note) {
        NoteModel model = new NoteModel();
        model.setNoteId(note.getId());
        model.setUserId(note.getUserId());
        model.setTitle(note.getTitle());
        model.setContent(note.getContent());
        model.setContentHtml(note.getContentHtml());
        model.setIsPinned(note.getIsPinned());
        model.setFolderId(note.getFolderId());
        model.setSortOrder(note.getSortOrder());
        model.setCreateTime(note.getCreateTime());
        model.setUpdateTime(note.getUpdateTime());

        // 文件夹名称
        if (note.getFolderId() != null && note.getFolderId() > 0) {
            noteFolderRepository.findById(note.getFolderId()).ifPresent(f -> model.setFolderName(f.getFolderName()));
        }

        return model;
    }
}
