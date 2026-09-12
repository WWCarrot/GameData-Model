package com.gameinsight.user.mapper;

import com.gameinsight.user.domain.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {

    @Select("SELECT id, username, password_hash, role, created_at, updated_at FROM app_users WHERE id = #{id}")
    User findById(long id);

    @Select("SELECT id, username, password_hash, role, created_at, updated_at FROM app_users WHERE username = #{username}")
    User findByUsername(String username);

    @Insert("""
            INSERT INTO app_users (username, password_hash, role)
            VALUES (#{username}, #{passwordHash}, #{role})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(User user);
}
