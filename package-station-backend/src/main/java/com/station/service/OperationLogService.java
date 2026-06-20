package com.station.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.station.common.PageResult;
import com.station.entity.OperationLog;
import com.station.mapper.OperationLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OperationLogService {

    @Autowired
    private OperationLogMapper operationLogMapper;

    public void saveLog(Long userId, String userName, String module, String action, String content, String ip) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setUserName(userName);
        log.setModule(module);
        log.setAction(action);
        log.setContent(content);
        log.setIp(ip);
        operationLogMapper.insert(log);
    }

    public PageResult<OperationLog> page(String keyword, long current, long size) {
        Page<OperationLog> page = new Page<OperationLog>(current, size);
        IPage<OperationLog> result = operationLogMapper.selectLogPage(page, keyword);
        return new PageResult<OperationLog>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }
}
