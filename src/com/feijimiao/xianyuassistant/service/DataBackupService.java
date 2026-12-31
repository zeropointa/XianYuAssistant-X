/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.service.bo.BackupExportReqBO;
import com.feijimiao.xianyuassistant.service.bo.BackupExportRespBO;
import com.feijimiao.xianyuassistant.service.bo.BackupImportReqBO;
import com.feijimiao.xianyuassistant.service.bo.BackupImportRespBO;
import com.feijimiao.xianyuassistant.service.bo.BackupModuleRespBO;
import java.util.List;

public interface DataBackupService {
    public List<BackupModuleRespBO> getModules();

    public BackupExportRespBO exportData(BackupExportReqBO var1);

    public BackupImportRespBO importData(BackupImportReqBO var1);
}

