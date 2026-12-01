package com.fugs.eat.mapper;

import com.fugs.eat.entity.Tag;
import com.fugs.eat.vo.TagHotStatVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 标签字典与热门统计。
 */
public interface TagMapper {

    int insert(Tag tag);

    Tag selectById(@Param("id") Long id);

    Tag selectByScopeAndName(@Param("scope") Integer scope,
                             @Param("normalizedName") String normalizedName);

    List<Tag> selectEnabled(@Param("scope") Integer scope);

    List<Tag> selectHot(@Param("limit") int limit);

    List<Tag> selectAll();

    List<Tag> selectAdminList(@Param("status") Integer status);

    int countPending();

    int updateName(@Param("id") Long id,
                   @Param("name") String name,
                   @Param("normalizedName") String normalizedName);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int updateUseCount(@Param("id") Long id, @Param("useCount") int useCount);

    int incrementUseCount(@Param("id") Long id, @Param("delta") int delta);

    int updateHotScore(@Param("id") Long id, @Param("hotScore") int hotScore);

    int deleteById(@Param("id") Long id);

    /** 近 7 天每个标签的新增关联数。 */
    List<TagHotStatVO> selectRecentUsage();
}
