/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.baomidou.mybatisplus.annotation.FieldFill
 *  com.baomidou.mybatisplus.annotation.IdType
 *  com.baomidou.mybatisplus.annotation.TableField
 *  com.baomidou.mybatisplus.annotation.TableId
 *  com.baomidou.mybatisplus.annotation.TableName
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Generated;

@TableName(value="xianyu_kami_item")
public class XianyuKamiItem {
    @TableId(type=IdType.AUTO)
    private Long id;
    private Long kamiConfigId;
    private String kamiContent;
    private Integer status;
    private String orderId;
    private LocalDateTime usedTime;
    private Integer sortOrder;
    @TableField(fill=FieldFill.INSERT)
    private LocalDateTime createTime = LocalDateTime.now();

    @Generated
    public XianyuKamiItem() {
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public Long getKamiConfigId() {
        return this.kamiConfigId;
    }

    @Generated
    public String getKamiContent() {
        return this.kamiContent;
    }

    @Generated
    public Integer getStatus() {
        return this.status;
    }

    @Generated
    public String getOrderId() {
        return this.orderId;
    }

    @Generated
    public LocalDateTime getUsedTime() {
        return this.usedTime;
    }

    @Generated
    public Integer getSortOrder() {
        return this.sortOrder;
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
    public void setKamiConfigId(Long kamiConfigId) {
        this.kamiConfigId = kamiConfigId;
    }

    @Generated
    public void setKamiContent(String kamiContent) {
        this.kamiContent = kamiContent;
    }

    @Generated
    public void setStatus(Integer status) {
        this.status = status;
    }

    @Generated
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    @Generated
    public void setUsedTime(LocalDateTime usedTime) {
        this.usedTime = usedTime;
    }

    @Generated
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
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
        if (!(o instanceof XianyuKamiItem)) {
            return false;
        }
        XianyuKamiItem other = (XianyuKamiItem)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$id = this.getId();
        Long other$id = other.getId();
        if (this$id == null ? other$id != null : !((Object)this$id).equals(other$id)) {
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
        Integer this$sortOrder = this.getSortOrder();
        Integer other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !((Object)this$sortOrder).equals(other$sortOrder)) {
            return false;
        }
        String this$kamiContent = this.getKamiContent();
        String other$kamiContent = other.getKamiContent();
        if (this$kamiContent == null ? other$kamiContent != null : !this$kamiContent.equals(other$kamiContent)) {
            return false;
        }
        String this$orderId = this.getOrderId();
        String other$orderId = other.getOrderId();
        if (this$orderId == null ? other$orderId != null : !this$orderId.equals(other$orderId)) {
            return false;
        }
        LocalDateTime this$usedTime = this.getUsedTime();
        LocalDateTime other$usedTime = other.getUsedTime();
        if (this$usedTime == null ? other$usedTime != null : !((Object)this$usedTime).equals(other$usedTime)) {
            return false;
        }
        LocalDateTime this$createTime = this.getCreateTime();
        LocalDateTime other$createTime = other.getCreateTime();
        return !(this$createTime == null ? other$createTime != null : !((Object)this$createTime).equals(other$createTime));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof XianyuKamiItem;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Long $kamiConfigId = this.getKamiConfigId();
        result = result * 59 + ($kamiConfigId == null ? 43 : ((Object)$kamiConfigId).hashCode());
        Integer $status = this.getStatus();
        result = result * 59 + ($status == null ? 43 : ((Object)$status).hashCode());
        Integer $sortOrder = this.getSortOrder();
        result = result * 59 + ($sortOrder == null ? 43 : ((Object)$sortOrder).hashCode());
        String $kamiContent = this.getKamiContent();
        result = result * 59 + ($kamiContent == null ? 43 : $kamiContent.hashCode());
        String $orderId = this.getOrderId();
        result = result * 59 + ($orderId == null ? 43 : $orderId.hashCode());
        LocalDateTime $usedTime = this.getUsedTime();
        result = result * 59 + ($usedTime == null ? 43 : ((Object)$usedTime).hashCode());
        LocalDateTime $createTime = this.getCreateTime();
        result = result * 59 + ($createTime == null ? 43 : ((Object)$createTime).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "XianyuKamiItem(id=" + this.getId() + ", kamiConfigId=" + this.getKamiConfigId() + ", kamiContent=" + this.getKamiContent() + ", status=" + this.getStatus() + ", orderId=" + this.getOrderId() + ", usedTime=" + String.valueOf(this.getUsedTime()) + ", sortOrder=" + this.getSortOrder() + ", createTime=" + String.valueOf(this.getCreateTime()) + ")";
    }
}

