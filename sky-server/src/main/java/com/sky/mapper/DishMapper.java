package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface DishMapper {

    /**
     * 根据分类id查询菜品数量
     * @param categoryId
     * @return
     */
    @Select("select count(id) from dish where category_id = #{categoryId}")
    Integer countByCategoryId(Long categoryId);

    /**
     * 插入菜品数据
     * @param dish
     */
    @AutoFill(OperationType.INSERT)
    void insert(Dish dish);

    Page<DishVO> pageQuery(DishPageQueryDTO dishPageQueryDTO);

    @Select("select * from dish where id = #{id}")
    Dish getById(Long id);

    /**
     * 根据主键删除菜品
     * @param id
     */
    @Delete("DELETE FROM dish WHERE dish.id = #{id}")
    void deleteById(Long id);

    /**
     * 根据ids删除菜品
     * @param ids
     */
    void deleteByIds(List<Long> ids);


    /**
     * 根据传入数据修改菜品
     * @return
     */
    void update(DishDTO dishDTO);
    /**
     * 根据分类ID查询菜品
     */


    List<Dish> list(Dish dish);
    @Select("SELECT d.* FROM dish d left join setmeal_dish s on d.id = s.dish_id where s.setmeal_id = #{setmealId};")
    List<Dish> getBySetmealId(Long setmealId);

    Integer startOrStop(Long id);

    /**
     * 根据条件统计菜品数量
     * @param map
     * @return
     */
    Integer countByMap(Map map);
}
