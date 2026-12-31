/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 *  reactor.core.publisher.Flux
 */
package com.feijimiao.xianyuassistant.controller;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.config.rag.DynamicAIChatClientManager;
import com.feijimiao.xianyuassistant.controller.dto.ChatWithAIReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.DeleteRAGDataReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.PutNewDataToRAGReqDTO;
import com.feijimiao.xianyuassistant.entity.XianyuGoodsConfig;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsConfigMapper;
import com.feijimiao.xianyuassistant.service.AIService;
import com.feijimiao.xianyuassistant.service.GoodsInfoService;
import com.feijimiao.xianyuassistant.service.bo.RAGDataRespBO;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping(value={"/ai"})
public class AIChatController {
    @Autowired
    private AIService aiService;
    @Autowired
    private DynamicAIChatClientManager dynamicAIChatClientManager;
    @Autowired
    private GoodsInfoService goodsInfoService;
    @Autowired
    private XianyuGoodsConfigMapper goodsConfigMapper;

    @PostMapping(path={"/chat"}, produces={"text/event-stream"})
    public Flux<String> chatWithAi(@RequestBody ChatWithAIReqDTO chatWithAIReqDTO) {
        return this.aiService.chatByRAG(chatWithAIReqDTO.getMsg(), chatWithAIReqDTO.getGoodsId());
    }

    @PostMapping(path={"/chatTest"}, produces={"text/event-stream"})
    public Flux<String> chatTestWithAi(@RequestBody ChatTestReqDTO req) {
        String fixedMaterial = null;
        String goodsDetail = null;
        if (req.getAccountId() != null && req.getGoodsId() != null) {
            String detailInfo;
            XianyuGoodsConfig config = this.goodsConfigMapper.selectByAccountAndGoodsId(req.getAccountId(), req.getGoodsId());
            if (config != null) {
                fixedMaterial = config.getFixedMaterial();
            }
            if ((detailInfo = this.goodsInfoService.getDetailInfoByGoodsId(req.getAccountId(), req.getGoodsId())) != null && !detailInfo.isEmpty()) {
                goodsDetail = detailInfo;
            }
        }
        return this.aiService.chatByRAGWithFixedMaterialStream(req.getMsg(), req.getGoodsId(), fixedMaterial, goodsDetail);
    }

    @PostMapping(value={"/status"})
    public ResultObject<AIStatusRespDTO> getAIStatus() {
        DynamicAIChatClientManager.AIStatusInfo statusInfo = this.dynamicAIChatClientManager.getStatusInfo();
        AIStatusRespDTO respDTO = new AIStatusRespDTO();
        respDTO.setEnabled(statusInfo.isEnabled());
        respDTO.setAvailable(statusInfo.isAvailable());
        respDTO.setApiKeyConfigured(statusInfo.isApiKeyConfigured());
        respDTO.setMessage(statusInfo.getMessage());
        respDTO.setBaseUrl(statusInfo.getBaseUrl());
        respDTO.setModel(statusInfo.getModel());
        return ResultObject.success(respDTO);
    }

    @PostMapping(value={"/putNewData"})
    public ResultObject<?> putNewData(@RequestBody PutNewDataToRAGReqDTO putNewDataToRAGReqDTO) {
        try {
            this.aiService.putDataToRAG(putNewDataToRAGReqDTO.getContent(), putNewDataToRAGReqDTO.getGoodsId());
            return ResultObject.success(null);
        }
        catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("\u5411\u91cf\u5e93\u672a\u521d\u59cb\u5316")) {
                return ResultObject.failed(1001, "\u8bf7\u5b8c\u6210AI\u914d\u7f6e\u518d\u4e0a\u4f20\u8d44\u6599");
            }
            throw e;
        }
    }

    @PostMapping(value={"/queryRAGData"})
    public ResultObject<List<RAGDataRespBO>> queryRAGData(@RequestBody PutNewDataToRAGReqDTO req) {
        List<RAGDataRespBO> data = this.aiService.queryRAGDataBygoodsId(req.getGoodsId());
        return ResultObject.success(data);
    }

    @PostMapping(value={"/deleteRAGData"})
    public ResultObject<?> deleteRAGData(@RequestBody DeleteRAGDataReqDTO req) {
        this.aiService.deleteRAGDataByDocumentId(req.getDocumentId());
        return ResultObject.success(null);
    }

    @PostMapping(value={"/saveFixedMaterial"})
    public ResultObject<?> saveFixedMaterial(@RequestBody FixedMaterialReqDTO req) {
        this.goodsConfigMapper.updateFixedMaterial(req.getAccountId(), req.getGoodsId(), req.getFixedMaterial());
        return ResultObject.success(null);
    }

    @PostMapping(value={"/getFixedMaterial"})
    public ResultObject<FixedMaterialRespDTO> getFixedMaterial(@RequestBody FixedMaterialReqDTO req) {
        XianyuGoodsConfig config = this.goodsConfigMapper.selectByAccountAndGoodsId(req.getAccountId(), req.getGoodsId());
        FixedMaterialRespDTO resp = new FixedMaterialRespDTO();
        if (config != null) {
            resp.setFixedMaterial(config.getFixedMaterial());
        }
        return ResultObject.success(resp);
    }

    @PostMapping(value={"/syncDetailToFixedMaterial"})
    public ResultObject<?> syncDetailToFixedMaterial(@RequestBody FixedMaterialReqDTO req) {
        String detailInfo = this.goodsInfoService.getDetailInfoByGoodsId(req.getAccountId(), req.getGoodsId());
        if (detailInfo != null && !detailInfo.isEmpty()) {
            this.goodsConfigMapper.updateFixedMaterial(req.getAccountId(), req.getGoodsId(), detailInfo);
            return ResultObject.success(null);
        }
        return ResultObject.failed("\u5546\u54c1\u8be6\u60c5\u4e3a\u7a7a\uff0c\u65e0\u6cd5\u540c\u6b65");
    }

    public static class ChatTestReqDTO {
        private Long accountId;
        private String goodsId;
        private String msg;

        public Long getAccountId() {
            return this.accountId;
        }

        public void setAccountId(Long accountId) {
            this.accountId = accountId;
        }

        public String getGoodsId() {
            return this.goodsId;
        }

        public void setGoodsId(String goodsId) {
            this.goodsId = goodsId;
        }

        public String getMsg() {
            return this.msg;
        }

        public void setMsg(String msg) {
            this.msg = msg;
        }
    }

    public static class AIStatusRespDTO {
        private boolean enabled;
        private boolean available;
        private boolean apiKeyConfigured;
        private String message;
        private String baseUrl;
        private String model;

        public boolean isEnabled() {
            return this.enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public boolean isAvailable() {
            return this.available;
        }

        public void setAvailable(boolean available) {
            this.available = available;
        }

        public boolean isApiKeyConfigured() {
            return this.apiKeyConfigured;
        }

        public void setApiKeyConfigured(boolean apiKeyConfigured) {
            this.apiKeyConfigured = apiKeyConfigured;
        }

        public String getMessage() {
            return this.message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getBaseUrl() {
            return this.baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getModel() {
            return this.model;
        }

        public void setModel(String model) {
            this.model = model;
        }
    }

    public static class FixedMaterialReqDTO {
        private Long accountId;
        private String goodsId;
        private String fixedMaterial;

        public Long getAccountId() {
            return this.accountId;
        }

        public void setAccountId(Long accountId) {
            this.accountId = accountId;
        }

        public String getGoodsId() {
            return this.goodsId;
        }

        public void setGoodsId(String goodsId) {
            this.goodsId = goodsId;
        }

        public String getFixedMaterial() {
            return this.fixedMaterial;
        }

        public void setFixedMaterial(String fixedMaterial) {
            this.fixedMaterial = fixedMaterial;
        }
    }

    public static class FixedMaterialRespDTO {
        private String fixedMaterial;

        public String getFixedMaterial() {
            return this.fixedMaterial;
        }

        public void setFixedMaterial(String fixedMaterial) {
            this.fixedMaterial = fixedMaterial;
        }
    }
}

