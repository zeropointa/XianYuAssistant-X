/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.validation.constraints.NotNull
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Generated;

public class KamiBatchImportReqDTO {
    @NotNull(message="\u5361\u5bc6\u914d\u7f6eID\u4e0d\u80fd\u4e3a\u7a7a")
    private @NotNull(message="\u5361\u5bc6\u914d\u7f6eID\u4e0d\u80fd\u4e3a\u7a7a") Long kamiConfigId;
    @NotNull(message="\u95f2\u9c7c\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a")
    private @NotNull(message="\u95f2\u9c7c\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a") Long xianyuAccountId;
    private String kamiContents;

    @Generated
    public KamiBatchImportReqDTO() {
    }

    @Generated
    public Long getKamiConfigId() {
        return this.kamiConfigId;
    }

    @Generated
    public Long getXianyuAccountId() {
        return this.xianyuAccountId;
    }

    @Generated
    public String getKamiContents() {
        return this.kamiContents;
    }

    @Generated
    public void setKamiConfigId(Long kamiConfigId) {
        this.kamiConfigId = kamiConfigId;
    }

    @Generated
    public void setXianyuAccountId(Long xianyuAccountId) {
        this.xianyuAccountId = xianyuAccountId;
    }

    @Generated
    public void setKamiContents(String kamiContents) {
        this.kamiContents = kamiContents;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof KamiBatchImportReqDTO)) {
            return false;
        }
        KamiBatchImportReqDTO other = (KamiBatchImportReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$kamiConfigId = this.getKamiConfigId();
        Long other$kamiConfigId = other.getKamiConfigId();
        if (this$kamiConfigId == null ? other$kamiConfigId != null : !((Object)this$kamiConfigId).equals(other$kamiConfigId)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
            return false;
        }
        String this$kamiContents = this.getKamiContents();
        String other$kamiContents = other.getKamiContents();
        return !(this$kamiContents == null ? other$kamiContents != null : !this$kamiContents.equals(other$kamiContents));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof KamiBatchImportReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $kamiConfigId = this.getKamiConfigId();
        result = result * 59 + ($kamiConfigId == null ? 43 : ((Object)$kamiConfigId).hashCode());
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        String $kamiContents = this.getKamiContents();
        result = result * 59 + ($kamiContents == null ? 43 : $kamiContents.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "KamiBatchImportReqDTO(kamiConfigId=" + this.getKamiConfigId() + ", xianyuAccountId=" + this.getXianyuAccountId() + ", kamiContents=" + this.getKamiContents() + ")";
    }
}

