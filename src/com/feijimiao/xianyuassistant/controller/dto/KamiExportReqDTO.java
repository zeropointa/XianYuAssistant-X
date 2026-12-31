/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class KamiExportReqDTO {
    private Long xianyuAccountId;
    private Long kamiConfigId;
    private Boolean includeUnused;
    private Boolean includeUsed;

    @Generated
    public KamiExportReqDTO() {
    }

    @Generated
    public Long getXianyuAccountId() {
        return this.xianyuAccountId;
    }

    @Generated
    public Long getKamiConfigId() {
        return this.kamiConfigId;
    }

    @Generated
    public Boolean getIncludeUnused() {
        return this.includeUnused;
    }

    @Generated
    public Boolean getIncludeUsed() {
        return this.includeUsed;
    }

    @Generated
    public void setXianyuAccountId(Long xianyuAccountId) {
        this.xianyuAccountId = xianyuAccountId;
    }

    @Generated
    public void setKamiConfigId(Long kamiConfigId) {
        this.kamiConfigId = kamiConfigId;
    }

    @Generated
    public void setIncludeUnused(Boolean includeUnused) {
        this.includeUnused = includeUnused;
    }

    @Generated
    public void setIncludeUsed(Boolean includeUsed) {
        this.includeUsed = includeUsed;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof KamiExportReqDTO)) {
            return false;
        }
        KamiExportReqDTO other = (KamiExportReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
            return false;
        }
        Long this$kamiConfigId = this.getKamiConfigId();
        Long other$kamiConfigId = other.getKamiConfigId();
        if (this$kamiConfigId == null ? other$kamiConfigId != null : !((Object)this$kamiConfigId).equals(other$kamiConfigId)) {
            return false;
        }
        Boolean this$includeUnused = this.getIncludeUnused();
        Boolean other$includeUnused = other.getIncludeUnused();
        if (this$includeUnused == null ? other$includeUnused != null : !((Object)this$includeUnused).equals(other$includeUnused)) {
            return false;
        }
        Boolean this$includeUsed = this.getIncludeUsed();
        Boolean other$includeUsed = other.getIncludeUsed();
        return !(this$includeUsed == null ? other$includeUsed != null : !((Object)this$includeUsed).equals(other$includeUsed));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof KamiExportReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Long $kamiConfigId = this.getKamiConfigId();
        result = result * 59 + ($kamiConfigId == null ? 43 : ((Object)$kamiConfigId).hashCode());
        Boolean $includeUnused = this.getIncludeUnused();
        result = result * 59 + ($includeUnused == null ? 43 : ((Object)$includeUnused).hashCode());
        Boolean $includeUsed = this.getIncludeUsed();
        result = result * 59 + ($includeUsed == null ? 43 : ((Object)$includeUsed).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "KamiExportReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ", kamiConfigId=" + this.getKamiConfigId() + ", includeUnused=" + this.getIncludeUnused() + ", includeUsed=" + this.getIncludeUsed() + ")";
    }
}

