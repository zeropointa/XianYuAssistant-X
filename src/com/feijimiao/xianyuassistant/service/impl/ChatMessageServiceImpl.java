/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.MsgContextReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.MsgDTO;
import com.feijimiao.xianyuassistant.controller.dto.MsgListReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.MsgListRespDTO;
import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import com.feijimiao.xianyuassistant.entity.XianyuChatMessage;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuChatMessageMapper;
import com.feijimiao.xianyuassistant.service.ChatMessageService;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ChatMessageServiceImpl
implements ChatMessageService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(ChatMessageServiceImpl.class);
    @Autowired
    private XianyuChatMessageMapper chatMessageMapper;
    @Autowired
    private XianyuAccountMapper accountMapper;

    @Override
    public List<XianyuChatMessage> getMessagesByAccountId(Long accountId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        return this.chatMessageMapper.findByAccountId(accountId, pageSize, offset);
    }

    @Override
    public List<XianyuChatMessage> getMessagesBySessionId(String sessionId) {
        return this.chatMessageMapper.findBySId(sessionId);
    }

    @Override
    public ResultObject<MsgListRespDTO> getMessageList(MsgListReqDTO reqDTO) {
        try {
            int totalPage;
            XianyuAccount account;
            if (reqDTO.getXianyuAccountId() == null) {
                return ResultObject.validateFailed("xianyuAccountId\u4e0d\u80fd\u4e3a\u7a7a");
            }
            int pageNum = reqDTO.getPageNum() != null && reqDTO.getPageNum() > 0 ? reqDTO.getPageNum() : 1;
            int pageSize = reqDTO.getPageSize() != null && reqDTO.getPageSize() > 0 ? reqDTO.getPageSize() : 20;
            int offset = (pageNum - 1) * pageSize;
            String currentAccountUnb = null;
            if (reqDTO.getFilterCurrentAccount() != null && reqDTO.getFilterCurrentAccount().booleanValue() && (account = (XianyuAccount)this.accountMapper.selectById(reqDTO.getXianyuAccountId())) != null) {
                currentAccountUnb = account.getUnb();
            }
            int totalCount = this.chatMessageMapper.countMessages(reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), currentAccountUnb);
            List<XianyuChatMessage> messages = this.chatMessageMapper.findMessagesByPage(reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), currentAccountUnb, pageSize, offset);
            ArrayList<MsgDTO> msgDTOList = new ArrayList<MsgDTO>();
            if (messages != null) {
                for (XianyuChatMessage message : messages) {
                    MsgDTO msgDTO = new MsgDTO();
                    msgDTO.setId(message.getId());
                    msgDTO.setSId(message.getSId());
                    msgDTO.setContentType(message.getContentType());
                    msgDTO.setMsgContent(message.getMsgContent());
                    msgDTO.setXyGoodsId(message.getXyGoodsId());
                    msgDTO.setReminderUrl(message.getReminderUrl());
                    msgDTO.setSenderUserName(message.getSenderUserName());
                    msgDTO.setSenderUserId(message.getSenderUserId());
                    msgDTO.setMessageTime(message.getMessageTime());
                    msgDTOList.add(msgDTO);
                }
            }
            if ((totalPage = (int)Math.ceil((double)totalCount / (double)pageSize)) == 0 && totalCount > 0) {
                totalPage = 1;
            }
            MsgListRespDTO respDTO = new MsgListRespDTO();
            respDTO.setList(msgDTOList);
            respDTO.setTotalCount(totalCount);
            respDTO.setPageNum(pageNum);
            respDTO.setPageSize(pageSize);
            respDTO.setTotalPage(totalPage);
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u6d88\u606f\u5217\u8868\u5931\u8d25: accountId={}, xyGoodsId={}, filterCurrentAccount={}", new Object[]{reqDTO.getXianyuAccountId(), reqDTO.getXyGoodsId(), reqDTO.getFilterCurrentAccount(), e});
            return ResultObject.failed("\u67e5\u8be2\u6d88\u606f\u5217\u8868\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    public ResultObject<?> getContextMessages(MsgContextReqDTO reqDTO) {
        try {
            if (reqDTO == null || reqDTO.getXianyuAccountId() == null) {
                return ResultObject.validateFailed("xianyuAccountId\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (this.accountMapper.selectById(reqDTO.getXianyuAccountId()) == null) {
                return ResultObject.validateFailed("\u8d26\u53f7\u4e0d\u5b58\u5728");
            }
            if (reqDTO.getSid() == null || reqDTO.getSid().isEmpty()) {
                return ResultObject.validateFailed("sid\u4e0d\u80fd\u4e3a\u7a7a");
            }
            int limit = reqDTO.getLimit() == null ? 20 : Math.max(1, Math.min(100, reqDTO.getLimit()));
            int offset = reqDTO.getOffset() == null ? 0 : Math.max(0, reqDTO.getOffset());
            List<XianyuChatMessage> messages = this.chatMessageMapper.findRecentByAccountIdAndSId(reqDTO.getXianyuAccountId(), reqDTO.getSid(), limit, offset);
            ArrayList<MsgDTO> msgDTOList = new ArrayList<MsgDTO>();
            if (messages != null) {
                for (XianyuChatMessage message : messages) {
                    MsgDTO msgDTO = new MsgDTO();
                    msgDTO.setId(message.getId());
                    msgDTO.setSId(message.getSId());
                    msgDTO.setContentType(message.getContentType());
                    msgDTO.setMsgContent(message.getMsgContent());
                    msgDTO.setXyGoodsId(message.getXyGoodsId());
                    msgDTO.setReminderUrl(message.getReminderUrl());
                    msgDTO.setSenderUserName(message.getSenderUserName());
                    msgDTO.setSenderUserId(message.getSenderUserId());
                    msgDTO.setMessageTime(message.getMessageTime());
                    msgDTOList.add(msgDTO);
                }
            }
            return ResultObject.success(msgDTOList);
        }
        catch (Exception e) {
            log.error("\u67e5\u8be2\u4e0a\u4e0b\u6587\u6d88\u606f\u5931\u8d25: sid={}", (Object)reqDTO.getSid(), (Object)e);
            return ResultObject.failed("\u67e5\u8be2\u4e0a\u4e0b\u6587\u6d88\u606f\u5931\u8d25: " + e.getMessage());
        }
    }
}

