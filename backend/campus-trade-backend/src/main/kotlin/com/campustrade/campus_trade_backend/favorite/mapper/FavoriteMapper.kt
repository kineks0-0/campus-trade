package com.campustrade.campus_trade_backend.favorite.mapper

import com.baomidou.mybatisplus.core.mapper.BaseMapper
import com.campustrade.campus_trade_backend.favorite.entity.FavoriteEntity
import org.apache.ibatis.annotations.Mapper

@Mapper
interface FavoriteMapper : BaseMapper<FavoriteEntity>
