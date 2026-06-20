package com.station.dto;

import lombok.Data;

@Data
public class DashboardStatsVO {

    private long totalPackages;
    private long pendingPackages;
    private long pickedPackages;
    private long overduePackages;
    private long todayInbound;
    private long todayOutbound;
    private long totalUsers;
    private long courierCount;
}
