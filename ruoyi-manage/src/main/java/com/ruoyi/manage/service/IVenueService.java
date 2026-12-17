package com.ruoyi.manage.service;

import java.util.List;
import com.ruoyi.manage.domain.Venue;

/**
 * 场地信息Service接口
 * 
 * @author 王英强
 * @date 2026-12-17
 */
public interface IVenueService 
{
    /**
     * 查询场地信息
     * 
     * @param venueId 场地信息主键
     * @return 场地信息
     */
    public Venue selectVenueByVenueId(Long venueId);

    /**
     * 查询场地信息列表
     * 
     * @param venue 场地信息
     * @return 场地信息集合
     */
    public List<Venue> selectVenueList(Venue venue);

    /**
     * 新增场地信息
     * 
     * @param venue 场地信息
     * @return 结果
     */
    public int insertVenue(Venue venue);

    /**
     * 修改场地信息
     * 
     * @param venue 场地信息
     * @return 结果
     */
    public int updateVenue(Venue venue);

    /**
     * 批量删除场地信息
     * 
     * @param venueIds 需要删除的场地信息主键集合
     * @return 结果
     */
    public int deleteVenueByVenueIds(Long[] venueIds);

    /**
     * 删除场地信息信息
     * 
     * @param venueId 场地信息主键
     * @return 结果
     */
    public int deleteVenueByVenueId(Long venueId);
}
