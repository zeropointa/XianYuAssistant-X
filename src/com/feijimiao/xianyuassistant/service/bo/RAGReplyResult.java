/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.feijimiao.xianyuassistant.service.bo;

import java.util.List;
import lombok.Generated;

public class RAGReplyResult {
    private String replyContent;
    private List<RAGHitDetail> hitDetails;

    @Generated
    public RAGReplyResult() {
    }

    @Generated
    public String getReplyContent() {
        return this.replyContent;
    }

    @Generated
    public List<RAGHitDetail> getHitDetails() {
        return this.hitDetails;
    }

    @Generated
    public void setReplyContent(String replyContent) {
        this.replyContent = replyContent;
    }

    @Generated
    public void setHitDetails(List<RAGHitDetail> hitDetails) {
        this.hitDetails = hitDetails;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof RAGReplyResult)) {
            return false;
        }
        RAGReplyResult other = (RAGReplyResult)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$replyContent = this.getReplyContent();
        String other$replyContent = other.getReplyContent();
        if (this$replyContent == null ? other$replyContent != null : !this$replyContent.equals(other$replyContent)) {
            return false;
        }
        List<RAGHitDetail> this$hitDetails = this.getHitDetails();
        List<RAGHitDetail> other$hitDetails = other.getHitDetails();
        return !(this$hitDetails == null ? other$hitDetails != null : !((Object)this$hitDetails).equals(other$hitDetails));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof RAGReplyResult;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $replyContent = this.getReplyContent();
        result = result * 59 + ($replyContent == null ? 43 : $replyContent.hashCode());
        List<RAGHitDetail> $hitDetails = this.getHitDetails();
        result = result * 59 + ($hitDetails == null ? 43 : ((Object)$hitDetails).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "RAGReplyResult(replyContent=" + this.getReplyContent() + ", hitDetails=" + String.valueOf(this.getHitDetails()) + ")";
    }

    public static class RAGHitDetail {
        private String documentId;
        private String content;
        private Double score;

        @Generated
        public RAGHitDetail() {
        }

        @Generated
        public String getDocumentId() {
            return this.documentId;
        }

        @Generated
        public String getContent() {
            return this.content;
        }

        @Generated
        public Double getScore() {
            return this.score;
        }

        @Generated
        public void setDocumentId(String documentId) {
            this.documentId = documentId;
        }

        @Generated
        public void setContent(String content) {
            this.content = content;
        }

        @Generated
        public void setScore(Double score) {
            this.score = score;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof RAGHitDetail)) {
                return false;
            }
            RAGHitDetail other = (RAGHitDetail)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Double this$score = this.getScore();
            Double other$score = other.getScore();
            if (this$score == null ? other$score != null : !((Object)this$score).equals(other$score)) {
                return false;
            }
            String this$documentId = this.getDocumentId();
            String other$documentId = other.getDocumentId();
            if (this$documentId == null ? other$documentId != null : !this$documentId.equals(other$documentId)) {
                return false;
            }
            String this$content = this.getContent();
            String other$content = other.getContent();
            return !(this$content == null ? other$content != null : !this$content.equals(other$content));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof RAGHitDetail;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Double $score = this.getScore();
            result = result * 59 + ($score == null ? 43 : ((Object)$score).hashCode());
            String $documentId = this.getDocumentId();
            result = result * 59 + ($documentId == null ? 43 : $documentId.hashCode());
            String $content = this.getContent();
            result = result * 59 + ($content == null ? 43 : $content.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "RAGReplyResult.RAGHitDetail(documentId=" + this.getDocumentId() + ", content=" + this.getContent() + ", score=" + this.getScore() + ")";
        }
    }
}

