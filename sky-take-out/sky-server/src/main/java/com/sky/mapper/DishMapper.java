package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.entity.Dish;
import org.apache.ibatis.annotations.Mapper;

/**
 * 菜品数据访问层，当前用于校验分类下是否存在菜品
 */
@Mapper
public interface DishMapper extends BaseMapper<Dish> {

}
