package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.entity.Setmeal;
import org.apache.ibatis.annotations.Mapper;

/**
 * 套餐数据访问层，当前用于校验分类下是否存在套餐
 */
@Mapper
public interface SetmealMapper extends BaseMapper<Setmeal> {

}
