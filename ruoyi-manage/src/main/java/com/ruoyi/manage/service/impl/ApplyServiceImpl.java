package com.ruoyi.manage.service.impl;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.manage.mapper.ApplyMapper;
import com.ruoyi.manage.mapper.ApprovalMapper;
import com.ruoyi.manage.mapper.VenueMapper;
import com.ruoyi.manage.domain.Apply;
import com.ruoyi.manage.domain.Approval;
import com.ruoyi.manage.domain.Venue;
import com.ruoyi.manage.service.IApplyService;

/**
 * 场地申报单Service业务层处理
 * 
 * @author 王英强
 * @date 2026-12-17
 */
@Service
public class ApplyServiceImpl implements IApplyService 
{
    @Autowired
    private ApplyMapper applyMapper;

    @Autowired
    private VenueMapper venueMapper;

    @Autowired
    private ApprovalMapper approvalMapper;

    /**
     * 查询场地申报单
     * 
     * @param applyId 场地申报单主键
     * @return 场地申报单
     */
    @Override
    public Apply selectApplyByApplyId(Long applyId)
    {
        return applyMapper.selectApplyByApplyId(applyId);
    }

    /**
     * 查询场地申报单列表
     * 
     * @param apply 场地申报单
     * @return 场地申报单
     */
    @Override
    public List<Apply> selectApplyList(Apply apply)
    {
        return applyMapper.selectApplyList(apply);
    }

    /**
     * 新增场地申报单
     * 
     * @param apply 场地申报单
     * @return 结果
     */
    @Override
    public int insertApply(Apply apply)
    {
        apply.setCreateTime(DateUtils.getNowDate());
        return applyMapper.insertApply(apply);
    }

    /**
     * 修改场地申报单
     * 
     * @param apply 场地申报单
     * @return 结果
     */
    @Override
    public int updateApply(Apply apply)
    {
        apply.setUpdateTime(DateUtils.getNowDate());
        return applyMapper.updateApply(apply);
    }

    /**
     * 批量删除场地申报单
     * 
     * @param applyIds 需要删除的场地申报单主键
     * @return 结果
     */
    @Override
    public int deleteApplyByApplyIds(Long[] applyIds)
    {
        return applyMapper.deleteApplyByApplyIds(applyIds);
    }

    /**
     * 删除场地申报单信息
     * 
     * @param applyId 场地申报单主键
     * @return 结果
     */
    @Override
    public int deleteApplyByApplyId(Long applyId)
    {
        return applyMapper.deleteApplyByApplyId(applyId);
    }

    /**
     * 提交场地申报（自动生成申报单号、填充申请人信息、校验时段冲突并写入审批记录）
     * 
     * @param apply 场地申报信息
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int submitApply(Apply apply)
    {
        // 1、基础校验
        if (apply.getVenueId() == null)
        {
            throw new ServiceException("请选择申报场地");
        }
        if (apply.getUseDate() == null)
        {
            throw new ServiceException("请选择使用日期");
        }
        if (StringUtils.isEmpty(apply.getStartTime()) || StringUtils.isEmpty(apply.getEndTime()))
        {
            throw new ServiceException("请选择开始时间和结束时间");
        }
        if (apply.getStartTime().compareTo(apply.getEndTime()) >= 0)
        {
            throw new ServiceException("结束时间必须晚于开始时间");
        }
        Venue venue = venueMapper.selectVenueByVenueId(apply.getVenueId());
        if (venue == null)
        {
            throw new ServiceException("申报的场地不存在");
        }
        if (!"0".equals(venue.getStatus()))
        {
            throw new ServiceException("该场地当前不可预约");
        }
        if (apply.getStartTime().compareTo(venue.getOpenTime()) < 0
                || apply.getEndTime().compareTo(venue.getCloseTime()) > 0)
        {
            throw new ServiceException("预约时间需在场地开放时间 " + venue.getOpenTime() + " - " + venue.getCloseTime() + " 之内");
        }

        // 2、时段冲突校验（待审批 0 与已通过 1 的申报都算占用）
        if (applyMapper.countConflictApply(apply) > 0)
        {
            throw new ServiceException("该场地在所选时段已被占用，请更换时间或场地");
        }

        // 3、填充申报人信息、单号、状态（不信任前端传入的这些字段）
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = loginUser.getUser();
        apply.setApplyId(null);
        apply.setApplyNo("SQ" + DateUtils.dateTimeNow("yyyyMMddHHmmss") + String.format("%03d", ThreadLocalRandom.current().nextInt(1000)));
        apply.setUserId(loginUser.getUserId());
        apply.setDeptId(loginUser.getDeptId());
        apply.setApplicantName(user.getNickName());
        apply.setStatus("0");
        apply.setApproveBy("");
        apply.setApproveName("");
        apply.setApproveTime(null);
        apply.setApproveRemark("");
        apply.setDelFlag("0");
        apply.setCreateBy(user.getUserName());
        apply.setCreateTime(DateUtils.getNowDate());
        int rows = applyMapper.insertApply(apply);

        // 4、写入审批记录（只 insert，后续通过/驳回同样追加记录）
        Approval record = new Approval();
        record.setApplyId(apply.getApplyId());
        record.setNodeName("提交申报");
        record.setResult("3");
        record.setOpinion("提交申报");
        record.setApproveBy(user.getUserName());
        record.setApproveName(user.getNickName());
        record.setApproveTime(DateUtils.getNowDate());
        approvalMapper.insertApproval(record);

        return rows;
    }
}
