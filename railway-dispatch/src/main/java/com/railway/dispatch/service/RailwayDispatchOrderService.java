package com.railway.dispatch.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.railway.dispatch.domain.RailwayDispatchOrder;
import java.util.List;

public interface RailwayDispatchOrderService extends IService<RailwayDispatchOrder> {
    List<RailwayDispatchOrder> selectOrderList(RailwayDispatchOrder order);
}
