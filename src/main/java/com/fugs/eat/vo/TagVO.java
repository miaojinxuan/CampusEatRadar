package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 标签展示对象。targetId 仅用于列表批量查询时回填归属对象，不落库。
 */
@Data
public class TagVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private Integer scope;
    private String scopeDesc;
    private Integer status;
    private String statusDesc;
    private Integer useCount;
    private Integer hotScore;
    /** 批量查询时表示该标签所属的 target_id，单对象查询时为 null。 */
    private Long targetId;
}
