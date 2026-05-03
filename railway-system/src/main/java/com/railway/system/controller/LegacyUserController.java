package com.railway.system.controller;

import com.railway.common.core.domain.Result;
import com.railway.common.exception.BusinessException;
import com.railway.system.domain.RailwayUser;
import com.railway.system.service.RailwayUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/his01/user")
@RequiredArgsConstructor
public class LegacyUserController {
    private final RailwayUserService userService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/register")
    public Result<Void> register(@RequestParam("account") String account, @RequestParam("pwd") String pwd) {
        if (userService.findByUsername(account) != null) {
            throw new BusinessException("用户名已存在");
        }
        RailwayUser user = new RailwayUser();
        user.setUsername(account);
        user.setNickname(account);
        user.setPassword(passwordEncoder.encode(pwd));
        user.setStatus(1);
        userService.save(user);
        return Result.ok();
    }
}
