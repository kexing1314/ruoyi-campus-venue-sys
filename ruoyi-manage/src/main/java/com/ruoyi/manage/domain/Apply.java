package com.ruoyi.manage.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 场地申报单对象 biz_apply
 * 
 * @author 王英强
 * @date 2026-12-17
 */
public class Apply extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 申报ID */
    private Long applyId;

    /** 申报单号 */
    @Excel(name = "申报单号")
    private String applyNo;

    /** 场地ID */
    @Excel(name = "场地ID")
    private Long venueId;

    /** 申报人用户ID */
    @Excel(name = "申报人用户ID")
    private Long userId;

    /** 申报人院系ID */
    @Excel(name = "申报人院系ID")
    private Long deptId;

    /** 申报人姓名 */
    @Excel(name = "申报人姓名")
    private String applicantName;

    /** 联系电话 */
    @Excel(name = "联系电话")
    private String contactPhone;

    /** 活动名称 */
    @Excel(name = "活动名称")
    private String activityName;

    /** 活动类型（字典 biz_activity_type：0教学 1社团 2会议讲座 3文体赛事 4其他） */
    @Excel(name = "活动类型", readConverterExp = "0=教学活动,1=社团活动,2=会议讲座,3=文体赛事,4=其他")
    private String activityType;

    /** 使用日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "使用日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date useDate;

    /** 开始时间（HH:mm:ss） */
    @Excel(name = "开始时间")
    private String startTime;

    /** 结束时间（HH:mm:ss） */
    @Excel(name = "结束时间")
    private String endTime;

    /** 预计参与人数 */
    @Excel(name = "预计参与人数")
    private Long expectNum;

    /** 申请事由 */
    @Excel(name = "申请事由")
    private String reason;

    /** 状态（0待审批 1已通过 2已驳回 3已撤销） */
    @Excel(name = "状态", readConverterExp = "0=待审批,1=已通过,2=已驳回,3=已撤销")
    private String status;

    /** 审批人账号 */
    @Excel(name = "审批人账号")
    private String approveBy;

    /** 审批人姓名 */
    @Excel(name = "审批人姓名")
    private String approveName;

    /** 审批时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "审批时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    /** 审批意见 */
    @Excel(name = "审批意见")
    private String approveRemark;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;

    public void setApplyId(Long applyId) 
    {
        this.applyId = applyId;
    }

    public Long getApplyId() 
    {
        return applyId;
    }

    public void setApplyNo(String applyNo) 
    {
        this.applyNo = applyNo;
    }

    public String getApplyNo() 
    {
        return applyNo;
    }

    public void setVenueId(Long venueId) 
    {
        this.venueId = venueId;
    }

    public Long getVenueId() 
    {
        return venueId;
    }

    public void setUserId(Long userId) 
    {
        this.userId = userId;
    }

    public Long getUserId() 
    {
        return userId;
    }

    public void setDeptId(Long deptId) 
    {
        this.deptId = deptId;
    }

    public Long getDeptId() 
    {
        return deptId;
    }

    public void setApplicantName(String applicantName) 
    {
        this.applicantName = applicantName;
    }

    public String getApplicantName() 
    {
        return applicantName;
    }

    public void setContactPhone(String contactPhone) 
    {
        this.contactPhone = contactPhone;
    }

    public String getContactPhone() 
    {
        return contactPhone;
    }

    public void setActivityName(String activityName) 
    {
        this.activityName = activityName;
    }

    public String getActivityName() 
    {
        return activityName;
    }

    public void setActivityType(String activityType) 
    {
        this.activityType = activityType;
    }

    public String getActivityType() 
    {
        return activityType;
    }

    public void setUseDate(Date useDate) 
    {
        this.useDate = useDate;
    }

    public Date getUseDate() 
    {
        return useDate;
    }

    public void setStartTime(String startTime) 
    {
        this.startTime = startTime;
    }

    public String getStartTime() 
    {
        return startTime;
    }

    public void setEndTime(String endTime) 
    {
        this.endTime = endTime;
    }

    public String getEndTime() 
    {
        return endTime;
    }

    public void setExpectNum(Long expectNum) 
    {
        this.expectNum = expectNum;
    }

    public Long getExpectNum() 
    {
        return expectNum;
    }

    public void setReason(String reason) 
    {
        this.reason = reason;
    }

    public String getReason() 
    {
        return reason;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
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

    public void setApproveRemark(String approveRemark) 
    {
        this.approveRemark = approveRemark;
    }

    public String getApproveRemark() 
    {
        return approveRemark;
    }

    public void setDelFlag(String delFlag) 
    {
        this.delFlag = delFlag;
    }

    public String getDelFlag() 
    {
        return delFlag;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("applyId", getApplyId())
            .append("applyNo", getApplyNo())
            .append("venueId", getVenueId())
            .append("userId", getUserId())
            .append("deptId", getDeptId())
            .append("applicantName", getApplicantName())
            .append("contactPhone", getContactPhone())
            .append("activityName", getActivityName())
            .append("activityType", getActivityType())
            .append("useDate", getUseDate())
            .append("startTime", getStartTime())
            .append("endTime", getEndTime())
            .append("expectNum", getExpectNum())
            .append("reason", getReason())
            .append("status", getStatus())
            .append("approveBy", getApproveBy())
            .append("approveName", getApproveName())
            .append("approveTime", getApproveTime())
            .append("approveRemark", getApproveRemark())
            .append("delFlag", getDelFlag())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
