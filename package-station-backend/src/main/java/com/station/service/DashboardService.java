package com.station.service;

import com.station.dto.DashboardStatsVO;
import com.station.mapper.PackageInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class DashboardService {

    @Autowired
    private PackageInfoMapper packageInfoMapper;

    public DashboardStatsVO getStats() {
        Map<String, Object> map = packageInfoMapper.selectDashboardStats();
        DashboardStatsVO vo = new DashboardStatsVO();
        vo.setTotalPackages(toLong(map.get("totalPackages")));
        vo.setPendingPackages(toLong(map.get("pendingPackages")));
        vo.setPickedPackages(toLong(map.get("pickedPackages")));
        vo.setOverduePackages(toLong(map.get("overduePackages")));
        vo.setTodayInbound(toLong(map.get("todayInbound")));
        vo.setTodayOutbound(toLong(map.get("todayOutbound")));
        vo.setTotalUsers(toLong(map.get("totalUsers")));
        vo.setCourierCount(toLong(map.get("courierCount")));
        return vo;
    }

    private long toLong(Object value) {
        if (value == null) {
            return 0L;
        }
        return Long.parseLong(value.toString());
    }
}
