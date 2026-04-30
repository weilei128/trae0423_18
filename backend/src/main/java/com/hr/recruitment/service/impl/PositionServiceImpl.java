package com.hr.recruitment.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hr.recruitment.entity.Position;
import com.hr.recruitment.mapper.PositionMapper;
import com.hr.recruitment.service.PositionService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PositionServiceImpl extends ServiceImpl<PositionMapper, Position> implements PositionService {

    @Override
    public Page<Position> queryPage(Page<Position> page, Position position) {
        LambdaQueryWrapper<Position> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(position.getPositionName())) {
            wrapper.like(Position::getPositionName, position.getPositionName());
        }
        if (StrUtil.isNotBlank(position.getPositionCode())) {
            wrapper.eq(Position::getPositionCode, position.getPositionCode());
        }
        if (position.getDeptId() != null) {
            wrapper.eq(Position::getDeptId, position.getDeptId());
        }
        if (StrUtil.isNotBlank(position.getStatus())) {
            wrapper.eq(Position::getStatus, position.getStatus());
        }
        if (StrUtil.isNotBlank(position.getJobType())) {
            wrapper.eq(Position::getJobType, position.getJobType());
        }
        wrapper.orderByDesc(Position::getPriority)
                .orderByDesc(Position::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public boolean publishPosition(Position position) {
        position.setStatus("ACTIVE");
        position.setFilledCount(0);
        return save(position);
    }

    @Override
    public boolean editPosition(Position position) {
        return updateById(position);
    }

    @Override
    public boolean closePosition(Long id) {
        return update(new LambdaUpdateWrapper<Position>()
                .eq(Position::getId, id)
                .set(Position::getStatus, "CLOSED"));
    }

    @Override
    public boolean reopenPosition(Long id) {
        return update(new LambdaUpdateWrapper<Position>()
                .eq(Position::getId, id)
                .set(Position::getStatus, "ACTIVE"));
    }

    @Override
    public List<Position> getActivePositions() {
        return list(new LambdaQueryWrapper<Position>()
                .eq(Position::getStatus, "ACTIVE")
                .orderByDesc(Position::getPriority)
                .orderByDesc(Position::getCreateTime));
    }

    @Override
    public List<Position> getByDeptId(Long deptId) {
        return list(new LambdaQueryWrapper<Position>()
                .eq(Position::getDeptId, deptId)
                .orderByDesc(Position::getCreateTime));
    }

    @Override
    public boolean checkPositionCodeUnique(Position position) {
        Long positionId = position.getId() == null ? -1L : position.getId();
        Position info = getOne(new LambdaQueryWrapper<Position>()
                .eq(Position::getPositionCode, position.getPositionCode()));
        if (info != null && !info.getId().equals(positionId)) {
            return false;
        }
        return true;
    }

    @Override
    public Map<String, Object> getPositionStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalCount = count();
        long activeCount = count(new LambdaQueryWrapper<Position>()
                .eq(Position::getStatus, "ACTIVE"));
        long closedCount = count(new LambdaQueryWrapper<Position>()
                .eq(Position::getStatus, "CLOSED"));
        
        stats.put("totalCount", totalCount);
        stats.put("activeCount", activeCount);
        stats.put("closedCount", closedCount);
        
        return stats;
    }
}
