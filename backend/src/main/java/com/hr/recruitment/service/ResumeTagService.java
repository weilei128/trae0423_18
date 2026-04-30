package com.hr.recruitment.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hr.recruitment.entity.ResumeTag;

import java.util.List;

public interface ResumeTagService extends IService<ResumeTag> {

    List<ResumeTag> getAll();

    List<ResumeTag> getByCategory(String category);

    boolean checkTagNameUnique(ResumeTag tag);

    boolean incrementUsage(Long id);

    boolean decrementUsage(Long id);
}
