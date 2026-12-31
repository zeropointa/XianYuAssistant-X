/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class UpdateCookieReqDTO {
    private Long xianyuAccountId;
    private String cookieText;

    @Generated
    public UpdateCookieReqDTO() {
    }

    @Generated
    public Long getXianyuAccountId() {
        return this.xianyuAccountId;
    }

    @Generated
    public String getCookieText() {
        return this.cookieText;
    }

    @Generated
    public void setXianyuAccountId(Long xianyuAccountId) {
        this.xianyuAccountId = xianyuAccountId;
    }

    @Generated
    public void setCookieText(String cookieText) {
        this.cookieText = cookieText;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof UpdateCookieReqDTO)) {
            return false;
        }
        UpdateCookieReqDTO other = (UpdateCookieReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
            return false;
        }
        String this$cookieText = this.getCookieText();
        String other$cookieText = other.getCookieText();
        return !(this$cookieText == null ? other$cookieText != null : !this$cookieText.equals(other$cookieText));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof UpdateCookieReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        String $cookieText = this.getCookieText();
        result = result * 59 + ($cookieText == null ? 43 : $cookieText.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "UpdateCookieReqDTO(xianyuAccountId=" + this.getXianyuAccountId() + ", cookieText=" + this.getCookieText() + ")";
    }
}

