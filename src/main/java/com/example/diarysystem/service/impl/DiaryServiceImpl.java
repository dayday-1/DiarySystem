package com.example.diarysystem.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.diarysystem.entity.Diary;
import com.example.diarysystem.mapper.DiaryMapper;
import com.example.diarysystem.service.DiaryService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DiaryServiceImpl extends ServiceImpl<DiaryMapper, Diary> implements DiaryService {
    @Override
    public List<Map<String, Object>> getMoodStatistics(Long userId) {
        return baseMapper.countMoodByUserId(userId);
    }
}