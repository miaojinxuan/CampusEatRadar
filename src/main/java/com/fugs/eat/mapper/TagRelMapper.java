package com.fugs.eat.mapper;

import com.fugs.eat.entity.TagRel;
import com.fugs.eat.vo.TagVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 标签与业务对象的多态关联。
 */
public interface TagRelMapper {

    int insert(TagRel rel);

    int deleteByTagId(@Param("tagId") Long tagId);

    /** 清空某个业务对象的全部标签，供 syncTags 整体替换。 */
    int deleteByTarget(@Param("targetType") int targetType,
                       @Param("targetId") Long targetId);

    int countByTagId(@Param("tagId") Long tagId);

    List<TagRel> selectByTagId(@Param("tagId") Long tagId);

    List<TagVO> selectTagsByTarget(@Param("targetType") int targetType,
                                   @Param("targetId") Long targetId);

    /** 批量查询多个对象的标签，TagVO.targetId 回填归属对象。 */
    List<TagVO> selectTagsByTargets(@Param("targetType") int targetType,
                                    @Param("targetIds") List<Long> targetIds);
}
