package com.gameinsight.game.mapper;

import com.gameinsight.game.domain.NamedEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface TagMapper {

    @Select("SELECT id FROM tags WHERE name = #{name}")
    Long findIdByName(String name);

    @Insert("INSERT INTO tags (name) VALUES (#{name})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(NamedEntity tag);
}
