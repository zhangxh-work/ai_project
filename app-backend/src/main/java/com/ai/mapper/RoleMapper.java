package com.ai.mapper;

import com.ai.entity.Role;
import com.ai.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RoleMapper extends BaseMapper<Role> {

    @Delete("DELETE FROM sys_role_menu WHERE role_id = #{roleId}")
    void deleteRoleMenus(@Param("roleId") Long roleId);

    @Insert("<script>" +
            "INSERT INTO sys_role_menu (role_id, menu_id) VALUES " +
            "<foreach collection='menuIds' item='menuId' separator=','>" +
            "(#{roleId}, #{menuId})" +
            "</foreach>" +
            "</script>")
    void insertRoleMenus(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);

    @Select("SELECT m.* FROM sys_menu m " +
            "INNER JOIN sys_role_menu rm ON m.id = rm.menu_id " +
            "WHERE rm.role_id = #{roleId}")
    List<com.ai.entity.Menu> selectMenusByRoleId(@Param("roleId") Long roleId);

    IPage<User> selectRoleUsers(Page<User> page, @Param("roleId") Long roleId);
    IPage<User> selectAvailableUsers(Page<User> page, @Param("roleId") Long roleId, @Param("username") String username, @Param("account") String account);
    void insertUserRole(@Param("roleId") Long roleId, @Param("userId") Long userId);
    void deleteUserRole(@Param("roleId") Long roleId, @Param("userId") Long userId);
    List<Role> selectRolesByUserId(@Param("userId") Long userId);

    @Select("<script>" +
            "SELECT DISTINCT m.* FROM sys_menu m " +
            "INNER JOIN sys_role_menu rm ON m.id = rm.menu_id " +
            "WHERE rm.role_id IN " +
            "<foreach collection='roleIds' item='roleId' open='(' separator=',' close=')'>" +
            "#{roleId}" +
            "</foreach>" +
            "</script>")
    List<com.ai.entity.Menu> selectMenusByRoleIds(@Param("roleIds") List<Long> roleIds);
}