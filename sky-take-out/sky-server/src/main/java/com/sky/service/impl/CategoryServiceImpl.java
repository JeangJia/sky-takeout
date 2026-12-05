package com.sky.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.CategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 新增分类
     *
     * @param categoryDTO 分类信息
     */
    @Override
    public void save(CategoryDTO categoryDTO) {
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);
        // 新增分类默认启用
        category.setStatus(StatusConstant.ENABLE);
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        category.setCreateUser(BaseContext.getCurrentId());
        category.setUpdateUser(BaseContext.getCurrentId());

        categoryMapper.insert(category);
    }

    /**
     * 分页查询分类
     *
     * @param categoryPageQueryDTO 查询条件
     * @return 分页结果
     */
    @Override
    public PageResult pageQuery(CategoryPageQueryDTO categoryPageQueryDTO) {
        Page<Category> page = new Page<>(categoryPageQueryDTO.getPage(), categoryPageQueryDTO.getPageSize());

        Page<Category> result = categoryMapper.selectPage(page,
                Wrappers.<Category>lambdaQuery()
                        .like(StringUtils.hasText(categoryPageQueryDTO.getName()),
                                Category::getName, categoryPageQueryDTO.getName())
                        .eq(categoryPageQueryDTO.getType() != null,
                                Category::getType, categoryPageQueryDTO.getType())
                        .orderByDesc(Category::getUpdateTime));

        return new PageResult(result.getTotal(), result.getRecords());
    }

    /**
     * 删除分类，分类下存在菜品或套餐时不允许删除
     *
     * @param id 分类id
     */
    @Override
    public void delete(Long id) {
        Long dishCount = dishMapper.selectCount(
                Wrappers.<Dish>lambdaQuery().eq(Dish::getCategoryId, id));
        if (dishCount != null && dishCount > 0) {
            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_DISH);
        }

        Long setmealCount = setmealMapper.selectCount(
                Wrappers.<Setmeal>lambdaQuery().eq(Setmeal::getCategoryId, id));
        if (setmealCount != null && setmealCount > 0) {
            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_SETMEAL);
        }

        categoryMapper.deleteById(id);
    }

    /**
     * 修改分类
     *
     * @param categoryDTO 分类信息
     */
    @Override
    public void update(CategoryDTO categoryDTO) {
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);
        category.setUpdateTime(LocalDateTime.now());
        category.setUpdateUser(BaseContext.getCurrentId());

        categoryMapper.updateById(category);
    }

    /**
     * 启用或禁用分类
     *
     * @param status 状态，1启用 0禁用
     * @param id     分类id
     */
    @Override
    public void startOrStop(Integer status, Long id) {
        Category category = new Category();
        category.setId(id);
        category.setStatus(status);
        category.setUpdateTime(LocalDateTime.now());
        category.setUpdateUser(BaseContext.getCurrentId());

        categoryMapper.updateById(category);
    }

    /**
     * 根据类型查询分类
     *
     * @param type 类型，1菜品分类 2套餐分类，为空时查询全部
     * @return 分类列表
     */
    @Override
    public List<Category> list(Integer type) {
        return categoryMapper.selectList(
                Wrappers.<Category>lambdaQuery()
                        .eq(type != null, Category::getType, type)
                        .orderByAsc(Category::getSort));
    }
}
