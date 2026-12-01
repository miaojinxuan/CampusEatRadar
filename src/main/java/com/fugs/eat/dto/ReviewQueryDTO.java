package com.fugs.eat.dto;

/**
 * 后台审核队列查询：状态 + 分页。
 */
public class ReviewQueryDTO {

    private Integer status;
    /** 审核来源：1自动 2人工 3申诉 4抽样，null 查全部 */
    private Integer source;
    private int pageNum = 1;
    private int pageSize = 10;

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getSource() {
        return source;
    }

    public void setSource(Integer source) {
        this.source = source;
    }

    public int getPageNum() {
        return pageNum;
    }

    public void setPageNum(int pageNum) {
        this.pageNum = pageNum;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
}
