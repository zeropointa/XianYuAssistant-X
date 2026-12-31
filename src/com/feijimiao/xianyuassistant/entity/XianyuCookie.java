/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.annotation.IdType
 *  com.baomidou.mybatisplus.annotation.TableId
 *  com.baomidou.mybatisplus.annotation.TableName
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Generated;

@TableName(value="xianyu_cookie")
public class XianyuCookie {
    @TableId(type=IdType.AUTO)
    private Long id;
    private Long xianyuAccountId;
    private String cookieText;
    private String mH5Tk;
    private Integer cookieStatus;
    private String expireTime;
    private String createdTime;
    private String updatedTime;
    private String websocketToken;
    private Long tokenExpireTime;

    @Generated
    public XianyuCookie() {
    }

    @Generated
    public Long getId() {
        return this.id;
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
    public String getMH5Tk() {
        return this.mH5Tk;
    }

    @Generated
    public Integer getCookieStatus() {
        return this.cookieStatus;
    }

    @Generated
    public String getExpireTime() {
        return this.expireTime;
    }

    @Generated
    public String getCreatedTime() {
        return this.createdTime;
    }

    @Generated
    public String getUpdatedTime() {
        return this.updatedTime;
    }

    @Generated
    public String getWebsocketToken() {
        return this.websocketToken;
    }

    @Generated
    public Long getTokenExpireTime() {
        return this.tokenExpireTime;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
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
    public void setMH5Tk(String mH5Tk) {
        this.mH5Tk = mH5Tk;
    }

    @Generated
    public void setCookieStatus(Integer cookieStatus) {
        this.cookieStatus = cookieStatus;
    }

    @Generated
    public void setExpireTime(String expireTime) {
        this.expireTime = expireTime;
    }

    @Generated
    public void setCreatedTime(String createdTime) {
        this.createdTime = createdTime;
    }

    @Generated
    public void setUpdatedTime(String updatedTime) {
        this.updatedTime = updatedTime;
    }

    @Generated
    public void setWebsocketToken(String websocketToken) {
        this.websocketToken = websocketToken;
    }

    @Generated
    public void setTokenExpireTime(Long tokenExpireTime) {
        this.tokenExpireTime = tokenExpireTime;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof XianyuCookie)) {
            return false;
        }
        XianyuCookie other = (XianyuCookie)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$id = this.getId();
        Long other$id = other.getId();
        if (this$id == null ? other$id != null : !((Object)this$id).equals(other$id)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
            return false;
        }
        Integer this$cookieStatus = this.getCookieStatus();
        Integer other$cookieStatus = other.getCookieStatus();
        if (this$cookieStatus == null ? other$cookieStatus != null : !((Object)this$cookieStatus).equals(other$cookieStatus)) {
            return false;
        }
        Long this$tokenExpireTime = this.getTokenExpireTime();
        Long other$tokenExpireTime = other.getTokenExpireTime();
        if (this$tokenExpireTime == null ? other$tokenExpireTime != null : !((Object)this$tokenExpireTime).equals(other$tokenExpireTime)) {
            return false;
        }
        String this$cookieText = this.getCookieText();
        String other$cookieText = other.getCookieText();
        if (this$cookieText == null ? other$cookieText != null : !this$cookieText.equals(other$cookieText)) {
            return false;
        }
        String this$mH5Tk = this.getMH5Tk();
        String other$mH5Tk = other.getMH5Tk();
        if (this$mH5Tk == null ? other$mH5Tk != null : !this$mH5Tk.equals(other$mH5Tk)) {
            return false;
        }
        String this$expireTime = this.getExpireTime();
        String other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) {
            return false;
        }
        String this$createdTime = this.getCreatedTime();
        String other$createdTime = other.getCreatedTime();
        if (this$createdTime == null ? other$createdTime != null : !this$createdTime.equals(other$createdTime)) {
            return false;
        }
        String this$updatedTime = this.getUpdatedTime();
        String other$updatedTime = other.getUpdatedTime();
        if (this$updatedTime == null ? other$updatedTime != null : !this$updatedTime.equals(other$updatedTime)) {
            return false;
        }
        String this$websocketToken = this.getWebsocketToken();
        String other$websocketToken = other.getWebsocketToken();
        return !(this$websocketToken == null ? other$websocketToken != null : !this$websocketToken.equals(other$websocketToken));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof XianyuCookie;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Integer $cookieStatus = this.getCookieStatus();
        result = result * 59 + ($cookieStatus == null ? 43 : ((Object)$cookieStatus).hashCode());
        Long $tokenExpireTime = this.getTokenExpireTime();
        result = result * 59 + ($tokenExpireTime == null ? 43 : ((Object)$tokenExpireTime).hashCode());
        String $cookieText = this.getCookieText();
        result = result * 59 + ($cookieText == null ? 43 : $cookieText.hashCode());
        String $mH5Tk = this.getMH5Tk();
        result = result * 59 + ($mH5Tk == null ? 43 : $mH5Tk.hashCode());
        String $expireTime = this.getExpireTime();
        result = result * 59 + ($expireTime == null ? 43 : $expireTime.hashCode());
        String $createdTime = this.getCreatedTime();
        result = result * 59 + ($createdTime == null ? 43 : $createdTime.hashCode());
        String $updatedTime = this.getUpdatedTime();
        result = result * 59 + ($updatedTime == null ? 43 : $updatedTime.hashCode());
        String $websocketToken = this.getWebsocketToken();
        result = result * 59 + ($websocketToken == null ? 43 : $websocketToken.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "XianyuCookie(id=" + this.getId() + ", xianyuAccountId=" + this.getXianyuAccountId() + ", cookieText=" + this.getCookieText() + ", mH5Tk=" + this.getMH5Tk() + ", cookieStatus=" + this.getCookieStatus() + ", expireTime=" + this.getExpireTime() + ", createdTime=" + this.getCreatedTime() + ", updatedTime=" + this.getUpdatedTime() + ", websocketToken=" + this.getWebsocketToken() + ", tokenExpireTime=" + this.getTokenExpireTime() + ")";
    }
}

