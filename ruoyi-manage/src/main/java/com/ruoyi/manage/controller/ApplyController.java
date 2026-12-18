package com.ruoyi.manage.controller;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.manage.domain.Apply;
import com.ruoyi.manage.service.IApplyService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 场地申报单Controller
 * 
 * @author 王英强
 * @date 2026-12-17
 */
@RestController
@RequestMapping("/manage/apply")
public class ApplyController extends BaseController
{
    @Autowired
    private IApplyService applyService;

    /**
     * 查询场地申报单列表
     */
    @PreAuthorize("@ss.hasPermi('manage:apply:list')")
    @GetMapping("/list")
    public TableDataInfo list(Apply apply)
    {
        startPage();
        // 非管理员只能看到自己的申报
        if (!SecurityUtils.isAdmin())
        {
            apply.setUserId(SecurityUtils.getUserId());
        }
        List<Apply> list = applyService.selectApplyList(apply);
        return getDataTable(list);
    }

    /**
     * 导出场地申报单列表
     */
    @PreAuthorize("@ss.hasPermi('manage:apply:export')")
    @Log(title = "场地申报单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Apply apply)
    {
        List<Apply> list = applyService.selectApplyList(apply);
        ExcelUtil<Apply> util = new ExcelUtil<Apply>(Apply.class);
        util.exportExcel(response, list, "场地申报单数据");
    }

    /**
     * 获取场地申报单详细信息
     */
    @PreAuthorize("@ss.hasPermi('manage:apply:query')")
    @GetMapping(value = "/{applyId}")
    public AjaxResult getInfo(@PathVariable("applyId") Long applyId)
    {
        return success(applyService.selectApplyByApplyId(applyId));
    }

    /**
     * 新增场地申报单
     */
    @PreAuthorize("@ss.hasPermi('manage:apply:add')")
    @Log(title = "场地申报单", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Apply apply)
    {
        return toAjax(applyService.insertApply(apply));
    }

    /**
     * 提交场地申报
     */
    @PreAuthorize("@ss.hasPermi('manage:apply:add')")
    @Log(title = "场地申报单", businessType = BusinessType.INSERT)
    @PostMapping("/submit")
    public AjaxResult submit(@RequestBody Apply apply)
    {
        return toAjax(applyService.submitApply(apply));
    }

    /**
     * 查询我的场地申报列表
     */
    @PreAuthorize("@ss.hasPermi('manage:apply:list')")
    @GetMapping("/my/list")
    public TableDataInfo myList(Apply apply)
    {
        startPage();
        apply.setUserId(SecurityUtils.getUserId());
        List<Apply> list = applyService.selectApplyList(apply);
        return getDataTable(list);
    }

    /**
     * 查询申报统计（首页概览）
     */
    @PreAuthorize("@ss.hasPermi('manage:apply:list')")
    @GetMapping("/stats")
    public AjaxResult stats()
    {
        return success(applyService.selectApplyStats());
    }

    /**
     * 查询场地某天的可预约时段（30 分钟切片，标记已占用/已过期）
     */
    @PreAuthorize("@ss.hasPermi('manage:apply:query')")
    @GetMapping("/slots")
    public AjaxResult slots(@RequestParam("venueId") Long venueId, @RequestParam("useDate") String useDate)
    {
        return success(applyService.selectVenueSlots(venueId, useDate));
    }

    /**
     * 查询场地某月每日占用数量（占用日历）
     */
    @PreAuthorize("@ss.hasPermi('manage:apply:list')")
    @GetMapping("/calendar")
    public AjaxResult calendar(@RequestParam("venueId") Long venueId, @RequestParam("month") String month)
    {
        return success(applyService.selectVenueCalendar(venueId, month));
    }

    /**
     * 查询场地某日占用明细
     */
    @PreAuthorize("@ss.hasPermi('manage:apply:list')")
    @GetMapping("/day")
    public AjaxResult day(@RequestParam("venueId") Long venueId, @RequestParam("useDate") String useDate)
    {
        return success(applyService.selectDayOccupied(venueId, useDate));
    }

    /**
     * 审批场地申报（通过 / 驳回）
     */
    @PreAuthorize("@ss.hasPermi('manage:apply:edit')")
    @Log(title = "场地申报单", businessType = BusinessType.UPDATE)
    @PutMapping("/approve")
    public AjaxResult approve(@RequestBody Apply apply)
    {
        return toAjax(applyService.approveApply(apply.getApplyId(), apply.getStatus(), apply.getApproveRemark()));
    }

    /**
     * 撤回场地申报
     */
    @PreAuthorize("@ss.hasPermi('manage:apply:remove')")
    @Log(title = "场地申报单", businessType = BusinessType.UPDATE)
    @PutMapping("/withdraw/{applyId}")
    public AjaxResult withdraw(@PathVariable("applyId") Long applyId)
    {
        return toAjax(applyService.withdrawApply(applyId));
    }

    /**
     * 修改场地申报单
     */
    @PreAuthorize("@ss.hasPermi('manage:apply:edit')")
    @Log(title = "场地申报单", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Apply apply)
    {
        return toAjax(applyService.updateApply(apply));
    }

    /**
     * 删除场地申报单
     */
    @PreAuthorize("@ss.hasPermi('manage:apply:remove')")
    @Log(title = "场地申报单", businessType = BusinessType.DELETE)
	@DeleteMapping("/{applyIds}")
    public AjaxResult remove(@PathVariable Long[] applyIds)
    {
        return toAjax(applyService.deleteApplyByApplyIds(applyIds));
    }
}
