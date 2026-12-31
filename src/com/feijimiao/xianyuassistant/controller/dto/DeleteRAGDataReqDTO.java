/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.controller.dto;

import lombok.Generated;

public class DeleteRAGDataReqDTO {
    private String documentId;

    @Generated
    public DeleteRAGDataReqDTO() {
    }

    @Generated
    public String getDocumentId() {
        return this.documentId;
    }

    @Generated
    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof DeleteRAGDataReqDTO)) {
            return false;
        }
        DeleteRAGDataReqDTO other = (DeleteRAGDataReqDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$documentId = this.getDocumentId();
        String other$documentId = other.getDocumentId();
        return !(this$documentId == null ? other$documentId != null : !this$documentId.equals(other$documentId));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof DeleteRAGDataReqDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $documentId = this.getDocumentId();
        result = result * 59 + ($documentId == null ? 43 : $documentId.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "DeleteRAGDataReqDTO(documentId=" + this.getDocumentId() + ")";
    }
}

