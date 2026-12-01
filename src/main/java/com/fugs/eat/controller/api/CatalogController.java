package com.fugs.eat.controller.api;

import com.fugs.eat.common.result.Result;
import com.fugs.eat.entity.Canteen;
import com.fugs.eat.service.DishService;
import com.fugs.eat.vo.StallOptionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 食堂 / 档口级联字典，公开接口（已免登录），供筛选与表单下拉使用。
 */
@Controller
public class CatalogController {

    @Autowired
    private DishService dishService;

    @GetMapping("/api/canteens")
    @ResponseBody
    public Result<List<Canteen>> canteens() {
        return Result.ok(dishService.listCanteens());
    }

    @GetMapping("/api/stalls")
    @ResponseBody
    public Result<List<StallOptionVO>> stalls(@RequestParam(required = false) Integer canteenId) {
        return Result.ok(dishService.listStalls(canteenId));
    }
}
