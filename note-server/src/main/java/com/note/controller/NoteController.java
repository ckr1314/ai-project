package com.note.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.note.common.R;
import com.note.entity.Note;
import com.note.service.NoteService;
import com.note.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/note")
public class NoteController {

    @Autowired
    private NoteService noteService;
    @Autowired
    private TagService tagService;

    /**
     * 分页查询笔记列表
     */
    @GetMapping("/list")
    public R list(@RequestParam(defaultValue = "1") Integer pageNum,
                  @RequestParam(defaultValue = "20") Integer pageSize,
                  @RequestParam(required = false) Long notebookId,
                  @RequestParam(required = false) String keyword) {
        IPage<Note> page = noteService.getNotePage(pageNum, pageSize, notebookId, keyword);
        return R.ok(page);
    }

    /**
     * 按标签查询笔记
     */
    @GetMapping("/byTag")
    public R byTag(@RequestParam(defaultValue = "1") Integer pageNum,
                   @RequestParam(defaultValue = "20") Integer pageSize,
                   @RequestParam Long tagId,
                   @RequestParam(required = false) String keyword) {
        IPage<Note> page = noteService.getNotesByTag(pageNum, pageSize, tagId, keyword);
        return R.ok(page);
    }

    /**
     * 获取笔记详情
     */
    @GetMapping("/detail/{id}")
    public R detail(@PathVariable Long id) {
        Note note = noteService.getNoteDetail(id);
        if (note == null) {
            return R.error("笔记不存在");
        }
        return R.ok(note);
    }

    /**
     * 创建笔记
     */
    @PostMapping("/create")
    public R create(@RequestBody Map<String, Object> params) {
        Note note = new Note();
        note.setTitle((String) params.getOrDefault("title", "无标题"));
        note.setContent((String) params.getOrDefault("content", ""));
        if (params.get("notebookId") != null) {
            note.setNotebookId(Long.valueOf(params.get("notebookId").toString()));
        }
        noteService.saveNote(note);

        // 保存标签关联
        @SuppressWarnings("unchecked")
        List<Integer> tagIdsRaw = (List<Integer>) params.get("tagIds");
        if (tagIdsRaw != null && !tagIdsRaw.isEmpty()) {
            List<Long> tagIds = tagIdsRaw.stream().map(Long::valueOf).toList();
            tagService.saveNoteTags(note.getId(), tagIds);
        }
        return R.ok(noteService.getNoteDetail(note.getId()));
    }

    /**
     * 更新笔记
     */
    @PutMapping("/update")
    public R update(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Note note = new Note();
        note.setId(id);
        if (params.containsKey("title")) {
            note.setTitle((String) params.get("title"));
        }
        if (params.containsKey("content")) {
            note.setContent((String) params.get("content"));
        }
        if (params.get("notebookId") != null) {
            note.setNotebookId(Long.valueOf(params.get("notebookId").toString()));
        }
        noteService.updateNote(note);

        // 更新标签关联
        if (params.containsKey("tagIds")) {
            @SuppressWarnings("unchecked")
            List<Integer> tagIdsRaw = (List<Integer>) params.get("tagIds");
            List<Long> tagIds = tagIdsRaw != null
                    ? tagIdsRaw.stream().map(Long::valueOf).toList()
                    : List.of();
            tagService.saveNoteTags(id, tagIds);
        }
        return R.ok(noteService.getNoteDetail(id));
    }

    /**
     * 软删除笔记（移入回收站）
     */
    @DeleteMapping("/delete/{id}")
    public R delete(@PathVariable Long id) {
        boolean success = noteService.softDelete(id);
        return success ? R.ok("已移入回收站") : R.error("删除失败");
    }

    /**
     * 从回收站恢复
     */
    @PutMapping("/restore/{id}")
    public R restore(@PathVariable Long id) {
        boolean success = noteService.restore(id);
        return success ? R.ok("已恢复") : R.error("恢复失败");
    }

    /**
     * 彻底删除
     */
    @DeleteMapping("/forceDelete/{id}")
    public R forceDelete(@PathVariable Long id) {
        boolean success = noteService.forceDelete(id);
        return success ? R.ok("已彻底删除") : R.error("删除失败");
    }

    /**
     * 清空回收站
     */
    @DeleteMapping("/clearTrash")
    public R clearTrash() {
        int count = noteService.clearTrash();
        return R.ok("已清空 " + count + " 条笔记");
    }

    /**
     * 切换置顶状态
     */
    @PutMapping("/togglePin/{id}")
    public R togglePin(@PathVariable Long id) {
        boolean success = noteService.togglePin(id);
        return R.ok(success);
    }

    /**
     * 回收站列表
     */
    @GetMapping("/trash")
    public R trash(@RequestParam(defaultValue = "1") Integer pageNum,
                   @RequestParam(defaultValue = "20") Integer pageSize) {
        IPage<Note> page = noteService.getDeletedNotes(pageNum, pageSize);
        return R.ok(page);
    }

    /**
     * 搜索笔记（全局搜索）
     */
    @GetMapping("/search")
    public R search(@RequestParam String keyword,
                    @RequestParam(defaultValue = "1") Integer pageNum,
                    @RequestParam(defaultValue = "20") Integer pageSize) {
        IPage<Note> page = noteService.getNotePage(pageNum, pageSize, null, keyword);
        return R.ok(page);
    }
}
