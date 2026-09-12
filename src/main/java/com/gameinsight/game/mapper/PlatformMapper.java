package com.gameinsight.game.mapper;

import com.gameinsight.game.domain.NamedEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PlatformMapper {

    @Select("SELECT id FROM platforms WHERE name = #{name}")
    Long findIdByName(String name);

    @Insert("INSERT INTO platforms (name) VALUES (#{name})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(NamedEntity platform);
}
