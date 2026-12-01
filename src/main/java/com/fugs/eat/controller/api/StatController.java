package com.fugs.eat.controller.api;

import com.fugs.eat.common.result.Result;
import com.fugs.eat.service.StatService;
import com.fugs.eat.vo.CanteenStatVO;
import com.fugs.eat.vo.PickTopVO;
import com.fugs.eat.vo.ScoreDistVO;
import com.fugs.eat.vo.TrendVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 图表数据 JSON 接口，多数路径在 /api/stat/**，需登录；
 * 仅 /api/dish/{id}/scoreDist 因 /api/dish/** 免登录而公开。
 */
@RestController
public class StatController {

    @Autowired
    private StatService statService;

    @GetMapping("/api/stat/canteenAvg")
    public Result<List<CanteenStatVO>> canteenAvg() {
        return Result.ok(statService.canteenAvg());
    }

    @GetMapping("/api/stat/trend")
    public Result<List<TrendVO>> trend() {
        return Result.ok(statService.trend());
    }

    @GetMapping("/api/stat/pickTop")
    public Result<List<PickTopVO>> pickTop(@RequestParam(defaultValue = "10") int limit) {
        return Result.ok(statService.pickTop(limit));
    }

    /** 复用 M2 约定的评分分布路径，避免另造接口。 */
    @GetMapping("/api/dish/{id}/scoreDist")
    public Result<List<ScoreDistVO>> scoreDist(@PathVariable Long id) {
        return Result.ok(statService.scoreDist(id));
    }
}
