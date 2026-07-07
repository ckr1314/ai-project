package com.note.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.note.entity.Tag;
import java.util.List;

public interface TagService extends IService<Tag> {
    List<Tag> getTagsByNoteId(Long noteId);
    void saveNoteTags(Long noteId, List<Long> tagIds);
}
