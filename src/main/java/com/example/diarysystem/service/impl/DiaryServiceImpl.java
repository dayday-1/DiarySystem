package com.example.diarysystem.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.diarysystem.entity.Diary;
import com.example.diarysystem.mapper.DiaryMapper;
import com.example.diarysystem.service.DiaryService;
import org.springframework.stereotype.Service;

@Service
public class DiaryServiceImpl extends ServiceImpl<DiaryMapper, Diary> implements DiaryService {
}