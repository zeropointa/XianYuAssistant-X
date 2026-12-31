/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.entity;

import java.time.LocalDateTime;
import lombok.Generated;

public class XianyuChatMessage {
    private Long id;
    private Long xianyuAccountId;
    private String lwp;
    private String pnmId;
    private String sId;
    private Integer contentType;
    private String msgContent;
    private String senderUserName;
    private String senderUserId;
    private String senderAppV;
    private String senderOsType;
    private String reminderUrl;
    private String xyGoodsId;
    private String completeMsg;
    private Long messageTime;
    private LocalDateTime createTime;

    @Generated
    public XianyuChatMessage() {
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
    public String getLwp() {
        return this.lwp;
    }

    @Generated
    public String getPnmId() {
        return this.pnmId;
    }

    @Generated
    public String getSId() {
        return this.sId;
    }

    @Generated
    public Integer getContentType() {
        return this.contentType;
    }

    @Generated
    public String getMsgContent() {
        return this.msgContent;
    }

    @Generated
    public String getSenderUserName() {
        return this.senderUserName;
    }

    @Generated
    public String getSenderUserId() {
        return this.senderUserId;
    }

    @Generated
    public String getSenderAppV() {
        return this.senderAppV;
    }

    @Generated
    public String getSenderOsType() {
        return this.senderOsType;
    }

    @Generated
    public String getReminderUrl() {
        return this.reminderUrl;
    }

    @Generated
    public String getXyGoodsId() {
        return this.xyGoodsId;
    }

    @Generated
    public String getCompleteMsg() {
        return this.completeMsg;
    }

    @Generated
    public Long getMessageTime() {
        return this.messageTime;
    }

    @Generated
    public LocalDateTime getCreateTime() {
        return this.createTime;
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
    public void setLwp(String lwp) {
        this.lwp = lwp;
    }

    @Generated
    public void setPnmId(String pnmId) {
        this.pnmId = pnmId;
    }

    @Generated
    public void setSId(String sId) {
        this.sId = sId;
    }

    @Generated
    public void setContentType(Integer contentType) {
        this.contentType = contentType;
    }

    @Generated
    public void setMsgContent(String msgContent) {
        this.msgContent = msgContent;
    }

    @Generated
    public void setSenderUserName(String senderUserName) {
        this.senderUserName = senderUserName;
    }

    @Generated
    public void setSenderUserId(String senderUserId) {
        this.senderUserId = senderUserId;
    }

    @Generated
    public void setSenderAppV(String senderAppV) {
        this.senderAppV = senderAppV;
    }

    @Generated
    public void setSenderOsType(String senderOsType) {
        this.senderOsType = senderOsType;
    }

    @Generated
    public void setReminderUrl(String reminderUrl) {
        this.reminderUrl = reminderUrl;
    }

    @Generated
    public void setXyGoodsId(String xyGoodsId) {
        this.xyGoodsId = xyGoodsId;
    }

    @Generated
    public void setCompleteMsg(String completeMsg) {
        this.completeMsg = completeMsg;
    }

    @Generated
    public void setMessageTime(Long messageTime) {
        this.messageTime = messageTime;
    }

    @Generated
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof XianyuChatMessage)) {
            return false;
        }
        XianyuChatMessage other = (XianyuChatMessage)o;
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
        Integer this$contentType = this.getContentType();
        Integer other$contentType = other.getContentType();
        if (this$contentType == null ? other$contentType != null : !((Object)this$contentType).equals(other$contentType)) {
            return false;
        }
        Long this$messageTime = this.getMessageTime();
        Long other$messageTime = other.getMessageTime();
        if (this$messageTime == null ? other$messageTime != null : !((Object)this$messageTime).equals(other$messageTime)) {
            return false;
        }
        String this$lwp = this.getLwp();
        String other$lwp = other.getLwp();
        if (this$lwp == null ? other$lwp != null : !this$lwp.equals(other$lwp)) {
            return false;
        }
        String this$pnmId = this.getPnmId();
        String other$pnmId = other.getPnmId();
        if (this$pnmId == null ? other$pnmId != null : !this$pnmId.equals(other$pnmId)) {
            return false;
        }
        String this$sId = this.getSId();
        String other$sId = other.getSId();
        if (this$sId == null ? other$sId != null : !this$sId.equals(other$sId)) {
            return false;
        }
        String this$msgContent = this.getMsgContent();
        String other$msgContent = other.getMsgContent();
        if (this$msgContent == null ? other$msgContent != null : !this$msgContent.equals(other$msgContent)) {
            return false;
        }
        String this$senderUserName = this.getSenderUserName();
        String other$senderUserName = other.getSenderUserName();
        if (this$senderUserName == null ? other$senderUserName != null : !this$senderUserName.equals(other$senderUserName)) {
            return false;
        }
        String this$senderUserId = this.getSenderUserId();
        String other$senderUserId = other.getSenderUserId();
        if (this$senderUserId == null ? other$senderUserId != null : !this$senderUserId.equals(other$senderUserId)) {
            return false;
        }
        String this$senderAppV = this.getSenderAppV();
        String other$senderAppV = other.getSenderAppV();
        if (this$senderAppV == null ? other$senderAppV != null : !this$senderAppV.equals(other$senderAppV)) {
            return false;
        }
        String this$senderOsType = this.getSenderOsType();
        String other$senderOsType = other.getSenderOsType();
        if (this$senderOsType == null ? other$senderOsType != null : !this$senderOsType.equals(other$senderOsType)) {
            return false;
        }
        String this$reminderUrl = this.getReminderUrl();
        String other$reminderUrl = other.getReminderUrl();
        if (this$reminderUrl == null ? other$reminderUrl != null : !this$reminderUrl.equals(other$reminderUrl)) {
            return false;
        }
        String this$xyGoodsId = this.getXyGoodsId();
        String other$xyGoodsId = other.getXyGoodsId();
        if (this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId)) {
            return false;
        }
        String this$completeMsg = this.getCompleteMsg();
        String other$completeMsg = other.getCompleteMsg();
        if (this$completeMsg == null ? other$completeMsg != null : !this$completeMsg.equals(other$completeMsg)) {
            return false;
        }
        LocalDateTime this$createTime = this.getCreateTime();
        LocalDateTime other$createTime = other.getCreateTime();
        return !(this$createTime == null ? other$createTime != null : !((Object)this$createTime).equals(other$createTime));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof XianyuChatMessage;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Long $xianyuAccountId = this.getXianyuAccountId();
        result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
        Integer $contentType = this.getContentType();
        result = result * 59 + ($contentType == null ? 43 : ((Object)$contentType).hashCode());
        Long $messageTime = this.getMessageTime();
        result = result * 59 + ($messageTime == null ? 43 : ((Object)$messageTime).hashCode());
        String $lwp = this.getLwp();
        result = result * 59 + ($lwp == null ? 43 : $lwp.hashCode());
        String $pnmId = this.getPnmId();
        result = result * 59 + ($pnmId == null ? 43 : $pnmId.hashCode());
        String $sId = this.getSId();
        result = result * 59 + ($sId == null ? 43 : $sId.hashCode());
        String $msgContent = this.getMsgContent();
        result = result * 59 + ($msgContent == null ? 43 : $msgContent.hashCode());
        String $senderUserName = this.getSenderUserName();
        result = result * 59 + ($senderUserName == null ? 43 : $senderUserName.hashCode());
        String $senderUserId = this.getSenderUserId();
        result = result * 59 + ($senderUserId == null ? 43 : $senderUserId.hashCode());
        String $senderAppV = this.getSenderAppV();
        result = result * 59 + ($senderAppV == null ? 43 : $senderAppV.hashCode());
        String $senderOsType = this.getSenderOsType();
        result = result * 59 + ($senderOsType == null ? 43 : $senderOsType.hashCode());
        String $reminderUrl = this.getReminderUrl();
        result = result * 59 + ($reminderUrl == null ? 43 : $reminderUrl.hashCode());
        String $xyGoodsId = this.getXyGoodsId();
        result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
        String $completeMsg = this.getCompleteMsg();
        result = result * 59 + ($completeMsg == null ? 43 : $completeMsg.hashCode());
        LocalDateTime $createTime = this.getCreateTime();
        result = result * 59 + ($createTime == null ? 43 : ((Object)$createTime).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "XianyuChatMessage(id=" + this.getId() + ", xianyuAccountId=" + this.getXianyuAccountId() + ", lwp=" + this.getLwp() + ", pnmId=" + this.getPnmId() + ", sId=" + this.getSId() + ", contentType=" + this.getContentType() + ", msgContent=" + this.getMsgContent() + ", senderUserName=" + this.getSenderUserName() + ", senderUserId=" + this.getSenderUserId() + ", senderAppV=" + this.getSenderAppV() + ", senderOsType=" + this.getSenderOsType() + ", reminderUrl=" + this.getReminderUrl() + ", xyGoodsId=" + this.getXyGoodsId() + ", completeMsg=" + this.getCompleteMsg() + ", messageTime=" + this.getMessageTime() + ", createTime=" + String.valueOf(this.getCreateTime()) + ")";
    }
}

