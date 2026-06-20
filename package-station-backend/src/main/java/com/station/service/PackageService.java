package com.station.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.station.common.BusinessException;
import com.station.common.PageResult;
import com.station.dto.PackageInboundRequest;
import com.station.dto.PackageQueryRequest;
import com.station.entity.CourierCompany;
import com.station.entity.PackageImage;
import com.station.entity.PackageInfo;
import com.station.mapper.CourierCompanyMapper;
import com.station.mapper.PackageImageMapper;
import com.station.mapper.PackageInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;

@Service
public class PackageService {

    @Autowired
    private PackageInfoMapper packageInfoMapper;

    @Autowired
    private PackageImageMapper packageImageMapper;

    @Autowired
    private CourierCompanyMapper courierCompanyMapper;

    @Autowired
    private OperationLogService operationLogService;

    @Transactional(rollbackFor = Exception.class)
    public PackageInfo inbound(PackageInboundRequest request, Long operatorId, String operatorName, String ip) {
        Long count = packageInfoMapper.selectCount(new LambdaQueryWrapper<PackageInfo>()
                .eq(PackageInfo::getTrackingNo, request.getTrackingNo()));
        if (count != null && count > 0) {
            throw new BusinessException("运单号已存在，请勿重复入库");
        }

        CourierCompany company = courierCompanyMapper.selectById(request.getCourierCompanyId());
        if (company == null || company.getStatus() == 0) {
            throw new BusinessException("快递公司不存在或已停用");
        }

        PackageInfo pkg = new PackageInfo();
        pkg.setTrackingNo(request.getTrackingNo().trim());
        pkg.setRecipientPhone(request.getRecipientPhone().trim());
        pkg.setRecipientName(StringUtils.hasText(request.getRecipientName()) ? request.getRecipientName().trim() : "收件人");
        pkg.setCourierCompanyId(company.getId());
        pkg.setCourierCompanyName(company.getName());
        pkg.setShelfLocation(request.getShelfLocation().trim());
        pkg.setStatus(0);
        pkg.setInboundTime(new Date());
        pkg.setOperatorId(operatorId);
        pkg.setOperatorName(operatorName);
        pkg.setRemark(request.getRemark());
        packageInfoMapper.insert(pkg);

        saveImages(pkg.getId(), request.getImageUrls());
        pkg.setImageUrls(request.getImageUrls());
        fillOverdueInfo(pkg);

        operationLogService.saveLog(operatorId, operatorName, "包裹管理", "包裹入库",
                "运单号 " + pkg.getTrackingNo() + " 入库成功，货架 " + pkg.getShelfLocation(), ip);
        return pkg;
    }

    @Transactional(rollbackFor = Exception.class)
    public PackageInfo pickup(Long packageId, Long operatorId, String operatorName, String ip) {
        PackageInfo pkg = packageInfoMapper.selectById(packageId);
        if (pkg == null) {
            throw new BusinessException("包裹不存在");
        }
        if (pkg.getStatus() != null && pkg.getStatus() == 1) {
            throw new BusinessException("该包裹已取件，请勿重复操作");
        }

        PackageInfo update = new PackageInfo();
        update.setId(packageId);
        update.setStatus(1);
        update.setOutboundTime(new Date());
        update.setOperatorId(operatorId);
        update.setOperatorName(operatorName);
        packageInfoMapper.updateById(update);

        PackageInfo detail = getDetail(packageId);
        operationLogService.saveLog(operatorId, operatorName, "包裹管理", "确认取件",
                "运单号 " + detail.getTrackingNo() + " 已出库，收件人 " + detail.getRecipientPhone(), ip);
        return detail;
    }

    public PageResult<PackageInfo> page(PackageQueryRequest query) {
        Page<PackageInfo> page = new Page<PackageInfo>(query.getCurrent(), query.getSize());
        IPage<PackageInfo> result = packageInfoMapper.selectPackagePage(page, query);
        List<PackageInfo> records = result.getRecords();
        fillImages(records);
        records.forEach(this::fillOverdueInfo);
        return new PageResult<PackageInfo>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    public List<PackageInfo> listPendingByPhone(String phone) {
        if (!StringUtils.hasText(phone)) {
            throw new BusinessException("请输入手机号");
        }
        if (!phone.matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException("手机号格式不正确");
        }
        List<PackageInfo> list = packageInfoMapper.selectPendingByPhone(phone);
        return mergePackageList(list);
    }

    public PackageInfo getDetail(Long id) {
        List<PackageInfo> list = packageInfoMapper.selectDetailById(id);
        if (CollectionUtils.isEmpty(list)) {
            throw new BusinessException("包裹不存在");
        }
        List<PackageInfo> merged = mergePackageList(list);
        return merged.get(0);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Long operatorId, String operatorName, String ip) {
        PackageInfo pkg = packageInfoMapper.selectById(id);
        if (pkg == null) {
            throw new BusinessException("包裹不存在");
        }
        packageInfoMapper.deleteById(id);
        packageImageMapper.deleteByPackageId(id);
        operationLogService.saveLog(operatorId, operatorName, "包裹管理", "删除包裹",
                "运单号 " + pkg.getTrackingNo() + " 已删除", ip);
    }

    private void saveImages(Long packageId, List<String> imageUrls) {
        if (CollectionUtils.isEmpty(imageUrls)) {
            return;
        }
        int sort = 0;
        for (String url : imageUrls) {
            if (StringUtils.hasText(url)) {
                PackageImage image = new PackageImage();
                image.setPackageId(packageId);
                image.setImageUrl(url);
                image.setSortOrder(sort++);
                packageImageMapper.insert(image);
            }
        }
    }

    private void fillImages(List<PackageInfo> packages) {
        if (CollectionUtils.isEmpty(packages)) {
            return;
        }
        for (PackageInfo pkg : packages) {
            List<String> urls = packageImageMapper.selectUrlsByPackageId(pkg.getId());
            pkg.setImageUrls(urls == null ? new ArrayList<String>() : urls);
        }
    }

    private List<PackageInfo> mergePackageList(List<PackageInfo> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<PackageInfo>();
        }
        LinkedHashMap<Long, PackageInfo> map = new LinkedHashMap<Long, PackageInfo>();
        for (PackageInfo item : records) {
            PackageInfo existing = map.get(item.getId());
            if (existing == null) {
                if (item.getImageUrls() == null) {
                    item.setImageUrls(new ArrayList<String>());
                }
                fillOverdueInfo(item);
                map.put(item.getId(), item);
            } else if (!CollectionUtils.isEmpty(item.getImageUrls())) {
                for (String url : item.getImageUrls()) {
                    if (StringUtils.hasText(url) && !existing.getImageUrls().contains(url)) {
                        existing.getImageUrls().add(url);
                    }
                }
            }
        }
        return new ArrayList<PackageInfo>(map.values());
    }

    private void fillOverdueInfo(PackageInfo pkg) {
        if (pkg.getStatus() != null && pkg.getStatus() == 0 && pkg.getInboundTime() != null) {
            long hours = (System.currentTimeMillis() - pkg.getInboundTime().getTime()) / (1000 * 60 * 60);
            if (hours >= 48) {
                pkg.setOverdue(true);
                pkg.setOverdueHours(hours - 48);
            } else {
                pkg.setOverdue(false);
                pkg.setOverdueHours(0L);
            }
        } else {
            pkg.setOverdue(false);
            pkg.setOverdueHours(0L);
        }
    }
}
