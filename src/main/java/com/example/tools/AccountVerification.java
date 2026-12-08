package com.example.tools;

import com.example.Service.Manage.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AccountVerification {

    @Autowired
    private final AccountService accountService;

    @Tool(description = "验证账号密码是否正确, account: 账号, password: 密码")
    public boolean verifyAccount(String account, String password) {
        return accountService.verifyAccount(account, password);
    }

}
