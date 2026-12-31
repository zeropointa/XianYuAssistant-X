/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 *  org.springframework.web.multipart.MultipartFile
 */
package com.feijimiao.xianyuassistant.controller;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.service.ImageUploadService;
import java.io.IOException;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(value={"/api/image"})
@CrossOrigin(origins={"*"})
public class ImageUploadController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(ImageUploadController.class);
    @Autowired
    private ImageUploadService imageUploadService;

    @PostMapping(value={"/upload"})
    public ResultObject<String> uploadImage(@RequestParam(value="accountId") Long accountId, @RequestParam(value="file") MultipartFile file) {
        try {
            String contentType;
            if (file.isEmpty()) {
                return ResultObject.failed("\u6587\u4ef6\u4e0d\u80fd\u4e3a\u7a7a");
            }
            String filename = file.getOriginalFilename();
            if (filename == null || filename.isEmpty()) {
                filename = "image.jpg";
            }
            if ((contentType = file.getContentType()) == null || !contentType.startsWith("image/")) {
                return ResultObject.failed("\u53ea\u80fd\u4e0a\u4f20\u56fe\u7247\u6587\u4ef6");
            }
            if (file.getSize() > 0xA00000L) {
                return ResultObject.failed("\u56fe\u7247\u5927\u5c0f\u4e0d\u80fd\u8d85\u8fc710MB");
            }
            byte[] imageData = file.getBytes();
            return this.imageUploadService.uploadImage(accountId, imageData, filename);
        }
        catch (IOException e) {
            log.error("\u8bfb\u53d6\u6587\u4ef6\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u8bfb\u53d6\u6587\u4ef6\u5931\u8d25: " + e.getMessage());
        }
        catch (Exception e) {
            log.error("\u4e0a\u4f20\u56fe\u7247\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u4e0a\u4f20\u56fe\u7247\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/uploadFromUrl"})
    public ResultObject<String> uploadImageFromUrl(@RequestParam(value="accountId") Long accountId, @RequestParam(value="imageUrl") String imageUrl) {
        try {
            return this.imageUploadService.uploadImageFromUrl(accountId, imageUrl);
        }
        catch (Exception e) {
            log.error("\u4eceURL\u4e0a\u4f20\u56fe\u7247\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u4eceURL\u4e0a\u4f20\u56fe\u7247\u5931\u8d25: " + e.getMessage());
        }
    }
}

