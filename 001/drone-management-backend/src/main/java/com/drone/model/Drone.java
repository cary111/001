package com.drone.model;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 无人机实体类
 * 对应数据库 drone 表，存储无人机的基本信息和性能参数
 */
public class Drone {
    /** 主键 ID（自增） */
    private Long id;

    /** 无人机名称（必填） */
    @NotBlank(message = "无人机名称不能为空")
    private String name;

    /** 型号（如：M3-001） */
    private String model;

    /** 类型（消费级、迷你级、专业级、工业级、军用级） */
    private String type;

    /** 最大飞行高度（米） */
    private Double maxAltitude;

    /** 最大飞行速度（km/h） */
    private Double maxSpeed;

    /** 续航时间（分钟） */
    private Integer flightTime;

    /** 载重能力（克） */
    private Double payloadCapacity;

    /** 控制距离（公里） */
    private Double controlRange;

    /** 电池容量（mAh） */
    private Integer batteryCapacity;

    /** 重量（克） */
    private Double weight;

    /** AI 自动生成的描述文案 */
    private String aiDescription;

    /** 状态: 0-停用, 1-启用 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    // ==================== Getters and Setters ====================
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Double getMaxAltitude() { return maxAltitude; }
    public void setMaxAltitude(Double maxAltitude) { this.maxAltitude = maxAltitude; }

    public Double getMaxSpeed() { return maxSpeed; }
    public void setMaxSpeed(Double maxSpeed) { this.maxSpeed = maxSpeed; }

    public Integer getFlightTime() { return flightTime; }
    public void setFlightTime(Integer flightTime) { this.flightTime = flightTime; }

    public Double getPayloadCapacity() { return payloadCapacity; }
    public void setPayloadCapacity(Double payloadCapacity) { this.payloadCapacity = payloadCapacity; }

    public Double getControlRange() { return controlRange; }
    public void setControlRange(Double controlRange) { this.controlRange = controlRange; }

    public Integer getBatteryCapacity() { return batteryCapacity; }
    public void setBatteryCapacity(Integer batteryCapacity) { this.batteryCapacity = batteryCapacity; }

    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }

    public String getAiDescription() { return aiDescription; }
    public void setAiDescription(String aiDescription) { this.aiDescription = aiDescription; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}