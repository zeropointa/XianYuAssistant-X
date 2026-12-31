/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class KamiItemQueryReqDTO {
    private Long xianyuAccountId;
    private Long kamiConfigId;
    private Integer status;
    private String keyword;

    @Generated
    public KamiItemQueryReqDTO() {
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
    public Integer getStatus() {
        return this.status;
    }

    @Generated
    public String getKeyword() {
        return this.keyword;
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
    public void setStatus(Integer status) {
        this.status = status;
    }

    @Generated
    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof KamiItemQueryReqDTO)) {
            return false;
        }
        KamiItemQueryReqDTO other = (KamiItemQueryReqDTO)o;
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
        Integer this$status = this.getStatus();
        Integer other$status = other.getStatus();
        if (this$status == null ? other$status != null : !((Object)this$status).equals(other$status)) {
            return false;
        }
        String this$keyword = this.getKeyword();
        String other$keyword = other.getKeyword();
        return !(this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof KamiItemQueryReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Long $kamiConfigId = this.getKamiConfigId();
        result = result * 59 + ($kamiConfigId == null ? 43 : ((Object)$kamiConfigId).hashCode());
        Integer $status = this.getStatus();
        result = result * 59 + ($status == null ? 43 : ((Object)$status).hashCode());
        String $keyword = this.getKeyword();
        result = result * 59 + ($keyword == null ? 43 : $keyword.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "KamiItemQueryReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ", kamiConfigId=" + this.getKamiConfigId() + ", status=" + this.getStatus() + ", keyword=" + this.getKeyword() + ")";
    }
}

