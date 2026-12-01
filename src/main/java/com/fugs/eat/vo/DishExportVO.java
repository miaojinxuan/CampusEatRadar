package com.fugs.eat.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 菜品 Excel 导出：列名与顺序和后台列表保持一致。
 */
public class DishExportVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ExcelProperty("菜品ID")
    @ColumnWidth(10)
    private Long id;

    @ExcelProperty("菜品名称")
    @ColumnWidth(20)
    private String name;

    @ExcelProperty("食堂")
    @ColumnWidth(14)
    private String canteenName;

    @ExcelProperty("档口")
    @ColumnWidth(18)
    private String stallName;

    @ExcelProperty("楼层")
    @ColumnWidth(8)
    private Integer floorNo;

    @ExcelProperty("价格(元)")
    @ColumnWidth(10)
    private BigDecimal price;

    @ExcelProperty("餐次")
    @ColumnWidth(10)
    private String mealTypeDesc;

    @ExcelProperty("荤素")
    @ColumnWidth(10)
    private String meatTypeDesc;

    @ExcelProperty("辣度")
    @ColumnWidth(10)
    private String spicyDesc;

    @ExcelProperty("均分")
    @ColumnWidth(10)
    private BigDecimal avgScore;

    @ExcelProperty("口碑分")
    @ColumnWidth(10)
    private BigDecimal bayesScore;

    @ExcelProperty("评价数")
    @ColumnWidth(10)
    private Integer scoreCnt;

    @ExcelProperty("状态")
    @ColumnWidth(10)
    private String statusDesc;

    public static DishExportVO from(DishCardVO card) {
        DishExportVO vo = new DishExportVO();
        vo.setId(card.getId());
        vo.setName(card.getName());
        vo.setCanteenName(card.getCanteenName());
        vo.setStallName(card.getStallName());
        vo.setFloorNo(card.getFloorNo());
        vo.setPrice(card.getPrice());
        vo.setMealTypeDesc(card.getMealTypeDesc());
        vo.setMeatTypeDesc(card.getMeatTypeDesc());
        vo.setSpicyDesc(card.getSpicyDesc());
        vo.setAvgScore(card.getAvgScore());
        vo.setBayesScore(card.getBayesScore());
        vo.setScoreCnt(card.getScoreCnt());
        vo.setStatusDesc(card.getStatusDesc());
        return vo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCanteenName() {
        return canteenName;
    }

    public void setCanteenName(String canteenName) {
        this.canteenName = canteenName;
    }

    public String getStallName() {
        return stallName;
    }

    public void setStallName(String stallName) {
        this.stallName = stallName;
    }

    public Integer getFloorNo() {
        return floorNo;
    }

    public void setFloorNo(Integer floorNo) {
        this.floorNo = floorNo;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getMealTypeDesc() {
        return mealTypeDesc;
    }

    public void setMealTypeDesc(String mealTypeDesc) {
        this.mealTypeDesc = mealTypeDesc;
    }

    public String getMeatTypeDesc() {
        return meatTypeDesc;
    }

    public void setMeatTypeDesc(String meatTypeDesc) {
        this.meatTypeDesc = meatTypeDesc;
    }

    public String getSpicyDesc() {
        return spicyDesc;
    }

    public void setSpicyDesc(String spicyDesc) {
        this.spicyDesc = spicyDesc;
    }

    public BigDecimal getAvgScore() {
        return avgScore;
    }

    public void setAvgScore(BigDecimal avgScore) {
        this.avgScore = avgScore;
    }

    public BigDecimal getBayesScore() {
        return bayesScore;
    }

    public void setBayesScore(BigDecimal bayesScore) {
        this.bayesScore = bayesScore;
    }

    public Integer getScoreCnt() {
        return scoreCnt;
    }

    public void setScoreCnt(Integer scoreCnt) {
        this.scoreCnt = scoreCnt;
    }

    public String getStatusDesc() {
        return statusDesc;
    }

    public void setStatusDesc(String statusDesc) {
        this.statusDesc = statusDesc;
    }
}
