package com.winter.controller;


import com.github.pagehelper.PageInfo;
import com.winter.annotation.Log;
import com.winter.exception.BadRequestException;
import com.winter.mapperVO.RoleQuery;
import com.winter.pojo.ResponseResult;
import com.winter.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

//import static org.hibernate.id.IdentifierGenerator.ENTITY_NAME;

@RestController
@RequiredArgsConstructor
@RequestMapping("/roles")
public class RoleController {

    private final RoleService roleService;

    //查询角色
    @GetMapping("/roles")
    public ResponseResult<?> getRoles(
            @RequestParam(required = false) String name, @RequestParam(required = false) Integer enabled,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime, int pageNum, int pageSize) {

        try {
            PageInfo<RoleQuery> rolesWithUsers = roleService.getRolesWithUsers(name, enabled, startTime, endTime, pageNum, pageSize);

            return ResponseResult.success(rolesWithUsers);

        } catch (
                Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }

    @Log("新增角色")
    @PostMapping
    public ResponseResult<?> create(@RequestBody RoleQuery role) {
        if (role.getRoleId() != null) {
            throw new BadRequestException("A new  ENTITY_NAME cannot already have an ID");
        }

        try {
            role.setCreateTime(new Date());
            int result = roleService.create(role);
            if (result > 0) {
                return ResponseResult.success("角色新增成功");
            } else {
                return ResponseResult.fail("角色新增失败");
            }
        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }

    @Log("修改角色")
    @PutMapping
    public ResponseResult<?> update(@RequestBody RoleQuery resources) {
        List<Long> idList = new ArrayList<>();
        idList.add(resources.getRoleId());
        List<Long> roleids = roleService.verification(idList);
        if (roleids != null && roleids.size() > 0) {
            return ResponseResult.fail("所选角色存在用户关联，请解除关联再试！");
        }
        try {
            int result = roleService.update(resources);
            if (result > 0) {
                return ResponseResult.success("角色修改成功");
            } else {
                return ResponseResult.fail("角色修改失败");
            }
        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }

    @Log("删除角色")
    @DeleteMapping
    public ResponseResult<?> delete(@RequestBody List<Long> ids) {

        try {
            // 验证是否被用户关联
            List<Long> roleids = roleService.verification(ids);
            if (roleids != null && roleids.size() > 0) {
                return ResponseResult.fail("所选角色存在用户关联，请解除关联再试！");
            }
            roleService.delete(ids);
            return ResponseResult.success("删除角色成功");
        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }

}

