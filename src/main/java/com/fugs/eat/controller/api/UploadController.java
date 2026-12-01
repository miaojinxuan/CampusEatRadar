package com.fugs.eat.controller.api;

import com.fugs.eat.service.UploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

/**
 * 上传图片读取，GET /upload/{year}/{month}/{name}，公开（已免登录）。
 * 文件名白名单 + 根目录校验避免路径穿越；直接流式返回 JPEG，允许浏览器缓存 30 天。
 */
@Controller
public class UploadController {

    @Autowired
    private UploadService uploadService;

    @GetMapping("/upload/{year}/{month}/{name:.+}")
    public ResponseEntity<Resource> image(@PathVariable String year,
                                          @PathVariable String month,
                                          @PathVariable String name) {
        Path file = uploadService.load(year, month, name);
        if (file == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.maxAge(30, TimeUnit.DAYS).cachePublic())
                .body(new FileSystemResource(file));
    }
}
