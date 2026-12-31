/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 */
package com.feijimiao.xianyuassistant.controller;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.MsgContextReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.MsgListReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.MsgListRespDTO;
import com.feijimiao.xianyuassistant.service.ChatMessageService;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/msg"})
@CrossOrigin(origins={"*"})
public class MsgController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(MsgController.class);
    @Autowired
    private ChatMessageService chatMessageService;

    @PostMapping(value={"/list"})
    public ResultObject<MsgListRespDTO> getMessageList(@RequestBody MsgListReqDTO reqDTO) {
        try {
            log.info("\u67e5\u8be2\u6d88\u606f\u5217\u8868\u8bf7\u6c42: xianyuAccountId={}, xyGoodsId={}, filterCurrentAccount={}, pageNum={}, pageSize={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), reqDTO.getFilterCurrentAccount(), reqDTO.getPageNum(), reqDTO.getPageSize()});
            return this.chatMessageService.getMessageList(reqDTO);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u6d88\u606f\u5217\u8868\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2\u6d88\u606f\u5217\u8868\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/context"})
    public ResultObject<?> getContextMessages(@RequestBody MsgContextReqDTO reqDTO) {
        try {
            log.info("\u67e5\u8be2\u4e0a\u4e0b\u6587\u6d88\u606f\u8bf7\u6c42: xianyuAccountId={}, sid={}, limit={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getSid(), reqDTO.getLimit()});
            return this.chatMessageService.getContextMessages(reqDTO);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u4e0a\u4e0b\u6587\u6d88\u606f\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u67e5\u8be2\u4e0a\u4e0b\u6587\u6d88\u606f\u5931\u8d25: " + e.getMessage());
        }
    }
}

