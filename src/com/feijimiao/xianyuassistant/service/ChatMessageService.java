/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.MsgContextReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.MsgListReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.MsgListRespDTO;
import com.feijimiao.xianyuassistant.entity.XianyuChatMessage;
import java.util.List;

public interface ChatMessageService {
    public List<XianyuChatMessage> getMessagesByAccountId(Long var1, int var2, int var3);

    public List<XianyuChatMessage> getMessagesBySessionId(String var1);

    public ResultObject<MsgListRespDTO> getMessageList(MsgListReqDTO var1);

    public ResultObject<?> getContextMessages(MsgContextReqDTO var1);
}

