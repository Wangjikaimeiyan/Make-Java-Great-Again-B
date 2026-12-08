package com.example.Service.Manage;

import com.example.Pojo.LoginInfo;

public interface AccountService {
    LoginInfo login(String username, String password);

//    验证账号密码
    boolean verifyAccount(String account, String password);
}
