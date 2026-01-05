package com.sky.controller.admin;

import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@RequestMapping("/admin/shop")
@Api(tags = "店铺设置")
public class ShopController {
    private static final String KEY = "SHOP_STATUS" ;

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 设置店铺状态
     * @return
     */
    @PutMapping("/{status}")
    @ApiOperation("设置店铺的营业状态")
    public Result setStatus(@PathVariable Integer status){
        log.info("店铺的营业状态：{}", status == 1? "设置营业中" :"设置打样");

        redisTemplate.opsForValue().set(KEY, status);
        return Result.success();
    }


    /**
     * 获取店铺状态
     * @return
     */
    @GetMapping("/status")
    @ApiOperation("服务端查看店铺的营业状态")
    public Result<Integer> getStatus(){

        Integer status = (Integer) redisTemplate.opsForValue().get(KEY);
        log.info("店铺的营业状态是：{}", status == 1? "营业中" :"打样中");

        return Result.success(status);
    }
}
