package com.note.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.note.entity.Note;

public interface NoteService extends IService<Note> {
    IPage<Note> getNotePage(Integer pageNum, Integer pageSize, Long notebookId, String keyword);
    IPage<Note> getNotesByTag(Integer pageNum, Integer pageSize, Long tagId, String keyword);
    IPage<Note> getDeletedNotes(Integer pageNum, Integer pageSize);
    Note getNoteDetail(Long id);
    boolean softDelete(Long id);
    boolean restore(Long id);
    boolean forceDelete(Long id);
    int clearTrash();
    boolean togglePin(Long id);
    boolean saveNote(Note note);
    boolean updateNote(Note note);
}
