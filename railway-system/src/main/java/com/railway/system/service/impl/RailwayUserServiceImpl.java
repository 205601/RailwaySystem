package com.railway.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.railway.system.domain.RailwayUser;
import com.railway.system.mapper.RailwayUserMapper;
import com.railway.system.service.RailwayUserService;
import org.springframework.stereotype.Service;

@Service
public class RailwayUserServiceImpl extends ServiceImpl<RailwayUserMapper, RailwayUser> implements RailwayUserService {
    @Override
    public RailwayUser findByUsername(String username) {
        return getOne(new LambdaQueryWrapper<RailwayUser>().eq(RailwayUser::getUsername, username), false);
    }
}
