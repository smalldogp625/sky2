package com.sky.service.impl;


import com.alibaba.fastjson.JSONObject;
import com.sky.constant.MessageConstant;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.exception.LoginFailedException;
import com.sky.mapper.UserMapper;
import com.sky.properties.WeChatProperties;
import com.sky.service.UserService;
import com.sky.utils.HttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private WeChatProperties weChatProperties;


    private static final String WX_LOGIN = "https://api.weixin.qq.com/sns/jscode2session";



    /**
     * 实现微信登录用户类
     * @param userLoginDTO
     * @return
     */
    @Override
    public User login(UserLoginDTO userLoginDTO) {
        //使用HTTP向微信发送GET请求；解析返回的JSON数据openid

       String openId = getOpenId(userLoginDTO);


        //判断openId是否为空，为空抛出登陆异常

        if(openId == null){
            log.info("登录失败，code无效");
            throw new LoginFailedException(MessageConstant.LOGIN_FAILED);
        }

        //判断是否是平台新用户，插入数据
        User user = userMapper.getByOpenId(openId);

        if(user == null){
            user = User.builder()
                    .openid(openId)
                    .createTime(LocalDateTime.now())
                    .build();
            userMapper.insert(user);
        }
        //返回结果
        return user;
    }

    /**
     * 通过userLoginDTO获取openid
     * @param userLoginDTO
     * @return
     */
    private String getOpenId(UserLoginDTO userLoginDTO){
        HashMap<String, String> params = new HashMap<>();
        params.put("appid", weChatProperties.getAppid());
        params.put("secret", weChatProperties.getSecret());
        params.put("js_code", userLoginDTO.getCode());
        params.put("grant_type", "authorization_code");

        String json = HttpClientUtil.doGet(WX_LOGIN, params);

        JSONObject jsonObject = JSONObject.parseObject(json);

        String openId = jsonObject.getString("openid");

        return openId;

    }


}
