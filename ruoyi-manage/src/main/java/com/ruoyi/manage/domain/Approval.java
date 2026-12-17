package com.ruoyi.manage.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 场地申报审批记录对象 biz_approval
 * 
 * @author 王英强
 * @date 2026-12-17
 */
public class Approval extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 审批记录ID */
    private Long approvalId;

    /** 申报ID */
    @Excel(name = "申报ID")
    private Long applyId;

    /** 审批节点（如 场地管理员审批 / 院系审批） */
    @Excel(name = "审批节点")
    private String nodeName;

    /** 处理结果（0通过 1驳回 2撤销 3提交） */
    @Excel(name = "处理结果", readConverterExp = "0=通过,1=驳回,2=撤销,3=提交")
    private String result;

    /** 审批意见 */
    @Excel(name = "审批意见")
    private String opinion;

    /** 操作人账号 */
    @Excel(name = "操作人账号")
    private String approveBy;

    /** 操作人姓名 */
    @Excel(name = "操作人姓名")
    private String approveName;

    /** 操作时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "操作时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    public void setApprovalId(Long approvalId) 
    {
        this.approvalId = approvalId;
    }

    public Long getApprovalId() 
    {
        return approvalId;
    }

    public void setApplyId(Long applyId) 
    {
        this.applyId = applyId;
    }

    public Long getApplyId() 
    {
        return applyId;
    }

    public void setNodeName(String nodeName) 
    {
        this.nodeName = nodeName;
    }

    public String getNodeName() 
    {
        return nodeName;
    }

    public void setResult(String result) 
    {
        this.result = result;
    }

    public String getResult() 
    {
        return result;
    }

    public void setOpinion(String opinion) 
    {
        this.opinion = opinion;
    }

    public String getOpinion() 
    {
        return opinion;
    }

    public void setApproveBy(String approveBy) 
    {
        this.approveBy = approveBy;
    }

    public String getApproveBy() 
    {
        return approveBy;
    }

    public void setApproveName(String approveName) 
    {
        this.approveName = approveName;
    }

    public String getApproveName() 
    {
        return approveName;
    }

    public void setApproveTime(Date approveTime) 
    {
        this.approveTime = approveTime;
    }

    public Date getApproveTime() 
    {
        return approveTime;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("approvalId", getApprovalId())
            .append("applyId", getApplyId())
            .append("nodeName", getNodeName())
            .append("result", getResult())
            .append("opinion", getOpinion())
            .append("approveBy", getApproveBy())
            .append("approveName", getApproveName())
            .append("approveTime", getApproveTime())
            .toString();
    }
}
