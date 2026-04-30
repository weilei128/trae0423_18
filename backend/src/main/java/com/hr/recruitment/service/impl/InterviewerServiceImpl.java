package com.hr.recruitment.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hr.recruitment.entity.Interviewer;
import com.hr.recruitment.mapper.InterviewerMapper;
import com.hr.recruitment.service.InterviewerService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InterviewerServiceImpl extends ServiceImpl<InterviewerMapper, Interviewer> implements InterviewerService {

    @Override
    public List<Interviewer> getAvailable() {
        return list(new LambdaQueryWrapper<Interviewer>()
                .eq(Interviewer::getAvailable, 1)
                .eq(Interviewer::getStatus, "ACTIVE")
                .orderByAsc(Interviewer::getInterviewCount));
    }

    @Override
    public List<Interviewer> getByDeptId(Long deptId) {
        return list(new LambdaQueryWrapper<Interviewer>()
                .eq(Interviewer::getDeptId, deptId)
                .orderByAsc(Interviewer::getName));
    }

    @Override
    public List<Interviewer> getByInterviewType(String interviewType) {
        return list(new LambdaQueryWrapper<Interviewer>()
                .like(Interviewer::getInterviewTypes, interviewType)
                .eq(Interviewer::getAvailable, 1)
                .orderByAsc(Interviewer::getInterviewCount));
    }

    @Override
    public boolean checkNameUnique(Interviewer interviewer) {
        Long id = interviewer.getId() == null ? -1L : interviewer.getId();
        Interviewer info = getOne(new LambdaQueryWrapper<Interviewer>()
                .eq(Interviewer::getName, interviewer.getName())
                .eq(Interviewer::getPhone, interviewer.getPhone()));
        if (info != null && !info.getId().equals(id)) {
            return false;
        }
        return true;
    }

    @Override
    public boolean incrementInterviewCount(Long id) {
        Interviewer interviewer = getById(id);
        if (interviewer == null) {
            return false;
        }
        int count = interviewer.getInterviewCount() == null ? 0 : interviewer.getInterviewCount();
        return update(new LambdaUpdateWrapper<Interviewer>()
                .eq(Interviewer::getId, id)
                .set(Interviewer::getInterviewCount, count + 1));
    }
}
