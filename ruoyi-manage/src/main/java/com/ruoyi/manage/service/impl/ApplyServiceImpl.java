package com.ruoyi.manage.service.impl;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import com.ruoyi.system.domain.SysNotice;
import com.ruoyi.system.mapper.SysNoticeMapper;

/**
 * 场地申报单Service业务层处理
 * 
 * @author 王英强
 * @date 2026-12-17
 */
@Service
public class ApplyServiceImpl implements IApplyService 
{
    /** 可预约时段粒度（分钟） */
    private static final int SLOT_MINUTES = 30;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static final DateTimeFormatter HM_FMT = DateTimeFormatter.ofPattern("HH:mm");

    @Autowired
    private ApplyMapper applyMapper;

    @Autowired
    private VenueMapper venueMapper;

    @Autowired
    private ApprovalMapper approvalMapper;

    @Autowired
    private SysNoticeMapper sysNoticeMapper;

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

        // 2、时段冲突校验（待审批 0 与已通过 1 的申报都算占用），冲突时给出同日空闲时段建议
        if (applyMapper.countConflictApply(apply) > 0)
        {
            throw new ServiceException("该场地在所选时段已被占用" + buildSuggestText(venue, apply));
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

    /**
     * 审批场地申报（单级审批：1已通过 / 2已驳回，仅待审批状态可操作）
     * 
     * @param applyId 申报ID
     * @param status 审批结果（1已通过 2已驳回）
     * @param approveRemark 审批意见
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int approveApply(Long applyId, String status, String approveRemark)
    {
        if (applyId == null || (!"1".equals(status) && !"2".equals(status)))
        {
            throw new ServiceException("审批参数不合法");
        }
        Apply apply = applyMapper.selectApplyByApplyId(applyId);
        if (apply == null || "2".equals(apply.getDelFlag()))
        {
            throw new ServiceException("申报单不存在");
        }
        // 状态机：只有待审批的单可以审批，终态不可回退
        if (!"0".equals(apply.getStatus()))
        {
            throw new ServiceException("该申报单已处理，无法重复审批");
        }
        // 通过前二次校验时段冲突（排除本单自己）
        if ("1".equals(status))
        {
            Apply conflict = new Apply();
            conflict.setApplyId(applyId);
            conflict.setVenueId(apply.getVenueId());
            conflict.setUseDate(apply.getUseDate());
            conflict.setStartTime(apply.getStartTime());
            conflict.setEndTime(apply.getEndTime());
            if (applyMapper.countConflictApply(conflict) > 0)
            {
                throw new ServiceException("该场地在所选时段已被其他申报占用，无法通过");
            }
        }

        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = loginUser.getUser();
        Date now = DateUtils.getNowDate();

        Apply upd = new Apply();
        upd.setApplyId(applyId);
        upd.setStatus(status);
        upd.setApproveBy(user.getUserName());
        upd.setApproveName(user.getNickName());
        upd.setApproveTime(now);
        upd.setApproveRemark(approveRemark);
        upd.setUpdateBy(user.getUserName());
        upd.setUpdateTime(now);
        int rows = applyMapper.updateApply(upd);

        // 追加审批记录：通过对应 result=0，驳回对应 result=1
        Approval record = new Approval();
        record.setApplyId(applyId);
        record.setNodeName("场地管理员审批");
        record.setResult("1".equals(status) ? "0" : "1");
        record.setOpinion(StringUtils.isEmpty(approveRemark) ? ("1".equals(status) ? "同意" : "不同意") : approveRemark);
        record.setApproveBy(user.getUserName());
        record.setApproveName(user.getNickName());
        record.setApproveTime(now);
        approvalMapper.insertApproval(record);

        return rows;
    }

    /**
     * 撤回场地申报（仅本人且仅待审批状态可操作）
     * 
     * @param applyId 申报ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int withdrawApply(Long applyId)
    {
        Apply apply = applyMapper.selectApplyByApplyId(applyId);
        if (apply == null || "2".equals(apply.getDelFlag()))
        {
            throw new ServiceException("申报单不存在");
        }
        if (!"0".equals(apply.getStatus()))
        {
            throw new ServiceException("只有待审批的申报单可以撤回");
        }
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = loginUser.getUser();
        if (!loginUser.getUserId().equals(apply.getUserId()))
        {
            throw new ServiceException("只能撤回自己的申报单");
        }

        Date now = DateUtils.getNowDate();
        Apply upd = new Apply();
        upd.setApplyId(applyId);
        upd.setStatus("3");
        upd.setUpdateBy(user.getUserName());
        upd.setUpdateTime(now);
        int rows = applyMapper.updateApply(upd);

        Approval record = new Approval();
        record.setApplyId(applyId);
        record.setNodeName("申请人撤回");
        record.setResult("2");
        record.setOpinion("申请人主动撤回");
        record.setApproveBy(user.getUserName());
        record.setApproveName(user.getNickName());
        record.setApproveTime(now);
        approvalMapper.insertApproval(record);

        return rows;
    }

    /**
     * 查询场地某天的可预约时段（按 30 分钟切片，标记已占用/已过期）
     * 
     * @param venueId 场地ID
     * @param useDate 使用日期（yyyy-MM-dd）
     * @return 时段列表及场地开放时间
     */
    @Override
    public Map<String, Object> selectVenueSlots(Long venueId, String useDate)
    {
        Venue venue = venueMapper.selectVenueByVenueId(venueId);
        if (venue == null)
        {
            throw new ServiceException("场地不存在");
        }
        Date date = DateUtils.parseDate(useDate);
        if (date == null)
        {
            throw new ServiceException("日期格式不正确");
        }
        LocalTime open = LocalTime.parse(venue.getOpenTime(), TIME_FMT);
        LocalTime close = LocalTime.parse(venue.getCloseTime(), TIME_FMT);
        List<Apply> occupied = applyMapper.selectOccupiedSlots(venueId, date);
        LocalDate useDay = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDateTime now = LocalDateTime.now();

        List<Map<String, Object>> slots = new ArrayList<>();
        for (LocalTime s = open; !s.plusMinutes(SLOT_MINUTES).isAfter(close); s = s.plusMinutes(SLOT_MINUTES))
        {
            LocalTime e = s.plusMinutes(SLOT_MINUTES);
            boolean isOccupied = false;
            for (Apply a : occupied)
            {
                LocalTime as = LocalTime.parse(a.getStartTime(), TIME_FMT);
                LocalTime ae = LocalTime.parse(a.getEndTime(), TIME_FMT);
                if (s.isBefore(ae) && as.isBefore(e))
                {
                    isOccupied = true;
                    break;
                }
            }
            Map<String, Object> item = new HashMap<>();
            item.put("startTime", s.format(TIME_FMT));
            item.put("endTime", e.format(TIME_FMT));
            item.put("occupied", isOccupied);
            item.put("expired", !isOccupied && useDay.atTime(s).isBefore(now));
            slots.add(item);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("venueId", venueId);
        data.put("useDate", useDate);
        data.put("openTime", venue.getOpenTime());
        data.put("closeTime", venue.getCloseTime());
        data.put("slotMinutes", SLOT_MINUTES);
        data.put("slots", slots);
        return data;
    }

    /**
     * 冲突时给出同日同场地的空闲时段建议文本（取前 3 个可用窗口中的第 1 个）
     * 
     * @param venue 场地
     * @param apply 发起冲突的申报
     * @return 建议文本（无可用时段时返回空串）
     */
    private String buildSuggestText(Venue venue, Apply apply)
    {
        LocalTime start = LocalTime.parse(apply.getStartTime(), TIME_FMT);
        LocalTime end = LocalTime.parse(apply.getEndTime(), TIME_FMT);
        int duration = (int) Duration.between(start, end).toMinutes();
        if (duration <= 0)
        {
            duration = SLOT_MINUTES;
        }
        List<String> free = findFreeWindows(venue, apply.getUseDate(), duration);
        if (free.isEmpty())
        {
            return "，当日已无其他空闲时段，请更换日期或场地";
        }
        return "，建议改约 " + String.join(" / ", free);
    }

    /**
     * 在场地开放时间内查找与已占用时段不重叠的空闲窗口（按 30 分钟对齐）
     * 
     * @param venue 场地
     * @param useDate 使用日期
     * @param durationMinutes 所需时长（分钟）
     * @return 最多 3 个空闲窗口（HH:mm-HH:mm）
     */
    private List<String> findFreeWindows(Venue venue, Date useDate, int durationMinutes)
    {
        List<String> result = new ArrayList<>();
        LocalTime open = LocalTime.parse(venue.getOpenTime(), TIME_FMT);
        LocalTime close = LocalTime.parse(venue.getCloseTime(), TIME_FMT);
        List<Apply> occupied = applyMapper.selectOccupiedSlots(venue.getVenueId(), useDate);
        LocalDate today = LocalDate.now();
        LocalDate useDay = useDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalTime now = LocalTime.now();
        int step = Math.max(SLOT_MINUTES, (durationMinutes + SLOT_MINUTES - 1) / SLOT_MINUTES * SLOT_MINUTES);
        for (LocalTime s = open; !s.plusMinutes(durationMinutes).isAfter(close); s = s.plusMinutes(step))
        {
            LocalTime e = s.plusMinutes(durationMinutes);
            if (useDay.isBefore(today))
            {
                break;
            }
            if (useDay.isEqual(today) && !s.isAfter(now))
            {
                continue;
            }
            boolean conflict = false;
            for (Apply a : occupied)
            {
                LocalTime as = LocalTime.parse(a.getStartTime(), TIME_FMT);
                LocalTime ae = LocalTime.parse(a.getEndTime(), TIME_FMT);
                if (s.isBefore(ae) && as.isBefore(e))
                {
                    conflict = true;
                    break;
                }
            }
            if (!conflict)
            {
                result.add(s.format(HM_FMT) + "-" + e.format(HM_FMT));
                if (result.size() >= 3)
                {
                    break;
                }
            }
        }
        return result;
    }

    /**
     * 查询申报统计（首页概览：管理员统计全部，其他角色只统计本人）
     * 
     * @return 统计结果
     */
    @Override
    public Map<String, Object> selectApplyStats()
    {
        boolean admin = SecurityUtils.isAdmin();
        Apply query = new Apply();
        if (!admin)
        {
            query.setUserId(SecurityUtils.getUserId());
        }
        List<Apply> all = applyMapper.selectApplyList(query);
        int pending = 0;
        int passed = 0;
        int rejected = 0;
        int withdrawn = 0;
        Map<Long, Integer> venueCounter = new HashMap<>();
        for (Apply a : all)
        {
            if ("0".equals(a.getStatus()))
            {
                pending++;
            }
            else if ("1".equals(a.getStatus()))
            {
                passed++;
                venueCounter.merge(a.getVenueId(), 1, Integer::sum);
            }
            else if ("2".equals(a.getStatus()))
            {
                rejected++;
            }
            else if ("3".equals(a.getStatus()))
            {
                withdrawn++;
            }
        }

        // 最近 5 条申报（按申报ID倒序）
        List<Apply> recent = new ArrayList<>(all);
        recent.sort((a, b) -> Long.compare(b.getApplyId(), a.getApplyId()));
        if (recent.size() > 5)
        {
            recent = recent.subList(0, 5);
        }

        // 场地名称映射 & 场地使用率 Top5（按已通过次数）
        List<Venue> venues = venueMapper.selectVenueList(new Venue());
        Map<Long, String> venueNameMap = new HashMap<>();
        for (Venue v : venues)
        {
            venueNameMap.put(v.getVenueId(), v.getVenueName());
        }
        List<Map<String, Object>> venueTop = new ArrayList<>();
        venueCounter.entrySet().stream()
                .sorted((x, y) -> Integer.compare(y.getValue(), x.getValue()))
                .limit(5)
                .forEach(e -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("name", venueNameMap.getOrDefault(e.getKey(), String.valueOf(e.getKey())));
                    item.put("count", e.getValue());
                    venueTop.add(item);
                });

        // 最新 3 条通知公告
        List<Map<String, Object>> notices = new ArrayList<>();
        SysNotice noticeQuery = new SysNotice();
        noticeQuery.setStatus("0");
        List<SysNotice> noticeList = sysNoticeMapper.selectNoticeList(noticeQuery);
        for (SysNotice n : noticeList)
        {
            if (notices.size() >= 3)
            {
                break;
            }
            Map<String, Object> item = new HashMap<>();
            item.put("noticeTitle", n.getNoticeTitle());
            item.put("noticeContent", n.getNoticeContent());
            item.put("createTime", n.getCreateTime());
            notices.add(item);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("total", all.size());
        data.put("pending", pending);
        data.put("passed", passed);
        data.put("rejected", rejected);
        data.put("withdrawn", withdrawn);
        data.put("venueCount", venues.size());
        data.put("venueTop", venueTop);
        data.put("recent", recent);
        data.put("notices", notices);
        return data;
    }

    /**
     * 查询场地某月每日占用数量（占用日历）
     * 
     * @param venueId 场地ID
     * @param month 月份（yyyy-MM）
     * @return 场地信息与每日占用列表
     */
    @Override
    public Map<String, Object> selectVenueCalendar(Long venueId, String month)
    {
        Venue venue = venueMapper.selectVenueByVenueId(venueId);
        if (venue == null)
        {
            throw new ServiceException("场地不存在");
        }
        if (StringUtils.isEmpty(month) || !month.matches("\\d{4}-\\d{2}"))
        {
            throw new ServiceException("月份格式不正确");
        }
        List<Map<String, Object>> days = applyMapper.countMonthOccupied(venueId, month);
        Map<String, Object> data = new HashMap<>();
        data.put("venueId", venueId);
        data.put("venueName", venue.getVenueName());
        data.put("month", month);
        data.put("days", days);
        return data;
    }

    /**
     * 查询场地某日占用明细（待审批 + 已通过）
     * 
     * @param venueId 场地ID
     * @param useDate 使用日期（yyyy-MM-dd）
     * @return 申报记录集合
     */
    @Override
    public List<Apply> selectDayOccupied(Long venueId, String useDate)
    {
        Date date = DateUtils.parseDate(useDate);
        if (date == null)
        {
            throw new ServiceException("日期格式不正确");
        }
        return applyMapper.selectDayOccupied(venueId, date);
    }
}
