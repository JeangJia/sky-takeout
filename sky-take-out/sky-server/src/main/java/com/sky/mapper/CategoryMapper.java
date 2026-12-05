package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.entity.Category;
import org.apache.ibatis.annotations.Mapper;

/**
 * 分类数据访问层，继承 BaseMapper 获得单表 CRUD 能力
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

}
