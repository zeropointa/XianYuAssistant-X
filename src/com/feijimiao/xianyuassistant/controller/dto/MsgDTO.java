/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class MsgDTO {
    private Long id;
    private String sId;
    private Integer contentType;
    private String msgContent;
    private String xyGoodsId;
    private String reminderUrl;
    private String senderUserName;
    private String senderUserId;
    private Long messageTime;

    @Generated
    public MsgDTO() {
    }

    @Generated
    public Long getId() {
        return this.id;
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
    public String getXyGoodsId() {
        return this.xyGoodsId;
    }

    @Generated
    public String getReminderUrl() {
        return this.reminderUrl;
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
    public Long getMessageTime() {
        return this.messageTime;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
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
    public void setXyGoodsId(String xyGoodsId) {
        this.xyGoodsId = xyGoodsId;
    }

    @Generated
    public void setReminderUrl(String reminderUrl) {
        this.reminderUrl = reminderUrl;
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
    public void setMessageTime(Long messageTime) {
        this.messageTime = messageTime;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof MsgDTO)) {
            return false;
        }
        MsgDTO other = (MsgDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$id = this.getId();
        Long other$id = other.getId();
        if (this$id == null ? other$id != null : !((Object)this$id).equals(other$id)) {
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
        String this$xyGoodsId = this.getXyGoodsId();
        String other$xyGoodsId = other.getXyGoodsId();
        if (this$xyGoodsId == null ? other$xyGoodsId != null : !this$xyGoodsId.equals(other$xyGoodsId)) {
            return false;
        }
        String this$reminderUrl = this.getReminderUrl();
        String other$reminderUrl = other.getReminderUrl();
        if (this$reminderUrl == null ? other$reminderUrl != null : !this$reminderUrl.equals(other$reminderUrl)) {
            return false;
        }
        String this$senderUserName = this.getSenderUserName();
        String other$senderUserName = other.getSenderUserName();
        if (this$senderUserName == null ? other$senderUserName != null : !this$senderUserName.equals(other$senderUserName)) {
            return false;
        }
        String this$senderUserId = this.getSenderUserId();
        String other$senderUserId = other.getSenderUserId();
        return !(this$senderUserId == null ? other$senderUserId != null : !this$senderUserId.equals(other$senderUserId));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof MsgDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Integer $contentType = this.getContentType();
        result = result * 59 + ($contentType == null ? 43 : ((Object)$contentType).hashCode());
        Long $messageTime = this.getMessageTime();
        result = result * 59 + ($messageTime == null ? 43 : ((Object)$messageTime).hashCode());
        String $sId = this.getSId();
        result = result * 59 + ($sId == null ? 43 : $sId.hashCode());
        String $msgContent = this.getMsgContent();
        result = result * 59 + ($msgContent == null ? 43 : $msgContent.hashCode());
        String $xyGoodsId = this.getXyGoodsId();
        result = result * 59 + ($xyGoodsId == null ? 43 : $xyGoodsId.hashCode());
        String $reminderUrl = this.getReminderUrl();
        result = result * 59 + ($reminderUrl == null ? 43 : $reminderUrl.hashCode());
        String $senderUserName = this.getSenderUserName();
        result = result * 59 + ($senderUserName == null ? 43 : $senderUserName.hashCode());
        String $senderUserId = this.getSenderUserId();
        result = result * 59 + ($senderUserId == null ? 43 : $senderUserId.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "MsgDTO(id=" + this.getId() + ", sId=" + this.getSId() + ", contentType=" + this.getContentType() + ", msgContent=" + this.getMsgContent() + ", xyGoodsId=" + this.getXyGoodsId() + ", reminderUrl=" + this.getReminderUrl() + ", senderUserName=" + this.getSenderUserName() + ", senderUserId=" + this.getSenderUserId() + ", messageTime=" + this.getMessageTime() + ")";
    }
}

