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
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.manage.domain.Approval;
import com.ruoyi.manage.service.IApprovalService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 场地申报审批记录Controller
 * 
 * @author 王英强
 * @date 2026-12-17
 */
@RestController
@RequestMapping("/manage/approval")
public class ApprovalController extends BaseController
{
    @Autowired
    private IApprovalService approvalService;

    /**
     * 查询场地申报审批记录列表
     */
    @PreAuthorize("@ss.hasPermi('manage:approval:list')")
    @GetMapping("/list")
    public TableDataInfo list(Approval approval)
    {
        startPage();
        List<Approval> list = approvalService.selectApprovalList(approval);
        return getDataTable(list);
    }

    /**
     * 导出场地申报审批记录列表
     */
    @PreAuthorize("@ss.hasPermi('manage:approval:export')")
    @Log(title = "场地申报审批记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Approval approval)
    {
        List<Approval> list = approvalService.selectApprovalList(approval);
        ExcelUtil<Approval> util = new ExcelUtil<Approval>(Approval.class);
        util.exportExcel(response, list, "场地申报审批记录数据");
    }

    /**
     * 获取场地申报审批记录详细信息
     */
    @PreAuthorize("@ss.hasPermi('manage:approval:query')")
    @GetMapping(value = "/{approvalId}")
    public AjaxResult getInfo(@PathVariable("approvalId") Long approvalId)
    {
        return success(approvalService.selectApprovalByApprovalId(approvalId));
    }

    /**
     * 新增场地申报审批记录
     */
    @PreAuthorize("@ss.hasPermi('manage:approval:add')")
    @Log(title = "场地申报审批记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Approval approval)
    {
        return toAjax(approvalService.insertApproval(approval));
    }

    /**
     * 修改场地申报审批记录
     */
    @PreAuthorize("@ss.hasPermi('manage:approval:edit')")
    @Log(title = "场地申报审批记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Approval approval)
    {
        return toAjax(approvalService.updateApproval(approval));
    }

    /**
     * 删除场地申报审批记录
     */
    @PreAuthorize("@ss.hasPermi('manage:approval:remove')")
    @Log(title = "场地申报审批记录", businessType = BusinessType.DELETE)
	@DeleteMapping("/{approvalIds}")
    public AjaxResult remove(@PathVariable Long[] approvalIds)
    {
        return toAjax(approvalService.deleteApprovalByApprovalIds(approvalIds));
    }
}
