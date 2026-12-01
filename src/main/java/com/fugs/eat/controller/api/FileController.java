package com.fugs.eat.controller.api;

import com.fugs.eat.common.result.Result;
import com.fugs.eat.service.UploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.Map;

/**
 * 图片上传接口（需登录），POST /api/upload，返回 JSON 中的访问 URL。
 * UploadService 会校验大小与魔数、重新编码去 EXIF，并把文件落到外部目录。
 */
@Controller
@RequestMapping("/api")
public class FileController {

    @Autowired
    private UploadService uploadService;

    @PostMapping("/upload")
    @ResponseBody
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        String url = uploadService.store(file);
        return Result.ok(Collections.singletonMap("url", url));
    }
}
