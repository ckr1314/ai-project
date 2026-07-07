package com.note.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.note.entity.Notebook;

public interface NotebookService extends IService<Notebook> {
    boolean deleteNotebook(Long id);
}
