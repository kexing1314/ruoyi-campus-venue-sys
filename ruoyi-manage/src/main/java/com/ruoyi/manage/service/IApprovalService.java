package com.ruoyi.manage.service;

import java.util.List;
import com.ruoyi.manage.domain.Approval;

/**
 * 场地申报审批记录Service接口
 * 
 * @author 王英强
 * @date 2026-12-17
 */
public interface IApprovalService 
{
    /**
     * 查询场地申报审批记录
     * 
     * @param approvalId 场地申报审批记录主键
     * @return 场地申报审批记录
     */
    public Approval selectApprovalByApprovalId(Long approvalId);

    /**
     * 查询场地申报审批记录列表
     * 
     * @param approval 场地申报审批记录
     * @return 场地申报审批记录集合
     */
    public List<Approval> selectApprovalList(Approval approval);

    /**
     * 新增场地申报审批记录
     * 
     * @param approval 场地申报审批记录
     * @return 结果
     */
    public int insertApproval(Approval approval);

    /**
     * 修改场地申报审批记录
     * 
     * @param approval 场地申报审批记录
     * @return 结果
     */
    public int updateApproval(Approval approval);

    /**
     * 批量删除场地申报审批记录
     * 
     * @param approvalIds 需要删除的场地申报审批记录主键集合
     * @return 结果
     */
    public int deleteApprovalByApprovalIds(Long[] approvalIds);

    /**
     * 删除场地申报审批记录信息
     * 
     * @param approvalId 场地申报审批记录主键
     * @return 结果
     */
    public int deleteApprovalByApprovalId(Long approvalId);
}
