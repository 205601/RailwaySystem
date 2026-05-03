package com.railway.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.railway.system.domain.RailwayUser;

public interface RailwayUserService extends IService<RailwayUser> {
    RailwayUser findByUsername(String username);
}
