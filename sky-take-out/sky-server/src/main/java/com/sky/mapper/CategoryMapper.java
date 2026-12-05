package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.sky.annotation.AutoFill;
import com.sky.entity.Category;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 分类数据访问层，继承 BaseMapper 获得单表 CRUD 能力
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    /**
     * 新增分类，自动填充创建时间、更新时间与操作人
     *
     * @param entity 分类实体
     * @return 影响行数
     */
    @Override
    @AutoFill(OperationType.INSERT)
    int insert(Category entity);

    /**
     * 按主键更新分类，自动填充更新时间与操作人
     *
     * @param entity 分类实体
     * @return 影响行数
     */
    @Override
    @AutoFill(OperationType.UPDATE)
    int updateById(@Param(Constants.ENTITY) Category entity);
}
