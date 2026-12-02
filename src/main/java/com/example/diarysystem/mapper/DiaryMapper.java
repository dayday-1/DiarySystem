package com.example.diarysystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.diarysystem.entity.Diary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface DiaryMapper extends BaseMapper<Diary> {
    @Select("SELECT mood, COUNT(*) as count FROM diary_content WHERE user_id = #{userId} AND is_deleted = 0 GROUP BY mood")
    List<Map<String, Object>> countMoodByUserId(@Param("userId") Long userId); //ECharts 饼图
}