package com.campustrade.campus_trade_backend.product.mapper

import com.baomidou.mybatisplus.core.mapper.BaseMapper
import com.campustrade.campus_trade_backend.product.entity.ProductEntity
import org.apache.ibatis.annotations.Mapper

@Mapper
interface ProductMapper : BaseMapper<ProductEntity>
