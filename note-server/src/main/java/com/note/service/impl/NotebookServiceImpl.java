package com.note.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.note.entity.Note;
import com.note.entity.Notebook;
import com.note.mapper.NoteMapper;
import com.note.mapper.NotebookMapper;
import com.note.service.NotebookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotebookServiceImpl extends ServiceImpl<NotebookMapper, Notebook> implements NotebookService {

    @Autowired
    private NoteMapper noteMapper;

    @Override
    @Transactional
    public boolean deleteNotebook(Long id) {
        // 将该笔记本下的所有笔记移到"默认笔记本"（id=1）
        // 先获取默认笔记本，如果删除的就是默认笔记本则不操作
        if (id == 1) {
            return false; // 不能删除默认笔记本
        }
        // 将该笔记本下的笔记移到默认笔记本
        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Note::getNotebookId, id);
        Note note = new Note();
        note.setNotebookId(1L);
        noteMapper.update(note, wrapper);
        // 删除笔记本
        return removeById(id);
    }
}
