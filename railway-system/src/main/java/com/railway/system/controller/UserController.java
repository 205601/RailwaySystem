package com.railway.system.controller;

import com.railway.common.core.domain.Result;
import com.railway.system.domain.RailwayUser;
import com.railway.system.service.RailwayUserService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system/user")
@RequiredArgsConstructor
public class UserController {
    private final RailwayUserService userService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/list")
    public Result<List<RailwayUser>> list() {
        return Result.ok(userService.list());
    }

    @PostMapping
    public Result<Void> add(@RequestBody RailwayUser user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userService.save(user);
        return Result.ok();
    }

    @PutMapping
    public Result<Void> edit(@RequestBody RailwayUser user) {
        userService.updateById(user);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        userService.removeById(id);
        return Result.ok();
    }

    @PutMapping("/{id}/status/{status}")
    public Result<Void> setStatus(@PathVariable Long id, @PathVariable Integer status) {
        RailwayUser user = new RailwayUser();
        user.setUserId(id);
        user.setStatus(status);
        userService.updateById(user);
        return Result.ok();
    }

    @PutMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id) {
        RailwayUser user = new RailwayUser();
        user.setUserId(id);
        user.setPassword(passwordEncoder.encode("123456"));
        userService.updateById(user);
        return Result.ok();
    }
}
