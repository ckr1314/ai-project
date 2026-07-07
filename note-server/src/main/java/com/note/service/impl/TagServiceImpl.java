package com.note.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.note.entity.Tag;
import com.note.mapper.NoteTagMapper;
import com.note.mapper.TagMapper;
import com.note.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {

    @Autowired
    private TagMapper tagMapper;
    @Autowired
    private NoteTagMapper noteTagMapper;

    @Override
    public List<Tag> getTagsByNoteId(Long noteId) {
        return tagMapper.selectTagsByNoteId(noteId);
    }

    @Override
    @Transactional
    public void saveNoteTags(Long noteId, List<Long> tagIds) {
        // 先删除旧的关联
        noteTagMapper.deleteByNoteId(noteId);
        // 再插入新的关联
        if (tagIds != null && !tagIds.isEmpty()) {
            noteTagMapper.insertBatch(noteId, tagIds);
        }
    }
}
