package com.railway.system.controller;

import com.railway.common.core.domain.Result;
import com.railway.system.mapper.RailwaySystemManageMapper;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system")
@RequiredArgsConstructor
public class SystemManageController {

    private final RailwaySystemManageMapper systemManageMapper;

    @GetMapping("/role/list")
    public Result<List<Map<String, Object>>> roleList() {
        return Result.ok(systemManageMapper.roleList());
    }

    @PostMapping("/role")
    public Result<Object> createRole(@RequestBody Map<String, Object> body) {
        String roleName = str(body.get("roleName"));
        String roleCode = str(body.get("roleCode"));
        if (isBlank(roleName) || isBlank(roleCode)) {
            return Result.fail("角色名称和编码不能为空");
        }
        if (systemManageMapper.countRoleCodeDuplicate(roleCode, null) > 0) {
            return Result.fail("角色编码已存在");
        }
        int rows = systemManageMapper.insertRole(roleName, roleCode, intOrDefault(body.get("dataScope"), 1), intOrDefault(body.get("status"), 1), "admin");
        return Result.ok(Map.of("success", rows > 0));
    }

    @PutMapping("/role")
    public Result<Object> updateRole(@RequestBody Map<String, Object> body) {
        Long roleId = longValue(body.get("roleId"));
        String roleName = str(body.get("roleName"));
        String roleCode = str(body.get("roleCode"));
        if (roleId == null || roleId <= 0) {
            return Result.fail("角色ID不能为空");
        }
        if (isBlank(roleName) || isBlank(roleCode)) {
            return Result.fail("角色名称和编码不能为空");
        }
        if (systemManageMapper.countRoleCodeDuplicate(roleCode, roleId) > 0) {
            return Result.fail("角色编码已存在");
        }
        int rows = systemManageMapper.updateRole(roleId, roleName, roleCode, intOrDefault(body.get("dataScope"), 1), intOrDefault(body.get("status"), 1), "admin");
        return Result.ok(Map.of("success", rows > 0));
    }

    @PutMapping("/role/{roleId}/status/{status}")
    public Result<Object> updateRoleStatus(@PathVariable Long roleId, @PathVariable Integer status) {
        int rows = systemManageMapper.updateRoleStatus(roleId, status, "admin");
        return Result.ok(Map.of("success", rows > 0));
    }

    @PostMapping("/role/delete/{roleId}")
    public Result<Object> deleteRole(@PathVariable Long roleId) {
        if (systemManageMapper.countRoleUsers(roleId) > 0) {
            return Result.fail("该角色已关联用户，无法删除");
        }
        int rows = systemManageMapper.deleteRole(roleId);
        return Result.ok(Map.of("success", rows > 0));
    }

    @GetMapping("/dept/tree")
    public Result<List<Map<String, Object>>> deptTree() {
        return Result.ok(systemManageMapper.deptTree());
    }

    @PostMapping("/dept")
    public Result<Object> createDept(@RequestBody Map<String, Object> body) {
        String deptName = str(body.get("deptName"));
        if (isBlank(deptName)) {
            return Result.fail("部门名称不能为空");
        }
        int rows = systemManageMapper.insertDept(deptName, longOrDefault(body.get("parentId"), 0L), intOrDefault(body.get("orderNum"), 0),
                str(body.get("leader")), str(body.get("phone")), str(body.get("email")), intOrDefault(body.get("status"), 1), "admin");
        return Result.ok(Map.of("success", rows > 0));
    }

    @PutMapping("/dept")
    public Result<Object> updateDept(@RequestBody Map<String, Object> body) {
        Long deptId = longValue(body.get("deptId"));
        String deptName = str(body.get("deptName"));
        if (deptId == null || deptId <= 0) {
            return Result.fail("部门ID不能为空");
        }
        if (isBlank(deptName)) {
            return Result.fail("部门名称不能为空");
        }
        int rows = systemManageMapper.updateDept(deptId, deptName, longOrDefault(body.get("parentId"), 0L), intOrDefault(body.get("orderNum"), 0),
                str(body.get("leader")), str(body.get("phone")), str(body.get("email")), intOrDefault(body.get("status"), 1), "admin");
        return Result.ok(Map.of("success", rows > 0));
    }

    @PutMapping("/dept/{deptId}/status/{status}")
    public Result<Object> updateDeptStatus(@PathVariable Long deptId, @PathVariable Integer status) {
        int rows = systemManageMapper.updateDeptStatus(deptId, status, "admin");
        return Result.ok(Map.of("success", rows > 0));
    }

    @PostMapping("/dept/delete/{deptId}")
    public Result<Object> deleteDept(@PathVariable Long deptId) {
        if (systemManageMapper.countChildDept(deptId) > 0) {
            return Result.fail("该部门存在下级部门，无法删除");
        }
        if (systemManageMapper.countDeptUsers(deptId) > 0) {
            return Result.fail("该部门已关联用户，无法删除");
        }
        int rows = systemManageMapper.deleteDept(deptId);
        return Result.ok(Map.of("success", rows > 0));
    }

    @GetMapping("/log/login")
    public Result<List<Map<String, Object>>> loginLogs() {
        return Result.ok(systemManageMapper.loginLogs());
    }

    @GetMapping("/log/operation")
    public Result<List<Map<String, Object>>> operationLogs() {
        return Result.ok(systemManageMapper.operationLogs());
    }

    @GetMapping("/monitor/online")
    public Result<List<Map<String, Object>>> onlineUsers() {
        return Result.ok(systemManageMapper.onlineUsers());
    }

    @PostMapping("/monitor/online/kick/{id}")
    public Result<Integer> kickOnlineUser(@PathVariable Long id) {
        return Result.ok(systemManageMapper.kickOnlineUser(id));
    }

    @GetMapping("/monitor/metric/latest")
    public Result<Map<String, Object>> latestMetric() {
        Map<String, Object> latest = systemManageMapper.latestMetric();
        if (latest == null) {
            latest = Map.of("cpuUsage", 0, "memoryUsage", 0, "diskUsage", 0, "jvmUsage", 0);
        }
        return Result.ok(latest);
    }

    @GetMapping("/param/list")
    public Result<List<Map<String, Object>>> paramList() {
        return Result.ok(systemManageMapper.paramList());
    }

    @GetMapping("/database/stats")
    public Result<List<Map<String, Object>>> databaseStats() {
        return Result.ok(systemManageMapper.databaseStats());
    }

    @PostMapping("/log/login/clean")
    public Result<Integer> cleanLoginLogs() {
        return Result.ok(systemManageMapper.cleanLoginLogs());
    }

    @PostMapping("/log/operation/clean")
    public Result<Integer> cleanOperationLogs() {
        return Result.ok(systemManageMapper.cleanOperationLogs());
    }

    private String str(Object value) {
        return value == null ? null : String.valueOf(value).trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private Long longValue(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private Long longOrDefault(Object value, Long defaultValue) {
        Long parsed = longValue(value);
        return parsed == null ? defaultValue : parsed;
    }

    private Integer intOrDefault(Object value, Integer defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }
}
