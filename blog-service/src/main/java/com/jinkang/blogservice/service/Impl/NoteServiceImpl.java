package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.*;
import com.jinkang.blogservice.model.NoteModel;
import com.jinkang.blogservice.query.NoteQuery;
import com.jinkang.blogservice.repository.*;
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
import java.util.stream.Collectors;

@Slf4j
@Service
public class NoteServiceImpl implements NoteService {

    @Resource
    private NoteRepository noteRepository;

    @Resource
    private NoteTagRepository noteTagRepository;

    @Resource
    private NoteEventRepository noteEventRepository;

    @Resource
    private CategroyRepository categroyRepository;

    @Resource
    private TagRepository tagRepository;

    @Resource
    private ArticleRepository articleRepository;

    @Override
    public PageResult<NoteModel> getNotePage(NoteQuery query) {
        Specification<Note> spec = (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("isDeleted"), false));
            if (query.getUserId() != null) {
                predicates.add(cb.equal(root.get("userId"), query.getUserId()));
            }
            if (query.getCategoryId() != null) {
                predicates.add(cb.equal(root.get("categoryId"), query.getCategoryId()));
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
            if (query.getTagId() != null) {
                List<Integer> noteIds = noteTagRepository.findByTagId(query.getTagId())
                        .stream().map(NoteTag::getNoteId).collect(Collectors.toList());
                if (noteIds.isEmpty()) {
                    predicates.add(cb.disjunction());
                } else {
                    predicates.add(root.get("id").in(noteIds));
                }
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        PageRequest pageRequest = PageRequest.of(
                query.getPageRequest().getPageNumber(),
                query.getPageRequest().getPageSize(),
                Sort.by(Sort.Order.desc("isPinned"), Sort.Order.desc("updateTime"))
        );
        Page<Note> page = noteRepository.findAll(spec, pageRequest);
        List<NoteModel> models = page.getContent().stream().map(this::entityToModel).collect(Collectors.toList());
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
        note.setCategoryId(model.getCategoryId());
        note.setSummary(model.getSummary());
        note.setIsPinned(model.getIsPinned() != null ? model.getIsPinned() : false);
        note.setIsDeleted(false);
        note = noteRepository.save(note);

        saveNoteTags(note.getId(), model.getTagIdList());
        saveNoteEvents(note.getId(), model.getLinkedEventIds());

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
        if (model.getCategoryId() != null) note.setCategoryId(model.getCategoryId());
        if (model.getSummary() != null) note.setSummary(model.getSummary());
        if (model.getIsPinned() != null) note.setIsPinned(model.getIsPinned());
        note = noteRepository.save(note);

        if (model.getTagIdList() != null) {
            noteTagRepository.deleteByNoteId(note.getId());
            saveNoteTags(note.getId(), model.getTagIdList());
        }
        if (model.getLinkedEventIds() != null) {
            noteEventRepository.findByNoteId(note.getId())
                    .forEach(ne -> noteEventRepository.delete(ne));
            saveNoteEvents(note.getId(), model.getLinkedEventIds());
        }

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
        article.setTitle(note.getTitle());
        article.setContent(note.getContentHtml());
        article.setUserId(note.getUserId());
        article.setCategoryId(note.getCategoryId());
        article.setArtStatus(com.jinkang.blogservice.enumerate.ArticleArtStatusEnum.DRAFT);
        article.setDescription(note.getSummary());
        article.setViews(0L);
        article.setTotalWords((long) (note.getContent() != null ? note.getContent().length() : 0));
        articleRepository.save(article);

        // 复制标签到文章
        List<NoteTag> noteTags = noteTagRepository.findByNoteId(noteId);
        // 文章标签通过 ArticleTag 处理，此处暂不复制

        return entityToModel(note);
    }

    @Override
    @Transactional
    public void linkEvent(Integer noteId, Integer eventId) {
        List<NoteEvent> existing = noteEventRepository.findByNoteId(noteId).stream()
                .filter(ne -> ne.getEventId().equals(eventId))
                .collect(Collectors.toList());
        if (existing.isEmpty()) {
            NoteEvent ne = new NoteEvent();
            ne.setNoteId(noteId);
            ne.setEventId(eventId);
            noteEventRepository.save(ne);
        }
    }

    @Override
    @Transactional
    public void unlinkEvent(Integer noteId, Integer eventId) {
        noteEventRepository.deleteByNoteIdAndEventId(noteId, eventId);
    }

    private void saveNoteTags(Integer noteId, List<Integer> tagIdList) {
        if (tagIdList != null) {
            for (Integer tagId : tagIdList) {
                NoteTag nt = new NoteTag();
                nt.setNoteId(noteId);
                nt.setTagId(tagId);
                noteTagRepository.save(nt);
            }
        }
    }

    private void saveNoteEvents(Integer noteId, List<Integer> eventIds) {
        if (eventIds != null) {
            for (Integer eventId : eventIds) {
                NoteEvent ne = new NoteEvent();
                ne.setNoteId(noteId);
                ne.setEventId(eventId);
                noteEventRepository.save(ne);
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
        model.setCategoryId(note.getCategoryId());
        model.setSummary(note.getSummary());
        model.setIsPinned(note.getIsPinned());
        model.setCreateTime(note.getCreateTime());
        model.setUpdateTime(note.getUpdateTime());

        // 分类名称
        if (note.getCategoryId() != null) {
            categroyRepository.findById(note.getCategoryId()).ifPresent(c -> model.setCategoryName(c.getCategoryName()));
        }

        // 标签
        List<NoteTag> noteTags = noteTagRepository.findByNoteId(note.getId());
        model.setTagIdList(noteTags.stream().map(NoteTag::getTagId).collect(Collectors.toList()));
        List<String> tagNames = new ArrayList<>();
        for (NoteTag nt : noteTags) {
            tagRepository.findById(nt.getTagId()).ifPresent(t -> tagNames.add(t.getTagName()));
        }
        model.setTagNameList(tagNames);

        // 关联事务
        List<NoteEvent> noteEvents = noteEventRepository.findByNoteId(note.getId());
        model.setLinkedEventIds(noteEvents.stream().map(NoteEvent::getEventId).collect(Collectors.toList()));

        return model;
    }
}
