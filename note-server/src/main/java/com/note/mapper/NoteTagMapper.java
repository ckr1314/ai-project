package com.note.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NoteTagMapper extends BaseMapper<com.note.entity.NoteTag> {

    @Insert("<script>" +
            "INSERT INTO note_tag (note_id, tag_id) VALUES " +
            "<foreach collection='tagIds' item='tagId' separator=','>" +
            "(#{noteId}, #{tagId})" +
            "</foreach>" +
            "</script>")
    int insertBatch(@Param("noteId") Long noteId, @Param("tagIds") List<Long> tagIds);

    @Delete("DELETE FROM note_tag WHERE note_id = #{noteId}")
    int deleteByNoteId(@Param("noteId") Long noteId);
}
