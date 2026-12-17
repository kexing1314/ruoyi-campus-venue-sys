package com.ruoyi.manage.mapper;

import java.util.List;
import com.ruoyi.manage.domain.Apply;

/**
 * 场地申报单Mapper接口
 * 
 * @author 王英强
 * @date 2026-12-17
 */
public interface ApplyMapper 
{
    /**
     * 查询场地申报单
     * 
     * @param applyId 场地申报单主键
     * @return 场地申报单
     */
    public Apply selectApplyByApplyId(Long applyId);

    /**
     * 查询场地申报单列表
     * 
     * @param apply 场地申报单
     * @return 场地申报单集合
     */
    public List<Apply> selectApplyList(Apply apply);

    /**
     * 新增场地申报单
     * 
     * @param apply 场地申报单
     * @return 结果
     */
    public int insertApply(Apply apply);

    /**
     * 修改场地申报单
     * 
     * @param apply 场地申报单
     * @return 结果
     */
    public int updateApply(Apply apply);

    /**
     * 查询场地在指定日期与目标时段冲突的申报数量（只统计待审批 0 与已通过 1）
     * 
     * @param apply 申报信息（venueId、useDate、startTime、endTime）
     * @return 冲突数量
     */
    public int countConflictApply(Apply apply);

    /**
     * 删除场地申报单
     * 
     * @param applyId 场地申报单主键
     * @return 结果
     */
    public int deleteApplyByApplyId(Long applyId);

    /**
     * 批量删除场地申报单
     * 
     * @param applyIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteApplyByApplyIds(Long[] applyIds);
}
