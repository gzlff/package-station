package com.station.dto;

import lombok.Data;

@Data
public class PackageQueryRequest {

    private String trackingNo;
    private String recipientPhone;
    private Integer status;
    private Long courierCompanyId;
    private Boolean overdueOnly;
    private String shelfLocation;
    private String startTime;
    private String endTime;
    private long current = 1;
    private long size = 10;
}
