package com.ruoyi.manage.service;

import java.util.List;
import com.ruoyi.manage.domain.Category;

/**
 * 场地分类Service接口
 * 
 * @author 王英强
 * @date 2026-12-17
 */
public interface ICategoryService 
{
    /**
     * 查询场地分类
     * 
     * @param categoryId 场地分类主键
     * @return 场地分类
     */
    public Category selectCategoryByCategoryId(Long categoryId);

    /**
     * 查询场地分类列表
     * 
     * @param category 场地分类
     * @return 场地分类集合
     */
    public List<Category> selectCategoryList(Category category);

    /**
     * 新增场地分类
     * 
     * @param category 场地分类
     * @return 结果
     */
    public int insertCategory(Category category);

    /**
     * 修改场地分类
     * 
     * @param category 场地分类
     * @return 结果
     */
    public int updateCategory(Category category);

    /**
     * 批量删除场地分类
     * 
     * @param categoryIds 需要删除的场地分类主键集合
     * @return 结果
     */
    public int deleteCategoryByCategoryIds(Long[] categoryIds);

    /**
     * 删除场地分类信息
     * 
     * @param categoryId 场地分类主键
     * @return 结果
     */
    public int deleteCategoryByCategoryId(Long categoryId);
}
