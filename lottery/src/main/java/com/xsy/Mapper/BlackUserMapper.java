package com.xsy.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xsy.Model.dto.BlackUserModel;
import com.xsy.Model.dto.UserModel;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BlackUserMapper extends BaseMapper<BlackUserModel> {
}
