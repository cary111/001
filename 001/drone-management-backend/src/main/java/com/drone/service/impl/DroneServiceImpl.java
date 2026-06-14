package com.drone.service.impl;

import com.drone.ai.AiDroneAttributeGenerator;
import com.drone.common.PageResult;
import com.drone.dto.DroneDTO;
import com.drone.mapper.DroneMapper;
import com.drone.model.Drone;
import com.drone.service.DroneService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 无人机服务实现类
 * 实现无人机的 CRUD 业务逻辑，包含 AI 属性生成功能
 */
@Service
public class DroneServiceImpl implements DroneService {

    // 无人机数据访问层接口
    private final DroneMapper droneMapper;
    // AI 属性生成器，用于自动生成无人机描述
    private final AiDroneAttributeGenerator aiGenerator;

    /**
     * 构造函数，Spring 自动注入依赖
     * @param droneMapper 无人机数据访问层
     * @param aiGenerator AI 属性生成器
     */
    public DroneServiceImpl(DroneMapper droneMapper, AiDroneAttributeGenerator aiGenerator) {
        this.droneMapper = droneMapper;
        this.aiGenerator = aiGenerator;
    }

    /**
     * 根据 ID 查询无人机
     * @param id 无人机 ID
     * @return 无人机实体对象，如果不存在返回 null
     */
    @Override
    public Drone findById(Long id) {
        return droneMapper.selectById(id);
    }

    /**
     * 分页查询无人机列表
     * @param droneDTO 查询条件（名称、类型、状态等）
     * @param pageNum 页码（从1开始）
     * @param pageSize 每页条数
     * @return 分页结果对象，包含数据列表和分页信息
     */
    @Override
    public PageResult<Drone> findPage(DroneDTO droneDTO, int pageNum, int pageSize) {
        // 使用 PageHelper 开启分页
        PageHelper.startPage(pageNum, pageSize);
        
        // 将 DTO 转换为实体对象作为查询条件
        Drone condition = new Drone();
        BeanUtils.copyProperties(droneDTO, condition);
        
        // 执行查询
        List<Drone> list = droneMapper.selectList(condition);
        
        // 将结果封装为分页对象
        PageInfo<Drone> pageInfo = new PageInfo<>(list);
        return new PageResult<>(
                pageInfo.getList(),
                pageInfo.getPageNum(),
                pageInfo.getPageSize(),
                pageInfo.getTotal(),
                pageInfo.getPages()
        );
    }

    /**
     * 查询所有无人机（不分页）
     * @param droneDTO 查询条件（可选）
     * @return 无人机列表
     */
    @Override
    public List<Drone> findAll(DroneDTO droneDTO) {
        Drone condition = new Drone();
        BeanUtils.copyProperties(droneDTO, condition);
        return droneMapper.selectList(condition);
    }

    /**
     * 创建新无人机
     * 自动调用 AI 生成无人机描述属性
     * @param droneDTO 无人机数据传输对象
     * @return 创建成功的无人机实体（包含自动生成的 ID 和 AI 描述）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)  // 开启事务，任何异常回滚
    public Drone create(DroneDTO droneDTO) {
        // 创建无人机实体对象
        Drone drone = new Drone();
        // 将 DTO 属性复制到实体
        BeanUtils.copyProperties(droneDTO, drone);

        // ✨ 调用 AI 自动生成无人机描述属性
        aiGenerator.fillAttributes(drone);

        // 设置默认状态为启用（1）
        drone.setStatus(drone.getStatus() != null ? drone.getStatus() : 1);
        // 设置创建时间和更新时间
        drone.setCreateTime(LocalDateTime.now());
        drone.setUpdateTime(LocalDateTime.now());

        // 插入数据库
        droneMapper.insert(drone);
        return drone;
    }

    /**
     * 更新无人机信息
     * @param droneDTO 无人机数据（必须包含 ID）
     * @return 更新后的无人机实体
     * @throws RuntimeException 如果无人机不存在
     */
    @Override
    @Transactional(rollbackFor = Exception.class)  // 开启事务
    public Drone update(DroneDTO droneDTO) {
        // 根据 ID 查询数据库中的无人机
        Drone drone = droneMapper.selectById(droneDTO.getId());
        
        // 如果不存在，抛出异常
        if (drone == null) {
            throw new RuntimeException("无人机不存在，ID: " + droneDTO.getId());
        }
        
        // 更新属性（会覆盖原有值）
        BeanUtils.copyProperties(droneDTO, drone);
        // 更新时间戳
        drone.setUpdateTime(LocalDateTime.now());
        
        // 执行更新
        droneMapper.updateById(drone);
        return drone;
    }

    /**
     * 删除无人机
     * @param id 无人机 ID
     * @throws RuntimeException 如果无人机不存在
     */
    @Override
    @Transactional(rollbackFor = Exception.class)  // 开启事务
    public void deleteById(Long id) {
        // 先查询确认存在
        Drone drone = droneMapper.selectById(id);
        if (drone == null) {
            throw new RuntimeException("无人机不存在，ID: " + id);
        }
        // 执行删除
        droneMapper.deleteById(id);
    }
}