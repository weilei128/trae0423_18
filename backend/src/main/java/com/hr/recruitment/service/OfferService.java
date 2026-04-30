package com.hr.recruitment.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hr.recruitment.entity.Offer;

import java.util.List;
import java.util.Map;

public interface OfferService extends IService<Offer> {

    Page<Offer> queryPage(Page<Offer> page, Offer offer);

    boolean createOffer(Offer offer);

    boolean sendOffer(Long id);

    boolean acceptOffer(Long id);

    boolean rejectOffer(Long id, String reason);

    boolean archiveOffer(Long id);

    List<Offer> getByInterviewId(Long interviewId);

    List<Offer> getByResumeId(Long resumeId);

    List<Offer> getByPositionId(Long positionId);

    List<Offer> getByStatus(String status);

    Map<String, Object> getOfferStats();
}
