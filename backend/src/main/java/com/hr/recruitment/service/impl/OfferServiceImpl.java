package com.hr.recruitment.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hr.recruitment.entity.Offer;
import com.hr.recruitment.mapper.OfferMapper;
import com.hr.recruitment.service.OfferService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OfferServiceImpl extends ServiceImpl<OfferMapper, Offer> implements OfferService {

    @Override
    public Page<Offer> queryPage(Page<Offer> page, Offer offer) {
        LambdaQueryWrapper<Offer> wrapper = new LambdaQueryWrapper<>();
        if (offer.getInterviewId() != null) {
            wrapper.eq(Offer::getInterviewId, offer.getInterviewId());
        }
        if (offer.getResumeId() != null) {
            wrapper.eq(Offer::getResumeId, offer.getResumeId());
        }
        if (offer.getPositionId() != null) {
            wrapper.eq(Offer::getPositionId, offer.getPositionId());
        }
        if (StrUtil.isNotBlank(offer.getCandidateName())) {
            wrapper.like(Offer::getCandidateName, offer.getCandidateName());
        }
        if (StrUtil.isNotBlank(offer.getPhone())) {
            wrapper.eq(Offer::getPhone, offer.getPhone());
        }
        if (StrUtil.isNotBlank(offer.getStatus())) {
            wrapper.eq(Offer::getStatus, offer.getStatus());
        }
        if (StrUtil.isNotBlank(offer.getCandidateResponse())) {
            wrapper.eq(Offer::getCandidateResponse, offer.getCandidateResponse());
        }
        wrapper.orderByDesc(Offer::getOfferDate)
                .orderByDesc(Offer::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public boolean createOffer(Offer offer) {
        offer.setStatus("DRAFT");
        if (offer.getOfferDate() == null) {
            offer.setOfferDate(LocalDate.now());
        }
        return save(offer);
    }

    @Override
    public boolean sendOffer(Long id) {
        return update(new LambdaUpdateWrapper<Offer>()
                .eq(Offer::getId, id)
                .set(Offer::getStatus, "SENT")
                .set(Offer::getSendDate, LocalDate.now()));
    }

    @Override
    public boolean acceptOffer(Long id) {
        return update(new LambdaUpdateWrapper<Offer>()
                .eq(Offer::getId, id)
                .set(Offer::getCandidateResponse, "ACCEPTED")
                .set(Offer::getResponseDate, LocalDate.now())
                .set(Offer::getStatus, "ACCEPTED"));
    }

    @Override
    public boolean rejectOffer(Long id, String reason) {
        return update(new LambdaUpdateWrapper<Offer>()
                .eq(Offer::getId, id)
                .set(Offer::getCandidateResponse, "REJECTED")
                .set(Offer::getRejectReason, reason)
                .set(Offer::getResponseDate, LocalDate.now())
                .set(Offer::getStatus, "REJECTED"));
    }

    @Override
    public boolean archiveOffer(Long id) {
        return update(new LambdaUpdateWrapper<Offer>()
                .eq(Offer::getId, id)
                .set(Offer::getStatus, "ARCHIVED")
                .set(Offer::getArchiveDate, LocalDate.now()));
    }

    @Override
    public List<Offer> getByInterviewId(Long interviewId) {
        return list(new LambdaQueryWrapper<Offer>()
                .eq(Offer::getInterviewId, interviewId)
                .orderByDesc(Offer::getCreateTime));
    }

    @Override
    public List<Offer> getByResumeId(Long resumeId) {
        return list(new LambdaQueryWrapper<Offer>()
                .eq(Offer::getResumeId, resumeId)
                .orderByDesc(Offer::getOfferDate));
    }

    @Override
    public List<Offer> getByPositionId(Long positionId) {
        return list(new LambdaQueryWrapper<Offer>()
                .eq(Offer::getPositionId, positionId)
                .orderByDesc(Offer::getOfferDate));
    }

    @Override
    public List<Offer> getByStatus(String status) {
        return list(new LambdaQueryWrapper<Offer>()
                .eq(Offer::getStatus, status)
                .orderByDesc(Offer::getOfferDate));
    }

    @Override
    public Map<String, Object> getOfferStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalCount = count();
        long draftCount = count(new LambdaQueryWrapper<Offer>()
                .eq(Offer::getStatus, "DRAFT"));
        long sentCount = count(new LambdaQueryWrapper<Offer>()
                .eq(Offer::getStatus, "SENT"));
        long acceptedCount = count(new LambdaQueryWrapper<Offer>()
                .eq(Offer::getStatus, "ACCEPTED"));
        long rejectedCount = count(new LambdaQueryWrapper<Offer>()
                .eq(Offer::getStatus, "REJECTED"));
        long archivedCount = count(new LambdaQueryWrapper<Offer>()
                .eq(Offer::getStatus, "ARCHIVED"));
        
        stats.put("totalCount", totalCount);
        stats.put("draftCount", draftCount);
        stats.put("sentCount", sentCount);
        stats.put("acceptedCount", acceptedCount);
        stats.put("rejectedCount", rejectedCount);
        stats.put("archivedCount", archivedCount);
        
        return stats;
    }
}
