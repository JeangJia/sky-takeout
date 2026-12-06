package com.sky.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Category;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.entity.SetmealDish;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional // 开启事务
@Slf4j
public class DishServiceImpl implements DishService {

    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private SetmealDishMapper setmealDishMapper;

    /**
     * 保存菜品
     *
     * @param dishDTO 菜品信息
     */
    @Override
    public void saveWithFlavor(DishDTO dishDTO) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        dishMapper.insert(dish);

        // 保存菜品口味
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && !flavors.isEmpty()) {
            for (DishFlavor flavor : flavors) {
                flavor.setDishId(dish.getId());
                dishFlavorMapper.insert(flavor);
            }
        }
    }

    /**
     * 菜品分页查询
     *
     * @param dishPageQueryDTO 查询条件
     * @return 分页结果
     */
    @Override
    public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO) {
        Page<Dish> page = new Page<>(dishPageQueryDTO.getPage(), dishPageQueryDTO.getPageSize());

        Page<Dish> result = dishMapper.selectPage(page,
                Wrappers.<Dish>lambdaQuery()
                        .like(StringUtils.hasText(dishPageQueryDTO.getName()),
                                Dish::getName, dishPageQueryDTO.getName())
                        .eq(dishPageQueryDTO.getCategoryId() != null,
                                Dish::getCategoryId, dishPageQueryDTO.getCategoryId())
                        .eq(dishPageQueryDTO.getStatus() != null,
                                Dish::getStatus, dishPageQueryDTO.getStatus())
                        .orderByDesc(Dish::getUpdateTime));

        // 批量查询分类名称，避免逐条查造成 N+1
        List<Dish> records = result.getRecords();
        Set<Long> categoryIds = records.stream()
                .map(Dish::getCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, String> categoryNameMap = new HashMap<>();
        if (!categoryIds.isEmpty()) {
            categoryMapper.selectBatchIds(categoryIds)
                    .forEach(category -> categoryNameMap.put(category.getId(), category.getName()));
        }

        // 组装 DishVO，填充分类名称
        List<DishVO> voList = records.stream().map(dish -> {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(dish, dishVO);
            dishVO.setCategoryName(categoryNameMap.get(dish.getCategoryId()));
            return dishVO;
        }).collect(Collectors.toList());

        return new PageResult(result.getTotal(), voList);
    }

    /**
     * 根据 id 查询菜品及其口味
     *
     * @param id 菜品id
     * @return 菜品信息
     */
    @Override
    public DishVO getByIdWithFlavor(Long id) {
        Dish dish = dishMapper.selectById(id);
        if (dish == null) {
            return null;
        }

        DishVO dishVO = new DishVO();
        BeanUtils.copyProperties(dish, dishVO);

        // 查询菜品口味
        List<DishFlavor> flavors = dishFlavorMapper.selectList(
                Wrappers.<DishFlavor>lambdaQuery().eq(DishFlavor::getDishId, id));
        dishVO.setFlavors(flavors);

        // 填充分类名称
        Category category = categoryMapper.selectById(dish.getCategoryId());
        if (category != null) {
            dishVO.setCategoryName(category.getName());
        }
        return dishVO;
    }

    /**
     * 批量删除菜品
     *
     * @param ids
     */
    @Override
    public void deleteBatchByIds(List<Long> ids) {
        log.info("批量删除菜品：{}", ids);
        for (Long id : ids) {
            Dish dish = dishMapper.selectById(id);
            if (dish == null) {
                continue;
            }
            // 起售中的菜品不能删除
            if (StatusConstant.ENABLE.equals(dish.getStatus())) {
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
            // 检查菜品是否被套餐引用
            Long count = setmealDishMapper.selectCount(
                    Wrappers.<SetmealDish>lambdaQuery().eq(SetmealDish::getDishId, id));
            if (count > 0) {
                throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
            }
            // 删除菜品口味
            dishFlavorMapper.delete(Wrappers.<DishFlavor>lambdaQuery().eq(DishFlavor::getDishId, id));
            // 删除菜品
            dishMapper.deleteById(id);
        }
    }

    /**
     * 更新菜品信息及其口味
     *
     * @param dishDTO
     */
    @Override
    public void updateByIdWithFlavor(DishDTO dishDTO) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        dishMapper.updateById(dish);

        // 删除原有口味数据
        dishFlavorMapper.delete(Wrappers.<DishFlavor>lambdaQuery()
                .eq(DishFlavor::getDishId, dishDTO.getId()));

        // 重新插入口味数据
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && !flavors.isEmpty()) {
            for (DishFlavor flavor : flavors) {
                flavor.setDishId(dishDTO.getId());
                dishFlavorMapper.insert(flavor);
            }
        }
    }


}
