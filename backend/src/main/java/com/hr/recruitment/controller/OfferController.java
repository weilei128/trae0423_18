package com.hr.recruitment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hr.recruitment.common.PageResult;
import com.hr.recruitment.common.Result;
import com.hr.recruitment.entity.Offer;
import com.hr.recruitment.service.OfferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/offer")
public class OfferController {

    @Autowired
    private OfferService offerService;

    @GetMapping("/page")
    public Result<PageResult<Offer>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            Offer offer) {
        Page<Offer> page = new Page<>(current, size);
        Page<Offer> result = offerService.queryPage(page, offer);
        PageResult<Offer> pageResult = new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getSize(),
                result.getCurrent()
        );
        return Result.success(pageResult);
    }

    @GetMapping("/list")
    public Result<List<Offer>> list() {
        List<Offer> list = offerService.list();
        return Result.success(list);
    }

    @GetMapping("/interview/{interviewId}")
    public Result<List<Offer>> getByInterviewId(@PathVariable Long interviewId) {
        List<Offer> list = offerService.getByInterviewId(interviewId);
        return Result.success(list);
    }

    @GetMapping("/resume/{resumeId}")
    public Result<List<Offer>> getByResumeId(@PathVariable Long resumeId) {
        List<Offer> list = offerService.getByResumeId(resumeId);
        return Result.success(list);
    }

    @GetMapping("/position/{positionId}")
    public Result<List<Offer>> getByPositionId(@PathVariable Long positionId) {
        List<Offer> list = offerService.getByPositionId(positionId);
        return Result.success(list);
    }

    @GetMapping("/status/{status}")
    public Result<List<Offer>> getByStatus(@PathVariable String status) {
        List<Offer> list = offerService.getByStatus(status);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Offer> getById(@PathVariable Long id) {
        Offer offer = offerService.getById(id);
        return Result.success(offer);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = offerService.getOfferStats();
        return Result.success(stats);
    }

    @PostMapping
    public Result<Boolean> create(@RequestBody Offer offer) {
        boolean result = offerService.createOffer(offer);
        return result ? Result.success(result) : Result.error("创建失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Offer offer) {
        boolean result = offerService.updateById(offer);
        return result ? Result.success(result) : Result.error("更新失败");
    }

    @PutMapping("/send/{id}")
    public Result<Boolean> send(@PathVariable Long id) {
        boolean result = offerService.sendOffer(id);
        return result ? Result.success(result) : Result.error("发送失败");
    }

    @PutMapping("/accept/{id}")
    public Result<Boolean> accept(@PathVariable Long id) {
        boolean result = offerService.acceptOffer(id);
        return result ? Result.success(result) : Result.error("接受失败");
    }

    @PutMapping("/reject/{id}")
    public Result<Boolean> reject(@PathVariable Long id, @RequestParam(required = false) String reason) {
        if (reason == null) {
            reason = "";
        }
        boolean result = offerService.rejectOffer(id, reason);
        return result ? Result.success(result) : Result.error("拒绝失败");
    }

    @PutMapping("/archive/{id}")
    public Result<Boolean> archive(@PathVariable Long id) {
        boolean result = offerService.archiveOffer(id);
        return result ? Result.success(result) : Result.error("归档失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = offerService.removeById(id);
        return result ? Result.success(result) : Result.error("删除失败");
    }
}
