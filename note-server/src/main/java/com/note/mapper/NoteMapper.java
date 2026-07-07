package com.note.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.note.entity.Note;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface NoteMapper extends BaseMapper<Note> {

    @Select("<script>" +
            "SELECT n.*, nb.name AS notebook_name FROM note n " +
            "LEFT JOIN notebook nb ON n.notebook_id = nb.id " +
            "WHERE n.is_deleted = 0 " +
            "<if test='notebookId != null'> AND n.notebook_id = #{notebookId} </if>" +
            "<if test='keyword != null and keyword != \"\"'> AND (n.title LIKE CONCAT('%',#{keyword},'%') OR n.plain_text LIKE CONCAT('%',#{keyword},'%')) </if>" +
            "ORDER BY n.is_pinned DESC, n.updated_at DESC" +
            "</script>")
    IPage<Note> selectNotePage(Page<Note> page, @Param("notebookId") Long notebookId, @Param("keyword") String keyword);

    @Select("<script>" +
            "SELECT DISTINCT n.*, nb.name AS notebook_name FROM note n " +
            "LEFT JOIN notebook nb ON n.notebook_id = nb.id " +
            "INNER JOIN note_tag nt ON n.id = nt.note_id " +
            "WHERE n.is_deleted = 0 AND nt.tag_id = #{tagId} " +
            "<if test='keyword != null and keyword != \"\"'> AND (n.title LIKE CONCAT('%',#{keyword},'%') OR n.plain_text LIKE CONCAT('%',#{keyword},'%')) </if>" +
            "ORDER BY n.is_pinned DESC, n.updated_at DESC" +
            "</script>")
    IPage<Note> selectNotesByTag(Page<Note> page, @Param("tagId") Long tagId, @Param("keyword") String keyword);

    @Select("SELECT n.*, nb.name AS notebook_name FROM note n " +
            "LEFT JOIN notebook nb ON n.notebook_id = nb.id " +
            "WHERE n.is_deleted = 1 " +
            "ORDER BY n.deleted_at DESC")
    IPage<Note> selectDeletedNotes(Page<Note> page);

    @Update("UPDATE note SET is_deleted = 1, deleted_at = NOW() WHERE id = #{id}")
    int softDeleteById(@Param("id") Long id);

    @Update("UPDATE note SET is_deleted = 0, deleted_at = NULL WHERE id = #{id}")
    int restoreById(@Param("id") Long id);

    @Update("UPDATE note SET is_pinned = CASE WHEN is_pinned = 1 THEN 0 ELSE 1 END WHERE id = #{id}")
    int togglePin(@Param("id") Long id);

    @Select("SELECT n.*, nb.name AS notebook_name FROM note n " +
            "LEFT JOIN notebook nb ON n.notebook_id = nb.id " +
            "WHERE n.id = #{id}")
    Note selectNoteDetail(@Param("id") Long id);

    @Select("SELECT n.*, nb.name AS notebook_name FROM note n " +
            "LEFT JOIN notebook nb ON n.notebook_id = nb.id " +
            "WHERE n.is_deleted = 0 " +
            "ORDER BY n.is_pinned DESC, n.updated_at DESC " +
            "LIMIT #{limit}")
    List<Note> selectRecentNotes(@Param("limit") int limit);
}
