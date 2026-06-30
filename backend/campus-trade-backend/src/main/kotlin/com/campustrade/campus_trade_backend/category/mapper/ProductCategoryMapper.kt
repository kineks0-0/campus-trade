package com.campustrade.campus_trade_backend.category.mapper

import com.baomidou.mybatisplus.core.mapper.BaseMapper
import com.campustrade.campus_trade_backend.category.entity.ProductCategoryEntity
import org.apache.ibatis.annotations.Mapper

@Mapper
interface ProductCategoryMapper : BaseMapper<ProductCategoryEntity>
