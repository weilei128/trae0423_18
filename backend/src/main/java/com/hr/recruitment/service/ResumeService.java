package com.hr.recruitment.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hr.recruitment.entity.Resume;

import java.util.List;
import java.util.Map;

public interface ResumeService extends IService<Resume> {

    Page<Resume> queryPage(Page<Resume> page, Resume resume);

    boolean submitResume(Resume resume);

    boolean checkDuplicate(Resume resume);

    List<Resume> findDuplicates(Resume resume);

    boolean addTag(Long resumeId, String tag);

    boolean removeTag(Long resumeId, String tag);

    List<Resume> getByPositionId(Long positionId);

    List<Resume> getByStatus(String status);

    boolean updateStatus(Long id, String status);

    Map<String, Object> getResumeStats();

    List<Resume> search(String keyword);
}
