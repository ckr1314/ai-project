package com.note.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.note.common.R;
import com.note.entity.Tag;
import com.note.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tag")
public class TagController {

    @Autowired
    private TagService tagService;

    @GetMapping("/list")
    public R list() {
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Tag::getCreatedAt);
        List<Tag> list = tagService.list(wrapper);
        return R.ok(list);
    }

    @PostMapping("/create")
    public R create(@RequestBody Tag tag) {
        // 检查重名
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Tag::getName, tag.getName());
        if (tagService.count(wrapper) > 0) {
            return R.error("标签名已存在");
        }
        if (tag.getColor() == null || tag.getColor().isEmpty()) {
            tag.setColor("#409EFF");
        }
        tagService.save(tag);
        return R.ok(tag);
    }

    @PutMapping("/update")
    public R update(@RequestBody Tag tag) {
        tagService.updateById(tag);
        return R.ok(tag);
    }

    @DeleteMapping("/delete/{id}")
    public R delete(@PathVariable Long id) {
        boolean success = tagService.removeById(id);
        return success ? R.ok("删除成功") : R.error("删除失败");
    }
}
