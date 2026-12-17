package com.ruoyi.manage.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 场地信息对象 biz_venue
 * 
 * @author 王英强
 * @date 2026-12-17
 */
public class Venue extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 场地ID */
    private Long venueId;

    /** 场地编号 */
    @Excel(name = "场地编号")
    private String venueCode;

    /** 场地名称 */
    @Excel(name = "场地名称")
    private String venueName;

    /** 场地分类ID */
    @Excel(name = "场地分类ID")
    private Long categoryId;

    /** 所在楼栋 */
    @Excel(name = "所在楼栋")
    private String building;

    /** 具体位置 */
    @Excel(name = "具体位置")
    private String location;

    /** 容纳人数 */
    @Excel(name = "容纳人数")
    private Long capacity;

    /** 每日开放开始时间（HH:mm:ss） */
    @Excel(name = "每日开放开始时间")
    private String openTime;

    /** 每日开放结束时间（HH:mm:ss） */
    @Excel(name = "每日开放结束时间")
    private String closeTime;

    /** 场地负责人 */
    @Excel(name = "场地负责人")
    private String manager;

    /** 负责人电话 */
    @Excel(name = "负责人电话")
    private String phone;

    /** 状态（0可预约 1维护中 2停用） */
    @Excel(name = "状态", readConverterExp = "0=可预约,1=维护中,2=停用")
    private String status;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;

    public void setVenueId(Long venueId) 
    {
        this.venueId = venueId;
    }

    public Long getVenueId() 
    {
        return venueId;
    }

    public void setVenueCode(String venueCode) 
    {
        this.venueCode = venueCode;
    }

    public String getVenueCode() 
    {
        return venueCode;
    }

    public void setVenueName(String venueName) 
    {
        this.venueName = venueName;
    }

    public String getVenueName() 
    {
        return venueName;
    }

    public void setCategoryId(Long categoryId) 
    {
        this.categoryId = categoryId;
    }

    public Long getCategoryId() 
    {
        return categoryId;
    }

    public void setBuilding(String building) 
    {
        this.building = building;
    }

    public String getBuilding() 
    {
        return building;
    }

    public void setLocation(String location) 
    {
        this.location = location;
    }

    public String getLocation() 
    {
        return location;
    }

    public void setCapacity(Long capacity) 
    {
        this.capacity = capacity;
    }

    public Long getCapacity() 
    {
        return capacity;
    }

    public void setOpenTime(String openTime) 
    {
        this.openTime = openTime;
    }

    public String getOpenTime() 
    {
        return openTime;
    }

    public void setCloseTime(String closeTime) 
    {
        this.closeTime = closeTime;
    }

    public String getCloseTime() 
    {
        return closeTime;
    }

    public void setManager(String manager) 
    {
        this.manager = manager;
    }

    public String getManager() 
    {
        return manager;
    }

    public void setPhone(String phone) 
    {
        this.phone = phone;
    }

    public String getPhone() 
    {
        return phone;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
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
            .append("venueId", getVenueId())
            .append("venueCode", getVenueCode())
            .append("venueName", getVenueName())
            .append("categoryId", getCategoryId())
            .append("building", getBuilding())
            .append("location", getLocation())
            .append("capacity", getCapacity())
            .append("openTime", getOpenTime())
            .append("closeTime", getCloseTime())
            .append("manager", getManager())
            .append("phone", getPhone())
            .append("status", getStatus())
            .append("delFlag", getDelFlag())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
