package com.fugs.eat.controller.api;

import com.fugs.eat.common.result.Result;
import com.fugs.eat.service.DishService;
import com.fugs.eat.vo.DishCardVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 菜品相关 JSON 接口；/api/dish/** 在 spring-mvc.xml 中免登录，只读公开数据。
 */
@RestController
public class DishApiController {

    @Autowired
    private DishService dishService;

    /** 相似菜品：共享标签优先，其次同档口；limit 默认 4，最多 8。 */
    @GetMapping("/api/dish/{id}/similar")
    public Result<List<DishCardVO>> similar(@PathVariable Long id,
                                            @RequestParam(defaultValue = "4") int limit) {
        return Result.ok(dishService.similar(id, limit));
    }
}
