package com.example.diarysystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.diarysystem.entity.Diary;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface DiaryService extends IService<Diary> {
    List<Map<String, Object>> getMoodStatistics(Long userId);
}