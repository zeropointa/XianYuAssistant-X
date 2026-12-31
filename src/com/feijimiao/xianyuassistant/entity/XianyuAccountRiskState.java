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

@TableName(value="xianyu_account_risk_state")
public class XianyuAccountRiskState {
    @TableId(value="xianyu_account_id", type=IdType.INPUT)
    private Long xianyuAccountId;
    private String riskLevel;
    private String riskCode;
    private String riskReason;
    private String captchaUrl;
    private String cooldownUntil;
    private String sessionCooldownUntil;
    private Integer consecutiveFailCount;
    private Integer dailyRequestCount;
    private String dailyRequestDate;
    private String lastNoticeTime;
    private String updatedTime;

    @Generated
    public XianyuAccountRiskState() {
    }

    @Generated
    public Long getXianyuAccountId() {
        return this.xianyuAccountId;
    }

    @Generated
    public String getRiskLevel() {
        return this.riskLevel;
    }

    @Generated
    public String getRiskCode() {
        return this.riskCode;
    }

    @Generated
    public String getRiskReason() {
        return this.riskReason;
    }

    @Generated
    public String getCaptchaUrl() {
        return this.captchaUrl;
    }

    @Generated
    public String getCooldownUntil() {
        return this.cooldownUntil;
    }

    @Generated
    public String getSessionCooldownUntil() {
        return this.sessionCooldownUntil;
    }

    @Generated
    public Integer getConsecutiveFailCount() {
        return this.consecutiveFailCount;
    }

    @Generated
    public Integer getDailyRequestCount() {
        return this.dailyRequestCount;
    }

    @Generated
    public String getDailyRequestDate() {
        return this.dailyRequestDate;
    }

    @Generated
    public String getLastNoticeTime() {
        return this.lastNoticeTime;
    }

    @Generated
    public String getUpdatedTime() {
        return this.updatedTime;
    }

    @Generated
    public void setXianyuAccountId(Long xianyuAccountId) {
        this.xianyuAccountId = xianyuAccountId;
    }

    @Generated
    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    @Generated
    public void setRiskCode(String riskCode) {
        this.riskCode = riskCode;
    }

    @Generated
    public void setRiskReason(String riskReason) {
        this.riskReason = riskReason;
    }

    @Generated
    public void setCaptchaUrl(String captchaUrl) {
        this.captchaUrl = captchaUrl;
    }

    @Generated
    public void setCooldownUntil(String cooldownUntil) {
        this.cooldownUntil = cooldownUntil;
    }

    @Generated
    public void setSessionCooldownUntil(String sessionCooldownUntil) {
        this.sessionCooldownUntil = sessionCooldownUntil;
    }

    @Generated
    public void setConsecutiveFailCount(Integer consecutiveFailCount) {
        this.consecutiveFailCount = consecutiveFailCount;
    }

    @Generated
    public void setDailyRequestCount(Integer dailyRequestCount) {
        this.dailyRequestCount = dailyRequestCount;
    }

    @Generated
    public void setDailyRequestDate(String dailyRequestDate) {
        this.dailyRequestDate = dailyRequestDate;
    }

    @Generated
    public void setLastNoticeTime(String lastNoticeTime) {
        this.lastNoticeTime = lastNoticeTime;
    }

    @Generated
    public void setUpdatedTime(String updatedTime) {
        this.updatedTime = updatedTime;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof XianyuAccountRiskState)) {
            return false;
        }
        XianyuAccountRiskState other = (XianyuAccountRiskState)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$xianyuAccountId = this.getXianyuAccountId();
        Long other$xianyuAccountId = other.getXianyuAccountId();
        if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
            return false;
        }
        Integer this$consecutiveFailCount = this.getConsecutiveFailCount();
        Integer other$consecutiveFailCount = other.getConsecutiveFailCount();
        if (this$consecutiveFailCount == null ? other$consecutiveFailCount != null : !((Object)this$consecutiveFailCount).equals(other$consecutiveFailCount)) {
            return false;
        }
        Integer this$dailyRequestCount = this.getDailyRequestCount();
        Integer other$dailyRequestCount = other.getDailyRequestCount();
        if (this$dailyRequestCount == null ? other$dailyRequestCount != null : !((Object)this$dailyRequestCount).equals(other$dailyRequestCount)) {
            return false;
        }
        String this$riskLevel = this.getRiskLevel();
        String other$riskLevel = other.getRiskLevel();
        if (this$riskLevel == null ? other$riskLevel != null : !this$riskLevel.equals(other$riskLevel)) {
            return false;
        }
        String this$riskCode = this.getRiskCode();
        String other$riskCode = other.getRiskCode();
        if (this$riskCode == null ? other$riskCode != null : !this$riskCode.equals(other$riskCode)) {
            return false;
        }
        String this$riskReason = this.getRiskReason();
        String other$riskReason = other.getRiskReason();
        if (this$riskReason == null ? other$riskReason != null : !this$riskReason.equals(other$riskReason)) {
            return false;
        }
        String this$captchaUrl = this.getCaptchaUrl();
        String other$captchaUrl = other.getCaptchaUrl();
        if (this$captchaUrl == null ? other$captchaUrl != null : !this$captchaUrl.equals(other$captchaUrl)) {
            return false;
        }
        String this$cooldownUntil = this.getCooldownUntil();
        String other$cooldownUntil = other.getCooldownUntil();
        if (this$cooldownUntil == null ? other$cooldownUntil != null : !this$cooldownUntil.equals(other$cooldownUntil)) {
            return false;
        }
        String this$sessionCooldownUntil = this.getSessionCooldownUntil();
        String other$sessionCooldownUntil = other.getSessionCooldownUntil();
        if (this$sessionCooldownUntil == null ? other$sessionCooldownUntil != null : !this$sessionCooldownUntil.equals(other$sessionCooldownUntil)) {
            return false;
        }
        String this$dailyRequestDate = this.getDailyRequestDate();
        String other$dailyRequestDate = other.getDailyRequestDate();
        if (this$dailyRequestDate == null ? other$dailyRequestDate != null : !this$dailyRequestDate.equals(other$dailyRequestDate)) {
            return false;
        }
        String this$lastNoticeTime = this.getLastNoticeTime();
        String other$lastNoticeTime = other.getLastNoticeTime();
        if (this$lastNoticeTime == null ? other$lastNoticeTime != null : !this$lastNoticeTime.equals(other$lastNoticeTime)) {
            return false;
        }
        String this$updatedTime = this.getUpdatedTime();
        String other$updatedTime = other.getUpdatedTime();
        return !(this$updatedTime == null ? other$updatedTime != null : !this$updatedTime.equals(other$updatedTime));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof XianyuAccountRiskState;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Integer $consecutiveFailCount = this.getConsecutiveFailCount();
        result = result * 59 + ($consecutiveFailCount == null ? 43 : ((Object)$consecutiveFailCount).hashCode());
        Integer $dailyRequestCount = this.getDailyRequestCount();
        result = result * 59 + ($dailyRequestCount == null ? 43 : ((Object)$dailyRequestCount).hashCode());
        String $riskLevel = this.getRiskLevel();
        result = result * 59 + ($riskLevel == null ? 43 : $riskLevel.hashCode());
        String $riskCode = this.getRiskCode();
        result = result * 59 + ($riskCode == null ? 43 : $riskCode.hashCode());
        String $riskReason = this.getRiskReason();
        result = result * 59 + ($riskReason == null ? 43 : $riskReason.hashCode());
        String $captchaUrl = this.getCaptchaUrl();
        result = result * 59 + ($captchaUrl == null ? 43 : $captchaUrl.hashCode());
        String $cooldownUntil = this.getCooldownUntil();
        result = result * 59 + ($cooldownUntil == null ? 43 : $cooldownUntil.hashCode());
        String $sessionCooldownUntil = this.getSessionCooldownUntil();
        result = result * 59 + ($sessionCooldownUntil == null ? 43 : $sessionCooldownUntil.hashCode());
        String $dailyRequestDate = this.getDailyRequestDate();
        result = result * 59 + ($dailyRequestDate == null ? 43 : $dailyRequestDate.hashCode());
        String $lastNoticeTime = this.getLastNoticeTime();
        result = result * 59 + ($lastNoticeTime == null ? 43 : $lastNoticeTime.hashCode());
        String $updatedTime = this.getUpdatedTime();
        result = result * 59 + ($updatedTime == null ? 43 : $updatedTime.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "XianyuAccountRiskState(xianyuAccountId=" + this.getXianyuAccountId() + ", riskLevel=" + this.getRiskLevel() + ", riskCode=" + this.getRiskCode() + ", riskReason=" + this.getRiskReason() + ", captchaUrl=" + this.getCaptchaUrl() + ", cooldownUntil=" + this.getCooldownUntil() + ", sessionCooldownUntil=" + this.getSessionCooldownUntil() + ", consecutiveFailCount=" + this.getConsecutiveFailCount() + ", dailyRequestCount=" + this.getDailyRequestCount() + ", dailyRequestDate=" + this.getDailyRequestDate() + ", lastNoticeTime=" + this.getLastNoticeTime() + ", updatedTime=" + this.getUpdatedTime() + ")";
    }
}

