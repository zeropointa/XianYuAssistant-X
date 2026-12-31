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
import com.feijimiao.xianyuassistant.controller.dto.AccountReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.AddAccountRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.DeleteAccountReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.DeleteAccountRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.GetAccountDetailReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.GetAccountDetailRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.GetAccountListRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.ManualAddAccountReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.UpdateAccountReqDTO;
import com.feijimiao.xianyuassistant.controller.dto.UpdateAccountRespDTO;
import com.feijimiao.xianyuassistant.entity.XianyuAccount;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.service.AccountService;
import com.feijimiao.xianyuassistant.utils.AccountDisplayNameUtils;
import java.util.List;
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
@RequestMapping(value={"/api/account"})
@CrossOrigin(origins={"*"})
public class AccountController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AccountController.class);
    @Autowired
    private XianyuAccountMapper accountMapper;
    @Autowired
    private AccountService accountService;
    @Autowired
    private AccountDisplayNameUtils accountDisplayNameUtils;

    @PostMapping(value={"/list"})
    public ResultObject<GetAccountListRespDTO> getAccountList() {
        try {
            List accounts = this.accountMapper.selectList(null);
            GetAccountListRespDTO respDTO = new GetAccountListRespDTO();
            respDTO.setAccounts(accounts);
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u8d26\u53f7\u5217\u8868\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u8d26\u53f7\u5217\u8868\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/add"})
    public ResultObject<AddAccountRespDTO> addAccount(@RequestBody AccountReqDTO reqDTO) {
        try {
            log.info("\u6dfb\u52a0\u8d26\u53f7\u8bf7\u6c42: accountNote={}", (Object)reqDTO.getAccountNote());
            if (reqDTO.getCookie() == null || reqDTO.getCookie().isEmpty()) {
                return ResultObject.failed("Cookie\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getAccountNote() != null && reqDTO.getAccountNote().length() > 100) {
                return ResultObject.failed("\u8d26\u53f7\u5907\u6ce8\u4e0d\u80fd\u8d85\u8fc7100\u4e2a\u5b57\u7b26");
            }
            if (reqDTO.getAutoConnect() != null && reqDTO.getAutoConnect() != 0 && reqDTO.getAutoConnect() != 1) {
                return ResultObject.failed("autoConnect\u53ea\u80fd\u4e3a0\u62161");
            }
            String unb = reqDTO.getUnb();
            if (unb == null || unb.isBlank()) {
                unb = this.extractUnbFromCookie(reqDTO.getCookie());
            }
            if (unb == null || unb.isBlank()) {
                return ResultObject.failed("\u65e0\u6cd5\u4eceCookie\u4e2d\u63d0\u53d6UNB\u4fe1\u606f");
            }
            Long accountId = this.accountService.saveAccountAndCookie(reqDTO.getAccountNote(), unb, reqDTO.getCookie());
            if (reqDTO.getAutoConnect() != null) {
                this.accountService.updateAccountAutoConnect(accountId, reqDTO.getAutoConnect());
            }
            AddAccountRespDTO respDTO = new AddAccountRespDTO();
            respDTO.setAccountId(accountId);
            respDTO.setMessage("\u6dfb\u52a0\u6210\u529f");
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u6dfb\u52a0\u8d26\u53f7\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u6dfb\u52a0\u8d26\u53f7\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/manualAdd"})
    public ResultObject<AddAccountRespDTO> manualAddAccount(@RequestBody ManualAddAccountReqDTO reqDTO) {
        try {
            log.info("\u624b\u52a8\u6dfb\u52a0\u8d26\u53f7\u8bf7\u6c42: accountNote={}", (Object)reqDTO.getAccountNote());
            if (reqDTO.getCookie() == null || reqDTO.getCookie().isEmpty()) {
                return ResultObject.failed("Cookie\u4e0d\u80fd\u4e3a\u7a7a");
            }
            String unb = this.extractUnbFromCookie(reqDTO.getCookie());
            if (unb == null || unb.isEmpty()) {
                return ResultObject.failed("\u65e0\u6cd5\u4eceCookie\u4e2d\u63d0\u53d6UNB\u4fe1\u606f");
            }
            Long existingAccountId = this.accountService.getAccountIdByUnb(unb);
            if (existingAccountId != null) {
                return ResultObject.failed("\u8d26\u53f7\u5df2\u5b58\u5728");
            }
            Long accountId = this.accountService.saveAccountAndCookie(reqDTO.getAccountNote(), unb, reqDTO.getCookie());
            AddAccountRespDTO respDTO = new AddAccountRespDTO();
            respDTO.setAccountId(accountId);
            respDTO.setMessage("\u6dfb\u52a0\u6210\u529f");
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u624b\u52a8\u6dfb\u52a0\u8d26\u53f7\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u6dfb\u52a0\u8d26\u53f7\u5931\u8d25: " + e.getMessage());
        }
    }

    private String extractUnbFromCookie(String cookie) {
        String[] cookieParts;
        if (cookie == null || cookie.isEmpty()) {
            return null;
        }
        for (String part : cookieParts = cookie.split(";\\s*")) {
            if (!part.startsWith("unb=")) continue;
            return part.substring(4);
        }
        return null;
    }

    @PostMapping(value={"/update"})
    public ResultObject<UpdateAccountRespDTO> updateAccount(@RequestBody UpdateAccountReqDTO reqDTO) {
        try {
            log.info("\u66f4\u65b0\u8d26\u53f7\u8bf7\u6c42: accountId={}", (Object)reqDTO.getAccountId());
            if (reqDTO.getAccountId() == null || reqDTO.getAccountId() <= 0L) {
                return ResultObject.failed("\u8d26\u53f7ID\u4e0d\u80fd\u4e3a\u7a7a");
            }
            if (reqDTO.getAccountNote() != null && reqDTO.getAccountNote().length() > 100) {
                return ResultObject.failed("\u8d26\u53f7\u5907\u6ce8\u4e0d\u80fd\u8d85\u8fc7100\u4e2a\u5b57\u7b26");
            }
            if (reqDTO.getAutoConnect() != null && reqDTO.getAutoConnect() != 0 && reqDTO.getAutoConnect() != 1) {
                return ResultObject.failed("autoConnect\u53ea\u80fd\u4e3a0\u62161");
            }
            XianyuAccount account = (XianyuAccount)this.accountMapper.selectById(reqDTO.getAccountId());
            if (account == null) {
                return ResultObject.failed("\u8d26\u53f7\u4e0d\u5b58\u5728");
            }
            if (reqDTO.getAccountNote() != null) {
                account.setAccountNote(reqDTO.getAccountNote());
            }
            this.accountMapper.updateById(account);
            if (reqDTO.getAccountNote() != null) {
                if (reqDTO.getAccountNote().isBlank()) {
                    this.accountDisplayNameUtils.clearCache(account.getId());
                } else {
                    this.accountDisplayNameUtils.updateCache(account.getId(), reqDTO.getAccountNote());
                }
            }
            if (reqDTO.getAutoConnect() != null) {
                this.accountService.updateAccountAutoConnect(reqDTO.getAccountId(), reqDTO.getAutoConnect());
            }
            UpdateAccountRespDTO respDTO = new UpdateAccountRespDTO();
            respDTO.setMessage("\u66f4\u65b0\u6210\u529f");
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u66f4\u65b0\u8d26\u53f7\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u66f4\u65b0\u8d26\u53f7\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/delete"})
    public ResultObject<DeleteAccountRespDTO> deleteAccount(@RequestBody DeleteAccountReqDTO reqDTO) {
        try {
            Long id = reqDTO.getAccountId();
            log.info("\u5220\u9664\u8d26\u53f7\u8bf7\u6c42: accountId={}", (Object)id);
            XianyuAccount account = (XianyuAccount)this.accountMapper.selectById(id);
            if (account == null) {
                return ResultObject.failed("\u8d26\u53f7\u4e0d\u5b58\u5728");
            }
            this.accountService.deleteAccountAndRelatedData(id);
            DeleteAccountRespDTO respDTO = new DeleteAccountRespDTO();
            respDTO.setMessage("\u5220\u9664\u6210\u529f");
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u5220\u9664\u8d26\u53f7\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u5220\u9664\u8d26\u53f7\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/detail"})
    public ResultObject<GetAccountDetailRespDTO> getAccountDetail(@RequestBody GetAccountDetailReqDTO reqDTO) {
        try {
            Long id = reqDTO.getAccountId();
            XianyuAccount account = (XianyuAccount)this.accountMapper.selectById(id);
            if (account == null) {
                return ResultObject.failed("\u8d26\u53f7\u4e0d\u5b58\u5728");
            }
            GetAccountDetailRespDTO respDTO = new GetAccountDetailRespDTO();
            respDTO.setAccount(account);
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u8d26\u53f7\u8be6\u60c5\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u8d26\u53f7\u8be6\u60c5\u5931\u8d25: " + e.getMessage());
        }
    }
}

