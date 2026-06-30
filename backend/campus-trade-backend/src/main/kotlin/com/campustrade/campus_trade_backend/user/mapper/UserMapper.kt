package com.campustrade.campus_trade_backend.user.mapper

import com.baomidou.mybatisplus.core.mapper.BaseMapper
import com.campustrade.campus_trade_backend.user.entity.UserEntity
import org.apache.ibatis.annotations.Mapper

@Mapper
interface UserMapper : BaseMapper<UserEntity>
