package com.ruoyi.manage.mapper;

import java.util.Date;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.manage.domain.Apply;

/**
 * 场地申报单Mapper接口
 * 
 * @author 王英强
 * @date 2026-12-17
 */
public interface ApplyMapper 
{
    /**
     * 查询场地申报单
     * 
     * @param applyId 场地申报单主键
     * @return 场地申报单
     */
    public Apply selectApplyByApplyId(Long applyId);

    /**
     * 查询场地申报单列表
     * 
     * @param apply 场地申报单
     * @return 场地申报单集合
     */
    public List<Apply> selectApplyList(Apply apply);

    /**
     * 新增场地申报单
     * 
     * @param apply 场地申报单
     * @return 结果
     */
    public int insertApply(Apply apply);

    /**
     * 修改场地申报单
     * 
     * @param apply 场地申报单
     * @return 结果
     */
    public int updateApply(Apply apply);

    /**
     * 查询场地在指定日期与目标时段冲突的申报数量（只统计待审批 0 与已通过 1）
     * 
     * @param apply 申报信息（venueId、useDate、startTime、endTime）
     * @return 冲突数量
     */
    public int countConflictApply(Apply apply);

    /**
     * 查询场地在指定日期已占用（待审批 0 / 已通过 1）的申报记录
     * 
     * @param venueId 场地ID
     * @param useDate 使用日期
     * @return 申报记录集合（只含 startTime、endTime）
     */
    public List<Apply> selectOccupiedSlots(@Param("venueId") Long venueId, @Param("useDate") Date useDate);

    /**
     * 按月统计场地每天已占用（待审批 0 / 已通过 1）的申报数量
     * 
     * @param venueId 场地ID
     * @param month 月份（yyyy-MM）
     * @return 每天占用数量（date、count）
     */
    public List<Map<String, Object>> countMonthOccupied(@Param("venueId") Long venueId, @Param("month") String month);

    /**
     * 查询场地某日已占用（待审批 0 / 已通过 1）的申报明细
     * 
     * @param venueId 场地ID
     * @param useDate 使用日期
     * @return 申报记录集合
     */
    public List<Apply> selectDayOccupied(@Param("venueId") Long venueId, @Param("useDate") Date useDate);

    /**
     * 删除场地申报单
     * 
     * @param applyId 场地申报单主键
     * @return 结果
     */
    public int deleteApplyByApplyId(Long applyId);

    /**
     * 批量删除场地申报单
     * 
     * @param applyIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteApplyByApplyIds(Long[] applyIds);
}
