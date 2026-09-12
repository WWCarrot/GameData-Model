package com.gameinsight.game.mapper;

import com.gameinsight.game.domain.NamedEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface GenreMapper {

    @Select("SELECT id FROM genres WHERE name = #{name}")
    Long findIdByName(String name);

    @Insert("INSERT INTO genres (name) VALUES (#{name})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(NamedEntity genre);
}
