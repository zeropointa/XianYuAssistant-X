/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.validation.constraints.NotBlank
 *  jakarta.validation.constraints.NotNull
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Generated;

public class KamiItemReqDTO {
    @NotNull(message="\u5361\u5bc6\u914d\u7f6eID\u4e0d\u80fd\u4e3a\u7a7a")
    private @NotNull(message="\u5361\u5bc6\u914d\u7f6eID\u4e0d\u80fd\u4e3a\u7a7a") Long kamiConfigId;
    @NotNull(message="\u95f2\u9c7c\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a")
    private @NotNull(message="\u95f2\u9c7c\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a") Long xianyuAccountId;
    @NotBlank(message="\u5361\u5bc6\u5185\u5bb9\u4e0d\u80fd\u4e3a\u7a7a")
    private @NotBlank(message="\u5361\u5bc6\u5185\u5bb9\u4e0d\u80fd\u4e3a\u7a7a") String kamiContent;

    @Generated
    public KamiItemReqDTO() {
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
    public String getKamiContent() {
        return this.kamiContent;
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
    public void setKamiContent(String kamiContent) {
        this.kamiContent = kamiContent;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof KamiItemReqDTO)) {
            return false;
        }
        KamiItemReqDTO other = (KamiItemReqDTO)o;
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
        String this$kamiContent = this.getKamiContent();
        String other$kamiContent = other.getKamiContent();
        return !(this$kamiContent == null ? other$kamiContent != null : !this$kamiContent.equals(other$kamiContent));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof KamiItemReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $kamiConfigId = this.getKamiConfigId();
        result = result * 59 + ($kamiConfigId == null ? 43 : ((Object)$kamiConfigId).hashCode());
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        String $kamiContent = this.getKamiContent();
        result = result * 59 + ($kamiContent == null ? 43 : $kamiContent.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "KamiItemReqDTO(kamiConfigId=" + this.getKamiConfigId() + ", xianyuAccountId=" + this.getXianyuAccountId() + ", kamiContent=" + this.getKamiContent() + ")";
    }
}

