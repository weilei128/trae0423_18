package com.hr.recruitment.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hr.recruitment.entity.Position;

import java.util.List;
import java.util.Map;

public interface PositionService extends IService<Position> {

    Page<Position> queryPage(Page<Position> page, Position position);

    boolean publishPosition(Position position);

    boolean editPosition(Position position);

    boolean closePosition(Long id);

    boolean reopenPosition(Long id);

    List<Position> getActivePositions();

    List<Position> getByDeptId(Long deptId);

    boolean checkPositionCodeUnique(Position position);

    Map<String, Object> getPositionStats();
}
