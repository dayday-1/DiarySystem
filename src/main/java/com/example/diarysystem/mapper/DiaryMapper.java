package com.example.diarysystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.diarysystem.entity.Diary;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DiaryMapper extends BaseMapper<Diary> {
}