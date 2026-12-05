package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Mapper;

/**
 * 菜品口味数据访问层
 */
@Mapper
public interface DishFlavorMapper extends BaseMapper<DishFlavor> {

}
