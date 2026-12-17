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
import com.ruoyi.manage.domain.Venue;
import com.ruoyi.manage.service.IVenueService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 场地信息Controller
 * 
 * @author 王英强
 * @date 2026-12-17
 */
@RestController
@RequestMapping("/manage/venue")
public class VenueController extends BaseController
{
    @Autowired
    private IVenueService venueService;

    /**
     * 查询场地信息列表
     */
    @PreAuthorize("@ss.hasPermi('manage:venue:list')")
    @GetMapping("/list")
    public TableDataInfo list(Venue venue)
    {
        startPage();
        List<Venue> list = venueService.selectVenueList(venue);
        return getDataTable(list);
    }

    /**
     * 导出场地信息列表
     */
    @PreAuthorize("@ss.hasPermi('manage:venue:export')")
    @Log(title = "场地信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Venue venue)
    {
        List<Venue> list = venueService.selectVenueList(venue);
        ExcelUtil<Venue> util = new ExcelUtil<Venue>(Venue.class);
        util.exportExcel(response, list, "场地信息数据");
    }

    /**
     * 获取场地信息详细信息
     */
    @PreAuthorize("@ss.hasPermi('manage:venue:query')")
    @GetMapping(value = "/{venueId}")
    public AjaxResult getInfo(@PathVariable("venueId") Long venueId)
    {
        return success(venueService.selectVenueByVenueId(venueId));
    }

    /**
     * 新增场地信息
     */
    @PreAuthorize("@ss.hasPermi('manage:venue:add')")
    @Log(title = "场地信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Venue venue)
    {
        return toAjax(venueService.insertVenue(venue));
    }

    /**
     * 修改场地信息
     */
    @PreAuthorize("@ss.hasPermi('manage:venue:edit')")
    @Log(title = "场地信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Venue venue)
    {
        return toAjax(venueService.updateVenue(venue));
    }

    /**
     * 删除场地信息
     */
    @PreAuthorize("@ss.hasPermi('manage:venue:remove')")
    @Log(title = "场地信息", businessType = BusinessType.DELETE)
	@DeleteMapping("/{venueIds}")
    public AjaxResult remove(@PathVariable Long[] venueIds)
    {
        return toAjax(venueService.deleteVenueByVenueIds(venueIds));
    }
}
