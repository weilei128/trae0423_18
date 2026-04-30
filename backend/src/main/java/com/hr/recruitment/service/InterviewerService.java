package com.hr.recruitment.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hr.recruitment.entity.Interviewer;

import java.util.List;

public interface InterviewerService extends IService<Interviewer> {

    List<Interviewer> getAvailable();

    List<Interviewer> getByDeptId(Long deptId);

    List<Interviewer> getByInterviewType(String interviewType);

    boolean checkNameUnique(Interviewer interviewer);

    boolean incrementInterviewCount(Long id);
}
