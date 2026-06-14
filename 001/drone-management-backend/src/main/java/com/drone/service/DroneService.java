package com.drone.service;

import com.drone.common.PageResult;
import com.drone.dto.DroneDTO;
import com.drone.model.Drone;

import java.util.List;

/**
 * 无人机服务层接口
 * 定义无人机的业务操作方法
 * 面向 Controller 层，提供业务逻辑处理的能力
 */
public interface DroneService {

    /**
     * 根据 ID 查询单个无人机
     * @param id 无人机 ID
     * @return 无人机实体对象
     */
    Drone findById(Long id);

    /**
     * 分页查询无人机列表
     * @param droneDTO 查询条件（名称、类型、状态等筛选条件）
     * @param pageNum 页码（从1开始）
     * @param pageSize 每页条数
     * @return 分页结果对象（包含数据列表和分页信息）
     */
    PageResult<Drone> findPage(DroneDTO droneDTO, int pageNum, int pageSize);

    /**
     * 查询所有无人机（不分页）
     * @param droneDTO 查询条件（可选，用于筛选）
     * @return 无人机列表
     */
    List<Drone> findAll(DroneDTO droneDTO);

    /**
     * 创建新无人机
     * 自动调用 AI 生成无人机描述属性
     * @param droneDTO 无人机数据传输对象
     * @return 创建成功的无人机实体（包含自动生成的 ID）
     */
    Drone create(DroneDTO droneDTO);

    /**
     * 更新无人机信息
     * @param droneDTO 无人机数据（必须包含 ID）
     * @return 更新后的无人机实体
     */
    Drone update(DroneDTO droneDTO);

    /**
     * 删除无人机
     * @param id 无人机 ID
     */
    void deleteById(Long id);
}