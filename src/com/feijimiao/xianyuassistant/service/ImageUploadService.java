/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.common.ResultObject;

public interface ImageUploadService {
    public ResultObject<String> uploadImage(Long var1, byte[] var2, String var3);

    public ResultObject<String> uploadImageFromUrl(Long var1, String var2);
}

