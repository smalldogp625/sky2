package com.sky.controller.admin;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.Set;

@RestController
@Slf4j
@RequestMapping("/admin/dish")
@Api(tags = "新增菜品")
public class DishController {
    @Autowired
    private DishService dishService;
    @Autowired
    private RedisTemplate<Object, Object> redisTemplate;

    /**
     * 新增菜品
     * @param dishDTO
     * @return
     */
    @PostMapping
    @ApiOperation("新增菜品")
    public Result save(@RequestBody DishDTO dishDTO){
        log.info("新增菜品{}",dishDTO);
        dishService.saveWithFlavor(dishDTO);
        //修改了数据清除缓存
        String key = "dish_" + dishDTO.getCategoryId();
        cacheClean(key);


        return Result.success();
    }
    /**
     * 分页查询
     */
    @GetMapping("/page")
    @ApiOperation("菜品分页查询")
    public Result page(DishPageQueryDTO dishPageQueryDTO){
        log.info("分页查询{}", dishPageQueryDTO);
        PageResult pageResult =  dishService.pageQuery(dishPageQueryDTO);
        return Result.success(pageResult);
    }
    /**
     * 删除和批量删除菜品
     */
    @DeleteMapping
    @ApiOperation("批量删除菜品")
    public Result deleteDish(@RequestParam List<Long> ids){
        log.info("删除菜品的id:{}",ids);
        dishService.deleteById(ids);
        //清除全部缓存
        cacheClean("dish_*");

        return Result.success();
    }

    /**
     * 通过ID回显菜品信息
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @ApiOperation("通过ID回显菜品信息")
    public Result<DishVO> getById(@PathVariable Long id){

        log.info("查询回显{}",id);
        DishVO dishVO =  dishService.getByIdWithFlavor(id);


        return Result.success(dishVO);
    }

    /**
     * 根据传入数据修改菜品
     * @return
     */
    @PutMapping
    @ApiOperation("修改菜品")
    public Result update(@RequestBody DishDTO dishDTO){
        log.info("修改菜品的信息：{}",dishDTO);

        dishService.updateWithFlavors(dishDTO);

        //清除全部缓存
        cacheClean("dish_*");
        return Result.success();
    }
    /**
     * 根据分类ID查询菜品
     */

    @GetMapping("/list")
    @ApiOperation("根据分类id查询菜品信息")
    public Result<List<Dish>> list(Long categoryId){

        List<Dish> dishList = dishService.list(categoryId);

        return Result.success(dishList);

    }
    @PostMapping("/status/{status}")
    @ApiOperation("起售停售")
    public Result startOrStop(@PathVariable Integer status , Long id){
        log.info("起售停售: {}", status);

        dishService.startOrStop(status , id);

        return Result.success();

    }

    /**
     * 清除缓存
     * @param pattern
     */
    private void cacheClean(String pattern){
        log.info("清除缓存：{}", pattern);
        Set keys = redisTemplate.keys(pattern);
        redisTemplate.delete(keys);
    }





}
