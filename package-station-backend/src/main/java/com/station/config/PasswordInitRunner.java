package com.station.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.station.entity.SysUser;
import com.station.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 确保测试账号密码可用（123456）
 */
@Component
public class PasswordInitRunner implements ApplicationRunner {

    @Autowired
    private SysUserMapper sysUserMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void run(ApplicationArguments args) {
        List<SysUser> users = sysUserMapper.selectList(new LambdaQueryWrapper<>());
        for (SysUser user : users) {
            if (user.getPassword() == null || !passwordEncoder.matches("123456", user.getPassword())) {
                SysUser update = new SysUser();
                update.setId(user.getId());
                update.setPassword(passwordEncoder.encode("123456"));
                sysUserMapper.updateById(update);
            }
        }
    }
}
