package com.ruoyi.manage.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.manage.mapper.ApprovalMapper;
import com.ruoyi.manage.domain.Approval;
import com.ruoyi.manage.service.IApprovalService;

/**
 * 场地申报审批记录Service业务层处理
 * 
 * @author 王英强
 * @date 2026-12-17
 */
@Service
public class ApprovalServiceImpl implements IApprovalService 
{
    @Autowired
    private ApprovalMapper approvalMapper;

    /**
     * 查询场地申报审批记录
     * 
     * @param approvalId 场地申报审批记录主键
     * @return 场地申报审批记录
     */
    @Override
    public Approval selectApprovalByApprovalId(Long approvalId)
    {
        return approvalMapper.selectApprovalByApprovalId(approvalId);
    }

    /**
     * 查询场地申报审批记录列表
     * 
     * @param approval 场地申报审批记录
     * @return 场地申报审批记录
     */
    @Override
    public List<Approval> selectApprovalList(Approval approval)
    {
        return approvalMapper.selectApprovalList(approval);
    }

    /**
     * 新增场地申报审批记录
     * 
     * @param approval 场地申报审批记录
     * @return 结果
     */
    @Override
    public int insertApproval(Approval approval)
    {
        return approvalMapper.insertApproval(approval);
    }

    /**
     * 修改场地申报审批记录
     * 
     * @param approval 场地申报审批记录
     * @return 结果
     */
    @Override
    public int updateApproval(Approval approval)
    {
        return approvalMapper.updateApproval(approval);
    }

    /**
     * 批量删除场地申报审批记录
     * 
     * @param approvalIds 需要删除的场地申报审批记录主键
     * @return 结果
     */
    @Override
    public int deleteApprovalByApprovalIds(Long[] approvalIds)
    {
        return approvalMapper.deleteApprovalByApprovalIds(approvalIds);
    }

    /**
     * 删除场地申报审批记录信息
     * 
     * @param approvalId 场地申报审批记录主键
     * @return 结果
     */
    @Override
    public int deleteApprovalByApprovalId(Long approvalId)
    {
        return approvalMapper.deleteApprovalByApprovalId(approvalId);
    }
}
