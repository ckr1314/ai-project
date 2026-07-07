package com.note.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.note.common.R;
import com.note.entity.Notebook;
import com.note.service.NotebookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notebook")
public class NotebookController {

    @Autowired
    private NotebookService notebookService;

    @GetMapping("/list")
    public R list() {
        LambdaQueryWrapper<Notebook> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Notebook::getSortOrder);
        List<Notebook> list = notebookService.list(wrapper);
        return R.ok(list);
    }

    @PostMapping("/create")
    public R create(@RequestBody Notebook notebook) {
        notebookService.save(notebook);
        return R.ok(notebook);
    }

    @PutMapping("/update")
    public R update(@RequestBody Notebook notebook) {
        notebookService.updateById(notebook);
        return R.ok(notebook);
    }

    @DeleteMapping("/delete/{id}")
    public R delete(@PathVariable Long id) {
        if (id == 1) {
            return R.error("不能删除默认笔记本");
        }
        boolean success = notebookService.deleteNotebook(id);
        return success ? R.ok("删除成功") : R.error("删除失败");
    }

    @PutMapping("/sort")
    public R updateSort(@RequestBody List<Notebook> notebooks) {
        for (Notebook nb : notebooks) {
            Notebook update = new Notebook();
            update.setId(nb.getId());
            update.setSortOrder(nb.getSortOrder());
            notebookService.updateById(update);
        }
        return R.ok("排序更新成功");
    }
}
