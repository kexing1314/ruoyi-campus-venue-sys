package com.ruoyi.manage.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.manage.domain.Apply;

/**
 * 场地申报单Service接口
 * 
 * @author 王英强
 * @date 2026-12-17
 */
public interface IApplyService 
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
     * 批量删除场地申报单
     * 
     * @param applyIds 需要删除的场地申报单主键集合
     * @return 结果
     */
    public int deleteApplyByApplyIds(Long[] applyIds);

    /**
     * 删除场地申报单信息
     * 
     * @param applyId 场地申报单主键
     * @return 结果
     */
    public int deleteApplyByApplyId(Long applyId);

    /**
     * 提交场地申报（自动生成申报单号、填充申请人信息、校验时段冲突并写入审批记录）
     * 
     * @param apply 场地申报信息
     * @return 结果
     */
    public int submitApply(Apply apply);

    /**
     * 审批场地申报（单级审批：1已通过 / 2已驳回，仅待审批状态可操作）
     * 
     * @param applyId 申报ID
     * @param status 审批结果（1已通过 2已驳回）
     * @param approveRemark 审批意见
     * @return 结果
     */
    public int approveApply(Long applyId, String status, String approveRemark);

    /**
     * 撤回场地申报（仅本人且仅待审批状态可操作）
     * 
     * @param applyId 申报ID
     * @return 结果
     */
    public int withdrawApply(Long applyId);

    /**
     * 查询场地某天的可预约时段（按 30 分钟切片，标记已占用/已过期）
     * 
     * @param venueId 场地ID
     * @param useDate 使用日期（yyyy-MM-dd）
     * @return 时段列表及场地开放时间
     */
    public Map<String, Object> selectVenueSlots(Long venueId, String useDate);

    /**
     * 查询申报统计（首页概览：管理员统计全部，其他角色只统计本人）
     * 
     * @return 统计结果
     */
    public Map<String, Object> selectApplyStats();

    /**
     * 查询场地某月每日占用数量（占用日历）
     * 
     * @param venueId 场地ID
     * @param month 月份（yyyy-MM）
     * @return 场地信息与每日占用列表
     */
    public Map<String, Object> selectVenueCalendar(Long venueId, String month);

    /**
     * 查询场地某日占用明细（待审批 + 已通过）
     * 
     * @param venueId 场地ID
     * @param useDate 使用日期（yyyy-MM-dd）
     * @return 申报记录集合
     */
    public List<Apply> selectDayOccupied(Long venueId, String useDate);
}
