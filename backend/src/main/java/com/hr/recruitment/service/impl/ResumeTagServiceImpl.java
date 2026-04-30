package com.hr.recruitment.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hr.recruitment.entity.ResumeTag;
import com.hr.recruitment.mapper.ResumeTagMapper;
import com.hr.recruitment.service.ResumeTagService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ResumeTagServiceImpl extends ServiceImpl<ResumeTagMapper, ResumeTag> implements ResumeTagService {

    @Override
    public List<ResumeTag> getAll() {
        return list(new LambdaQueryWrapper<ResumeTag>()
                .orderByAsc(ResumeTag::getSortOrder)
                .orderByAsc(ResumeTag::getCreateTime));
    }

    @Override
    public List<ResumeTag> getByCategory(String category) {
        return list(new LambdaQueryWrapper<ResumeTag>()
                .eq(ResumeTag::getCategory, category)
                .orderByAsc(ResumeTag::getSortOrder));
    }

    @Override
    public boolean checkTagNameUnique(ResumeTag tag) {
        Long tagId = tag.getId() == null ? -1L : tag.getId();
        ResumeTag info = getOne(new LambdaQueryWrapper<ResumeTag>()
                .eq(ResumeTag::getTagName, tag.getTagName()));
        if (info != null && !info.getId().equals(tagId)) {
            return false;
        }
        return true;
    }

    @Override
    public boolean incrementUsage(Long id) {
        ResumeTag tag = getById(id);
        if (tag == null) {
            return false;
        }
        int count = tag.getUsageCount() == null ? 0 : tag.getUsageCount();
        return update(new LambdaUpdateWrapper<ResumeTag>()
                .eq(ResumeTag::getId, id)
                .set(ResumeTag::getUsageCount, count + 1));
    }

    @Override
    public boolean decrementUsage(Long id) {
        ResumeTag tag = getById(id);
        if (tag == null || tag.getUsageCount() == null || tag.getUsageCount() <= 0) {
            return true;
        }
        return update(new LambdaUpdateWrapper<ResumeTag>()
                .eq(ResumeTag::getId, id)
                .set(ResumeTag::getUsageCount, tag.getUsageCount() - 1));
    }
}
