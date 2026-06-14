package com.drone.mapper;

import com.drone.model.Drone;
import java.util.List;

/**
 * 无人机数据访问层接口
 * 定义对 drone 表的 CRUD（增删改查）操作方法
 * MyBatis 会根据此接口自动生成实现类
 */
public interface DroneMapper {

    /**
     * 根据 ID 查询单条无人机记录
     * @param id 无人机主键 ID
     * @return 无人机实体对象，如果不存在返回 null
     */
    Drone selectById(Long id);

    /**
     * 条件查询无人机列表
     * 支持动态条件：名称模糊搜索、型号模糊搜索、类型精确匹配、状态筛选
     * @param drone 查询条件对象（属性为 null 时不作为查询条件）
     * @return 符合条件的无人机列表
     */
    List<Drone> selectList(Drone drone);

    /**
     * 新增无人机记录
     * @param drone 无人机实体对象（包含要插入的数据）
     * @return 影响的行数（通常为1）
     */
    int insert(Drone drone);

    /**
     * 根据 ID 更新无人机记录
     * 支持动态更新：只有非 null 的属性才会更新
     * @param drone 无人机实体对象（必须包含 ID）
     * @return 影响的行数（通常为1）
     */
    int updateById(Drone drone);

    /**
     * 根据 ID 删除无人机记录
     * @param id 无人机主键 ID
     * @return 影响的行数（通常为1）
     */
    int deleteById(Long id);
}