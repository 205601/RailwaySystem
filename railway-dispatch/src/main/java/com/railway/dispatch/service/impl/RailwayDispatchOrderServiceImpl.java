package com.railway.dispatch.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.railway.dispatch.domain.RailwayDispatchOrder;
import com.railway.dispatch.mapper.RailwayDispatchOrderMapper;
import com.railway.dispatch.service.RailwayDispatchOrderService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class RailwayDispatchOrderServiceImpl extends ServiceImpl<RailwayDispatchOrderMapper, RailwayDispatchOrder> implements RailwayDispatchOrderService {

    @Override
    public List<RailwayDispatchOrder> selectOrderList(RailwayDispatchOrder order) {
        LambdaQueryWrapper<RailwayDispatchOrder> queryWrapper = new LambdaQueryWrapper<>();
        if (order != null) {
            if (StringUtils.hasText(order.getOrderNo())) {
                queryWrapper.eq(RailwayDispatchOrder::getOrderNo, order.getOrderNo());
            }
            if (StringUtils.hasText(order.getTitle())) {
                queryWrapper.like(RailwayDispatchOrder::getTitle, order.getTitle());
            }
            if (order.getType() != null) {
                queryWrapper.eq(RailwayDispatchOrder::getType, order.getType());
            }
            if (order.getStatus() != null) {
                queryWrapper.eq(RailwayDispatchOrder::getStatus, order.getStatus());
            }
        }
        return list(queryWrapper);
    }
}
