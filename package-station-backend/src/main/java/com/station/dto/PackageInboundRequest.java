package com.station.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.List;

@Data
public class PackageInboundRequest {

    @NotBlank(message = "运单号不能为空")
    private String trackingNo;

    @NotBlank(message = "收件人手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String recipientPhone;

    private String recipientName;

    @NotNull(message = "请选择快递公司")
    private Long courierCompanyId;

    @NotBlank(message = "货架位置不能为空")
    private String shelfLocation;

    private String remark;

    private List<String> imageUrls;
}
