/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.core.io.FileSystemResource
 *  org.springframework.core.io.Resource
 *  org.springframework.http.MediaType
 *  org.springframework.http.ResponseEntity
 *  org.springframework.http.ResponseEntity$BodyBuilder
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.feijimiao.xianyuassistant.controller;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.BackupExportReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.BackupExportRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.BackupImportReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.BackupImportRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.BackupModuleRespDTO;
import com.feijimiao.xianyuassistant.service.DataBackupService;
import com.feijimiao.xianyuassistant.service.bo.BackupExportReqBO;
import com.feijimiao.xianyuassistant.service.bo.BackupExportRespBO;
import com.feijimiao.xianyuassistant.service.bo.BackupImportReqBO;
import com.feijimiao.xianyuassistant.service.bo.BackupImportRespBO;
import com.feijimiao.xianyuassistant.service.bo.BackupModuleRespBO;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/backup"})
@CrossOrigin(origins={"*"})
public class DataBackupController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(DataBackupController.class);
    @Autowired
    private DataBackupService dataBackupService;

    @PostMapping(value={"/modules"})
    public ResultObject<List<BackupModuleRespDTO>> getModules() {
        try {
            List<BackupModuleRespBO> boList = this.dataBackupService.getModules();
            ArrayList<BackupModuleRespDTO> result = new ArrayList<BackupModuleRespDTO>();
            for (BackupModuleRespBO bo : boList) {
                BackupModuleRespDTO dto = new BackupModuleRespDTO();
                dto.setModuleKey(bo.getModuleKey());
                dto.setModuleName(bo.getModuleName());
                result.add(dto);
            }
            return ResultObject.success(result);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u5907\u4efd\u6a21\u5757\u5217\u8868\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u5907\u4efd\u6a21\u5757\u5217\u8868\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/export"})
    public ResultObject<BackupExportRespDTO> exportData(@RequestBody BackupExportReqDTO reqDTO) {
        try {
            BackupExportReqBO reqBO = new BackupExportReqBO();
            reqBO.setModules(reqDTO.getModules());
            BackupExportRespBO respBO = this.dataBackupService.exportData(reqBO);
            BackupExportRespDTO respDTO = new BackupExportRespDTO();
            respDTO.setJsonData(respBO.getJsonData());
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u5bfc\u51fa\u5907\u4efd\u6570\u636e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u5bfc\u51fa\u5907\u4efd\u6570\u636e\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/import"})
    public ResultObject<BackupImportRespDTO> importData(@RequestBody BackupImportReqDTO reqDTO) {
        try {
            if (reqDTO == null || reqDTO.getJsonData() == null || reqDTO.getJsonData().trim().isEmpty()) {
                return ResultObject.validateFailed("\u5907\u4efd\u6570\u636e\u4e0d\u80fd\u4e3a\u7a7a");
            }
            BackupImportReqBO reqBO = new BackupImportReqBO();
            reqBO.setJsonData(reqDTO.getJsonData());
            reqBO.setModules(reqDTO.getModules());
            BackupImportRespBO respBO = this.dataBackupService.importData(reqBO);
            BackupImportRespDTO respDTO = new BackupImportRespDTO();
            respDTO.setTotalCount(respBO.getTotalCount());
            respDTO.setSuccessCount(respBO.getSuccessCount());
            respDTO.setFailedModules(respBO.getFailedModules());
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u5bfc\u5165\u5907\u4efd\u6570\u636e\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u5bfc\u5165\u5907\u4efd\u6570\u636e\u5931\u8d25: " + e.getMessage());
        }
    }

    @GetMapping(value={"/log-dates"})
    public ResultObject<List<String>> getLogDates() {
        try {
            Path logDir = Paths.get("logs", new String[0]);
            if (!Files.exists(logDir, new LinkOption[0])) {
                return ResultObject.success(new ArrayList());
            }
            File[] dirs = logDir.toFile().listFiles(File::isDirectory);
            if (dirs == null || dirs.length == 0) {
                return ResultObject.success(new ArrayList());
            }
            ArrayList<String> dates = new ArrayList<String>();
            for (File dir : dirs) {
                String name = dir.getName();
                if (!name.matches("\\d{4}-\\d{2}-\\d{2}")) continue;
                dates.add(name);
            }
            dates.sort(Comparator.reverseOrder());
            return ResultObject.success(dates);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u65e5\u5fd7\u65e5\u671f\u5217\u8868\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u65e5\u5fd7\u65e5\u671f\u5217\u8868\u5931\u8d25: " + e.getMessage());
        }
    }

    @GetMapping(value={"/log-download"})
    public ResponseEntity<Resource> downloadLog(@RequestParam(value="date") String date) {
        try {
            Path logDir = Paths.get("logs", date);
            if (!Files.exists(logDir, new LinkOption[0]) || !Files.isDirectory(logDir, new LinkOption[0])) {
                return ResponseEntity.notFound().build();
            }
            File[] logFiles = logDir.toFile().listFiles((dir, name) -> name.endsWith(".log"));
            if (logFiles == null || logFiles.length == 0) {
                return ResponseEntity.notFound().build();
            }
            Path zipPath = Paths.get("logs", date + ".zip");
            try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipPath.toFile()));){
                for (File logFile : logFiles) {
                    ZipEntry entry = new ZipEntry(logFile.getName());
                    zos.putNextEntry(entry);
                    try (FileInputStream fis = new FileInputStream(logFile);){
                        int len;
                        byte[] buffer = new byte[8192];
                        while ((len = fis.read(buffer)) > 0) {
                            zos.write(buffer, 0, len);
                        }
                    }
                    zos.closeEntry();
                }
            }
            FileSystemResource resource = new FileSystemResource(zipPath);
            return ((ResponseEntity.BodyBuilder)ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).header("Content-Disposition", new String[]{"attachment; filename=\"" + date + ".zip\""})).body((Object)resource);
        }
        catch (Exception e) {
            log.error("\u4e0b\u8f7d\u65e5\u5fd7\u6587\u4ef6\u5931\u8d25: date={}", (Object)date, (Object)e);
            return ResponseEntity.internalServerError().build();
        }
    }
}

