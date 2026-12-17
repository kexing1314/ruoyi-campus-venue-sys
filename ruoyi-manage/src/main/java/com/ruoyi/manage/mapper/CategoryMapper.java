package com.ruoyi.manage.mapper;

import java.util.List;
import com.ruoyi.manage.domain.Category;

/**
 * 场地分类Mapper接口
 * 
 * @author 王英强
 * @date 2026-12-17
 */
public interface CategoryMapper 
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
     * 删除场地分类
     * 
     * @param categoryId 场地分类主键
     * @return 结果
     */
    public int deleteCategoryByCategoryId(Long categoryId);

    /**
     * 批量删除场地分类
     * 
     * @param categoryIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCategoryByCategoryIds(Long[] categoryIds);
}
