package com.ai.mapper;

import com.ai.dto.UserQuery;
import com.ai.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    User findByUsername(@Param("username") String username);
    User findByAccount(@Param("account") String account);
    IPage<User> selectUsersByQuery(Page<User> page, @Param("query") UserQuery query);
}
