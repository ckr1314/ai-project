package com.note.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.note.entity.Note;
import com.note.entity.Tag;
import com.note.mapper.NoteMapper;
import com.note.mapper.NoteTagMapper;
import com.note.mapper.TagMapper;
import com.note.service.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NoteServiceImpl extends ServiceImpl<NoteMapper, Note> implements NoteService {

    @Autowired
    private NoteMapper noteMapper;
    @Autowired
    private TagMapper tagMapper;
    @Autowired
    private NoteTagMapper noteTagMapper;

    @Override
    public IPage<Note> getNotePage(Integer pageNum, Integer pageSize, Long notebookId, String keyword) {
        Page<Note> page = new Page<>(pageNum, pageSize);
        IPage<Note> result = noteMapper.selectNotePage(page, notebookId, keyword);
        // 填充标签
        for (Note note : result.getRecords()) {
            List<Tag> tags = tagMapper.selectTagsByNoteId(note.getId());
            note.setTags(tags);
        }
        return result;
    }

    @Override
    public IPage<Note> getNotesByTag(Integer pageNum, Integer pageSize, Long tagId, String keyword) {
        Page<Note> page = new Page<>(pageNum, pageSize);
        IPage<Note> result = noteMapper.selectNotesByTag(page, tagId, keyword);
        for (Note note : result.getRecords()) {
            List<Tag> tags = tagMapper.selectTagsByNoteId(note.getId());
            note.setTags(tags);
        }
        return result;
    }

    @Override
    public IPage<Note> getDeletedNotes(Integer pageNum, Integer pageSize) {
        Page<Note> page = new Page<>(pageNum, pageSize);
        return noteMapper.selectDeletedNotes(page);
    }

    @Override
    public Note getNoteDetail(Long id) {
        Note note = noteMapper.selectNoteDetail(id);
        if (note != null) {
            List<Tag> tags = tagMapper.selectTagsByNoteId(id);
            note.setTags(tags);
        }
        return note;
    }

    @Override
    public boolean softDelete(Long id) {
        return noteMapper.softDeleteById(id) > 0;
    }

    @Override
    public boolean restore(Long id) {
        return noteMapper.restoreById(id) > 0;
    }

    @Override
    @Transactional
    public boolean forceDelete(Long id) {
        // 删除笔记的标签关联
        noteTagMapper.deleteByNoteId(id);
        // 彻底删除笔记
        return removeById(id);
    }

    @Override
    @Transactional
    public int clearTrash() {
        // 获取所有已删除的笔记
        List<Note> deletedNotes = noteMapper.selectDeletedNotes(
                new Page<>(1, Integer.MAX_VALUE)).getRecords();
        for (Note note : deletedNotes) {
            noteTagMapper.deleteByNoteId(note.getId());
        }
        // 批量删除
        int count = 0;
        for (Note note : deletedNotes) {
            if (removeById(note.getId())) {
                count++;
            }
        }
        return count;
    }

    @Override
    public boolean togglePin(Long id) {
        return noteMapper.togglePin(id) > 0;
    }

    @Override
    @Transactional
    public boolean saveNote(Note note) {
        // 提取纯文本用于搜索
        if (note.getContent() != null) {
            note.setPlainText(extractPlainText(note.getContent()));
        }
        if (note.getNotebookId() == null) {
            note.setNotebookId(1L); // 默认笔记本
        }
        return save(note);
    }

    @Override
    @Transactional
    public boolean updateNote(Note note) {
        if (note.getContent() != null) {
            note.setPlainText(extractPlainText(note.getContent()));
        }
        return updateById(note);
    }

    /**
     * 从 HTML 内容中提取纯文本
     */
    private String extractPlainText(String html) {
        if (html == null) return "";
        // 简单去除 HTML 标签
        String text = html.replaceAll("<[^>]+>", " ")
                .replaceAll("&nbsp;", " ")
                .replaceAll("&lt;", "<")
                .replaceAll("&gt;", ">")
                .replaceAll("&amp;", "&")
                .replaceAll("&quot;", "\"")
                .replaceAll("\\s+", " ")
                .trim();
        // 截取前500个字符作为摘要
        if (text.length() > 500) {
            text = text.substring(0, 500);
        }
        return text;
    }
}
