package com.station.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.station.common.BusinessException;
import com.station.entity.CourierCompany;
import com.station.mapper.CourierCompanyMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class CourierCompanyService {

    @Autowired
    private CourierCompanyMapper courierCompanyMapper;

    public List<CourierCompany> listAll() {
        return courierCompanyMapper.selectList(new LambdaQueryWrapper<CourierCompany>()
                .eq(CourierCompany::getStatus, 1)
                .orderByAsc(CourierCompany::getSortOrder));
    }

    public List<CourierCompany> listAllIncludeDisabled() {
        return courierCompanyMapper.selectList(new LambdaQueryWrapper<CourierCompany>()
                .orderByAsc(CourierCompany::getSortOrder));
    }

    public void save(CourierCompany company, Long operatorId, String operatorName, String ip) {
        if (!StringUtils.hasText(company.getName()) || !StringUtils.hasText(company.getCode())) {
            throw new BusinessException("快递公司名称和编码不能为空");
        }
        if (company.getId() == null) {
            courierCompanyMapper.insert(company);
        } else {
            courierCompanyMapper.updateById(company);
        }
    }

    public void delete(Long id) {
        courierCompanyMapper.deleteById(id);
    }
}
