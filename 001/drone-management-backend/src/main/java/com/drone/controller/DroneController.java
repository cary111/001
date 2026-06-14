package com.drone.controller;

import com.drone.common.PageResult;
import com.drone.common.Result;
import com.drone.dto.DroneDTO;
import com.drone.model.Drone;
import com.drone.service.DroneService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 无人机管理控制器
 * 提供无人机 CRUD（增删改查）REST API 接口
 * 所有接口路径前缀为 /api/drones
 */
@RestController
@RequestMapping("/api/drones")
public class DroneController {

    // 注入无人机服务接口，通过构造器注入实现依赖解耦
    private final DroneService droneService;

    /**
     * 构造函数，Spring 自动注入 DroneService 实例
     * @param droneService 无人机服务实现类
     */
    public DroneController(DroneService droneService) {
        this.droneService = droneService;
    }

    /**
     * 根据 ID 查询单个无人机详情
     * @param id 无人机 ID
     * @return 返回包含无人机详情的响应对象
     */
    @GetMapping("/{id}")
    public Result<Drone> getById(@PathVariable Long id) {
        Drone drone = droneService.findById(id);
        return Result.success(drone);
    }

    /**
     * 分页查询无人机列表
     * @param droneDTO 查询条件（包含名称、类型、状态等筛选条件）
     * @param pageNum 页码（默认第1页）
     * @param pageSize 每页条数（默认10条）
     * @return 返回分页结果对象
     */
    @GetMapping("/page")
    public Result<PageResult<Drone>> getPage(
            DroneDTO droneDTO,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<Drone> page = droneService.findPage(droneDTO, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 查询所有无人机（不分页）
     * @param droneDTO 查询条件（可选）
     * @return 返回无人机列表
     */
    @GetMapping
    public Result<?> getAll(DroneDTO droneDTO) {
        return Result.success(droneService.findAll(droneDTO));
    }

    /**
     * 新增无人机
     * @param droneDTO 无人机数据（包含名称、型号、类型等字段）
     * @return 返回创建成功的无人机对象（包含自动生成的 ID 和 AI 描述）
     */
    @PostMapping
    public Result<Drone> create(@Valid @RequestBody DroneDTO droneDTO) {
        Drone drone = droneService.create(droneDTO);
        return Result.success(drone);
    }

    /**
     * 更新无人机信息
     * @param droneDTO 无人机数据（必须包含 ID 字段）
     * @return 返回更新后的无人机对象
     */
    @PutMapping
    public Result<Drone> update(@Valid @RequestBody DroneDTO droneDTO) {
        Drone drone = droneService.update(droneDTO);
        return Result.success(drone);
    }

    /**
     * 删除无人机
     * @param id 无人机 ID
     * @return 返回删除成功的响应
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        droneService.deleteById(id);
        return Result.success();
    }
}