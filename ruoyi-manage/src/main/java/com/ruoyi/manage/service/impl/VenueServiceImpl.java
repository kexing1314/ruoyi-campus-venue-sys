package com.ruoyi.manage.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.manage.mapper.VenueMapper;
import com.ruoyi.manage.domain.Venue;
import com.ruoyi.manage.service.IVenueService;

/**
 * 场地信息Service业务层处理
 * 
 * @author 王英强
 * @date 2026-12-17
 */
@Service
public class VenueServiceImpl implements IVenueService 
{
    @Autowired
    private VenueMapper venueMapper;

    /**
     * 查询场地信息
     * 
     * @param venueId 场地信息主键
     * @return 场地信息
     */
    @Override
    public Venue selectVenueByVenueId(Long venueId)
    {
        return venueMapper.selectVenueByVenueId(venueId);
    }

    /**
     * 查询场地信息列表
     * 
     * @param venue 场地信息
     * @return 场地信息
     */
    @Override
    public List<Venue> selectVenueList(Venue venue)
    {
        return venueMapper.selectVenueList(venue);
    }

    /**
     * 新增场地信息
     * 
     * @param venue 场地信息
     * @return 结果
     */
    @Override
    public int insertVenue(Venue venue)
    {
        venue.setCreateTime(DateUtils.getNowDate());
        return venueMapper.insertVenue(venue);
    }

    /**
     * 修改场地信息
     * 
     * @param venue 场地信息
     * @return 结果
     */
    @Override
    public int updateVenue(Venue venue)
    {
        venue.setUpdateTime(DateUtils.getNowDate());
        return venueMapper.updateVenue(venue);
    }

    /**
     * 批量删除场地信息
     * 
     * @param venueIds 需要删除的场地信息主键
     * @return 结果
     */
    @Override
    public int deleteVenueByVenueIds(Long[] venueIds)
    {
        return venueMapper.deleteVenueByVenueIds(venueIds);
    }

    /**
     * 删除场地信息信息
     * 
     * @param venueId 场地信息主键
     * @return 结果
     */
    @Override
    public int deleteVenueByVenueId(Long venueId)
    {
        return venueMapper.deleteVenueByVenueId(venueId);
    }
}
