package com.station.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.station.common.BusinessException;
import com.station.common.PageResult;
import com.station.dto.UserSaveRequest;
import com.station.entity.SysUser;
import com.station.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class UserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private OperationLogService operationLogService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public PageResult<SysUser> page(String keyword, String role, long current, long size) {
        Page<SysUser> page = new Page<SysUser>(current, size);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .orderByDesc(SysUser::getCreateTime);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getRealName, keyword)
                    .or().like(SysUser::getPhone, keyword));
        }
        if (StringUtils.hasText(role)) {
            wrapper.eq(SysUser::getRole, role);
        }
        IPage<SysUser> result = sysUserMapper.selectPage(page, wrapper);
        result.getRecords().forEach(u -> u.setPassword(null));
        return new PageResult<SysUser>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public void save(UserSaveRequest request, Long operatorId, String operatorName, String ip) {
        if (request.getId() == null) {
            Long count = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getUsername, request.getUsername()));
            if (count != null && count > 0) {
                throw new BusinessException("用户名已存在");
            }
            if (!StringUtils.hasText(request.getPassword())) {
                throw new BusinessException("请设置初始密码");
            }
            SysUser user = new SysUser();
            copyUserFields(user, request);
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            sysUserMapper.insert(user);
            operationLogService.saveLog(operatorId, operatorName, "用户管理", "新增用户",
                    "新增用户 " + request.getUsername(), ip);
        } else {
            SysUser exist = sysUserMapper.selectById(request.getId());
            if (exist == null) {
                throw new BusinessException("用户不存在");
            }
            SysUser duplicate = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getUsername, request.getUsername())
                    .ne(SysUser::getId, request.getId()));
            if (duplicate != null) {
                throw new BusinessException("用户名已存在");
            }
            SysUser user = new SysUser();
            user.setId(request.getId());
            copyUserFields(user, request);
            if (StringUtils.hasText(request.getPassword())) {
                user.setPassword(passwordEncoder.encode(request.getPassword()));
            }
            sysUserMapper.updateById(user);
            operationLogService.saveLog(operatorId, operatorName, "用户管理", "编辑用户",
                    "编辑用户 " + request.getUsername(), ip);
        }
    }

    public void updateStatus(Long id, Integer status, Long operatorId, String operatorName, String ip) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        SysUser update = new SysUser();
        update.setId(id);
        update.setStatus(status);
        sysUserMapper.updateById(update);
        operationLogService.saveLog(operatorId, operatorName, "用户管理", "更新状态",
                "用户 " + user.getUsername() + " 状态变更为 " + (status == 1 ? "正常" : "禁用"), ip);
    }

    public void delete(Long id, Long operatorId, String operatorName, String ip) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if ("admin".equals(user.getUsername())) {
            throw new BusinessException("系统管理员不可删除");
        }
        sysUserMapper.deleteById(id);
        operationLogService.saveLog(operatorId, operatorName, "用户管理", "删除用户",
                "删除用户 " + user.getUsername(), ip);
    }

    private void copyUserFields(SysUser user, UserSaveRequest request) {
        user.setUsername(request.getUsername());
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setRole(request.getRole());
        user.setStatus(request.getStatus());
    }
}
