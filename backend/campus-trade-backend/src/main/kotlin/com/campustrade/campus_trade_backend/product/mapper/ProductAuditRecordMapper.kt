package com.campustrade.campus_trade_backend.product.mapper

import com.baomidou.mybatisplus.core.mapper.BaseMapper
import com.campustrade.campus_trade_backend.product.entity.ProductAuditRecordEntity
import org.apache.ibatis.annotations.Mapper

@Mapper
interface ProductAuditRecordMapper : BaseMapper<ProductAuditRecordEntity>
