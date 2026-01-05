package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class OrderTask {
    @Autowired
    private OrderMapper orderMapper;

    /**
     * 定时处理超时未支付订单
     */
    @Scheduled(cron = "0 * * * * ? ")
/*    @Scheduled(cron = "0/5 * * * * ?")*/
    public void processOrdersOverTime(){
/*        log.info("定时处理超时未支付订单");*/
        LocalDateTime time = LocalDateTime.now().plusMinutes(-15);

        //查询当前所有订单
        List<Orders> ordersList = orderMapper.getByStatusAndLocalDateTime(Orders.PENDING_PAYMENT,time);

        //遍历设置状态，取消订单，取消时间，update数据库
        if(ordersList!=null){
            for (Orders order : ordersList) {
                order.setStatus(Orders.CANCELLED);
                order.setCancelTime(LocalDateTime.now());
                order.setCancelReason("用户超时未支付");
                orderMapper.update(order);
            }
        }
    }
    /**
     * 每天凌晨1点处理未派送完成的订单
     */
    @Scheduled(cron = "0 0 1 * * ? ")
/*    @Scheduled(cron = "3/10 * * * * ?")*/
    public void processOrdersComplete(){
/*        log.info("每天凌晨1点处理未派送完成的订单");*/
        LocalDateTime time = LocalDateTime.now().plusMinutes(-60);

        //查询当前所有订单
        List<Orders> ordersList = orderMapper.getByStatusAndLocalDateTime(Orders.DELIVERY_IN_PROGRESS,time);

        //遍历设置状态，取消订单，取消时间，update数据库
        if(ordersList!=null){
            for (Orders order : ordersList) {
                order.setStatus(Orders.COMPLETED);
                orderMapper.update(order);
            }
        }
    }

}
