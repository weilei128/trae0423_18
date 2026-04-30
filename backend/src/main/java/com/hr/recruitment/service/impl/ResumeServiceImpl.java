package com.hr.recruitment.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hr.recruitment.entity.Resume;
import com.hr.recruitment.mapper.ResumeMapper;
import com.hr.recruitment.service.ResumeService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class ResumeServiceImpl extends ServiceImpl<ResumeMapper, Resume> implements ResumeService {

    @Override
    public Page<Resume> queryPage(Page<Resume> page, Resume resume) {
        LambdaQueryWrapper<Resume> wrapper = new LambdaQueryWrapper<>();
        if (resume.getPositionId() != null) {
            wrapper.eq(Resume::getPositionId, resume.getPositionId());
        }
        if (StrUtil.isNotBlank(resume.getName())) {
            wrapper.like(Resume::getName, resume.getName());
        }
        if (StrUtil.isNotBlank(resume.getPhone())) {
            wrapper.eq(Resume::getPhone, resume.getPhone());
        }
        if (StrUtil.isNotBlank(resume.getStatus())) {
            wrapper.eq(Resume::getStatus, resume.getStatus());
        }
        if (StrUtil.isNotBlank(resume.getChannel())) {
            wrapper.eq(Resume::getChannel, resume.getChannel());
        }
        if (resume.getIsDuplicate() != null) {
            wrapper.eq(Resume::getIsDuplicate, resume.getIsDuplicate());
        }
        wrapper.orderByDesc(Resume::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public boolean submitResume(Resume resume) {
        resume.setStatus("SUBMITTED");
        resume.setIsDuplicate(0);
        List<Resume> duplicates = findDuplicates(resume);
        if (!duplicates.isEmpty()) {
            resume.setIsDuplicate(1);
            resume.setDuplicateResumeId(duplicates.get(0).getId());
        }
        if (resume.getBirthday() != null) {
            int age = LocalDate.now().getYear() - resume.getBirthday().getYear();
            resume.setAge(age);
        }
        return save(resume);
    }

    @Override
    public boolean checkDuplicate(Resume resume) {
        List<Resume> duplicates = findDuplicates(resume);
        return !duplicates.isEmpty();
    }

    @Override
    public List<Resume> findDuplicates(Resume resume) {
        LambdaQueryWrapper<Resume> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> {
            if (StrUtil.isNotBlank(resume.getPhone())) {
                w.eq(Resume::getPhone, resume.getPhone()).or();
            }
            if (StrUtil.isNotBlank(resume.getEmail())) {
                w.eq(Resume::getEmail, resume.getEmail()).or();
            }
            if (StrUtil.isNotBlank(resume.getIdCard())) {
                w.eq(Resume::getIdCard, resume.getIdCard());
            }
        });
        if (resume.getId() != null) {
            wrapper.ne(Resume::getId, resume.getId());
        }
        return list(wrapper);
    }

    @Override
    public boolean addTag(Long resumeId, String tag) {
        Resume resume = getById(resumeId);
        if (resume == null) {
            return false;
        }
        String currentTags = resume.getTags();
        Set<String> tagSet = new LinkedHashSet<>();
        if (StrUtil.isNotBlank(currentTags)) {
            tagSet.addAll(Arrays.asList(currentTags.split(",")));
        }
        tagSet.add(tag);
        resume.setTags(String.join(",", tagSet));
        return updateById(resume);
    }

    @Override
    public boolean removeTag(Long resumeId, String tag) {
        Resume resume = getById(resumeId);
        if (resume == null) {
            return false;
        }
        String currentTags = resume.getTags();
        if (StrUtil.isBlank(currentTags)) {
            return true;
        }
        Set<String> tagSet = new LinkedHashSet<>(Arrays.asList(currentTags.split(",")));
        tagSet.remove(tag);
        resume.setTags(tagSet.isEmpty() ? null : String.join(",", tagSet));
        return updateById(resume);
    }

    @Override
    public List<Resume> getByPositionId(Long positionId) {
        return list(new LambdaQueryWrapper<Resume>()
                .eq(Resume::getPositionId, positionId)
                .orderByDesc(Resume::getCreateTime));
    }

    @Override
    public List<Resume> getByStatus(String status) {
        return list(new LambdaQueryWrapper<Resume>()
                .eq(Resume::getStatus, status)
                .orderByDesc(Resume::getCreateTime));
    }

    @Override
    public boolean updateStatus(Long id, String status) {
        return update(new LambdaUpdateWrapper<Resume>()
                .eq(Resume::getId, id)
                .set(Resume::getStatus, status));
    }

    @Override
    public Map<String, Object> getResumeStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalCount = count();
        long submittedCount = count(new LambdaQueryWrapper<Resume>()
                .eq(Resume::getStatus, "SUBMITTED"));
        long screeningCount = count(new LambdaQueryWrapper<Resume>()
                .eq(Resume::getStatus, "SCREENING"));
        long interviewedCount = count(new LambdaQueryWrapper<Resume>()
                .eq(Resume::getStatus, "INTERVIEWED"));
        long offeredCount = count(new LambdaQueryWrapper<Resume>()
                .eq(Resume::getStatus, "OFFERED"));
        long hiredCount = count(new LambdaQueryWrapper<Resume>()
                .eq(Resume::getStatus, "HIRED"));
        long rejectedCount = count(new LambdaQueryWrapper<Resume>()
                .eq(Resume::getStatus, "REJECTED"));
        
        stats.put("totalCount", totalCount);
        stats.put("submittedCount", submittedCount);
        stats.put("screeningCount", screeningCount);
        stats.put("interviewedCount", interviewedCount);
        stats.put("offeredCount", offeredCount);
        stats.put("hiredCount", hiredCount);
        stats.put("rejectedCount", rejectedCount);
        
        return stats;
    }

    @Override
    public List<Resume> search(String keyword) {
        if (StrUtil.isBlank(keyword)) {
            return list();
        }
        return list(new LambdaQueryWrapper<Resume>()
                .like(Resume::getName, keyword)
                .or().like(Resume::getPhone, keyword)
                .or().like(Resume::getEmail, keyword)
                .or().like(Resume::getSchool, keyword)
                .or().like(Resume::getMajor, keyword)
                .or().like(Resume::getCurrentCompany, keyword)
                .or().like(Resume::getTags, keyword)
                .orderByDesc(Resume::getCreateTime));
    }
}
