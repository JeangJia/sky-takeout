package com.sky.service;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.vo.DishVO;

import java.util.List;

public interface DishService {

    /**
     * 保存菜品信息及其口味
     *
     * @param dishDTO 菜品信息
     */
    void saveWithFlavor(DishDTO dishDTO);

    /**
     * 菜品分页查询
     *
     * @param dishPageQueryDTO 查询条件
     * @return 分页结果
     */
    PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO);

    /**
     * 根据 id 查询菜品及其口味
     *
     * @param id 菜品id
     * @return 菜品信息
     */
    DishVO getByIdWithFlavor(Long id);

    /**
     * 批量删除菜品
     *
     * @param ids
     */
    void deleteBatchByIds(List<Long> ids);

    /**
     * 更新菜品信息及其口味
     *
     * @param dishDTO
     */
    void updateByIdWithFlavor(DishDTO dishDTO);
}
