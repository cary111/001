package com.drone.ai;

import com.drone.model.Drone;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * AI 无人机属性生成器
 * 根据无人机名称和类型，基于预设规则库智能生成无人机的各项技术参数。
 *
 * 功能说明：
 * - 根据无人机名称智能推断类型
 * - 根据类型自动填充缺失的技术参数
 * - 生成规范的型号编码
 * - 生成专业的无人机描述文案
 *
 * 可扩展性：未来可对接外部 AI API（如 OpenAI、文心一言）实现更精准的生成
 */
@Component
public class AiDroneAttributeGenerator {

    // 日志记录器
    private static final Logger log = LoggerFactory.getLogger(AiDroneAttributeGenerator.class);

    // 随机数生成器，用于生成参数时引入随机波动
    private final Random random = new Random();

    // 无人机类型枚举列表
    private static final List<String> DRONE_TYPES = Arrays.asList(
            "四旋翼", "六旋翼", "八旋翼", "固定翼", "垂直起降固定翼", "直升机"
    );

    /**
     * 各类型典型参数配置
     * 索引对应 DRONE_TYPES：
     * [maxAltitude, maxSpeed, flightTime, payloadCapacity, controlRange, batteryCapacity, weight]
     *
     * 单位说明：
     * - maxAltitude: 米
     * - maxSpeed: km/h
     * - flightTime: 分钟
     * - payloadCapacity: 克
     * - controlRange: 公里
     * - batteryCapacity: mAh
     * - weight: 克
     */
    private static final double[][] TYPE_PARAMS = {
            {120, 72, 30, 500,  5,  5200, 800},      // 四旋翼：入门级，机动灵活
            {200, 60, 45, 2000, 8,  10000, 2500},    // 六旋翼：中型载重
            {300, 55, 50, 5000, 10, 16000, 5000},    // 八旋翼：大型载重
            {3000, 120, 120, 3000, 20, 20000, 4000}, // 固定翼：长续航，高速度
            {1500, 90, 90, 2500, 15, 15000, 3500},   // 垂直起降固定翼：兼顾垂直起降和高速飞行
            {500, 50, 60, 8000, 8, 12000, 6000}      // 直升机：大载重，中等速度
    };

    /**
     * 根据无人机信息自动填充 AI 生成的属性
     * 如果属性已有值，则跳过生成（避免覆盖用户手动输入的值）
     *
     * @param drone 无人机实体对象（会被直接修改）
     *
     * 生成流程：
     * 1. 推断类型（根据名称关键词匹配）
     * 2. 生成缺失的技术参数（基于类型参数库 + ±20% 随机波动）
     * 3. 生成型号编码
     * 4. 生成 AI 描述文案
     */
    public void fillAttributes(Drone drone) {
        // 如果已有完整的属性值，跳过生成（保留用户输入的值）
        if (drone.getMaxAltitude() != null && drone.getMaxSpeed() != null && drone.getAiDescription() != null) {
            return;
        }

        // ========== 步骤1: 推断类型 ==========
        if (drone.getType() == null || drone.getType().isEmpty()) {
            drone.setType(inferType(drone.getName()));
        }

        // 根据类型获取对应参数索引
        int typeIndex = DRONE_TYPES.indexOf(drone.getType());
        if (typeIndex < 0) {
            typeIndex = 0; // 默认为四旋翼
        }
        double[] params = TYPE_PARAMS[typeIndex];

        // ========== 步骤2: 生成缺失的技术参数 ==========
        // 加入 ±20% 随机波动，使数据更真实自然
        if (drone.getMaxAltitude() == null) {
            drone.setMaxAltitude(applyVariance(params[0]));
        }
        if (drone.getMaxSpeed() == null) {
            drone.setMaxSpeed(applyVariance(params[1]));
        }
        if (drone.getFlightTime() == null) {
            drone.setFlightTime((int) Math.round(applyVariance(params[2])));
        }
        if (drone.getPayloadCapacity() == null) {
            drone.setPayloadCapacity(applyVariance(params[3]));
        }
        if (drone.getControlRange() == null) {
            drone.setControlRange(applyVariance(params[4]));
        }
        if (drone.getBatteryCapacity() == null) {
            drone.setBatteryCapacity((int) Math.round(applyVariance(params[5])));
        }
        if (drone.getWeight() == null) {
            drone.setWeight(applyVariance(params[6]));
        }

        // ========== 步骤3: 生成型号 ==========
        if (drone.getModel() == null || drone.getModel().isEmpty()) {
            drone.setModel(generateModel(drone.getType(), drone.getName()));
        }

        // ========== 步骤4: 生成 AI 描述 ==========
        drone.setAiDescription(generateDescription(drone));

        // 记录生成日志
        log.info("AI 已为无人机 [{}] 生成属性: 类型={}, 最大高度={}m, 最大速度={}km/h, 续航={}min, 载重={}g",
                drone.getName(), drone.getType(), drone.getMaxAltitude(), drone.getMaxSpeed(),
                drone.getFlightTime(), drone.getPayloadCapacity());
    }

    /**
     * 根据无人机名称推断类型
     * 通过关键词匹配来猜测无人机类型
     *
     * @param name 无人机名称
     * @return 推断出的类型
     */
    private String inferType(String name) {
        if (name == null) return DRONE_TYPES.get(0);

        String lower = name.toLowerCase();
        // 关键词匹配（支持中英文）
        if (lower.contains("固定翼") || lower.contains("fixed")) return "固定翼";
        if (lower.contains("六旋") || lower.contains("hex")) return "六旋翼";
        if (lower.contains("八旋") || lower.contains("octo")) return "八旋翼";
        if (lower.contains("直升") || lower.contains("heli")) return "直升机";
        if (lower.contains("vtol") || lower.contains("垂直")) return "垂直起降固定翼";
        // 默认随机返回一种类型
        return DRONE_TYPES.get(random.nextInt(DRONE_TYPES.size()));
    }

    /**
     * 生成型号编码
     * 格式：AI-XXXX（如 AI-3847）
     */
    private String generateModel(String type, String name) {
        String prefix = "AI-";
        // 生成 1000-9999 之间的随机数
        String suffix = String.valueOf(1000 + random.nextInt(9000));
        return prefix + suffix;
    }

    /**
     * 生成无人机描述文案
     * 格式：【AI生成】XXX是一款XXX无人机，最大飞行高度XX米...
     */
    private String generateDescription(Drone drone) {
        return String.format(
                "【AI生成】%s是一款%s无人机，最大飞行高度%.0f米，最大速度%.0fkm/h，续航时间%d分钟，" +
                        "最大载重%.0f克，控制距离%.1f公里，电池容量%dmAh，整机重量%.0f克。适用于多种作业场景。",
                drone.getName(), drone.getType(), drone.getMaxAltitude(), drone.getMaxSpeed(),
                drone.getFlightTime(), drone.getPayloadCapacity(), drone.getControlRange(),
                drone.getBatteryCapacity(), drone.getWeight()
        );
    }

    /**
     * 对基础参数应用随机波动
     * 波动范围：±20%（即 0.8 ~ 1.2 倍）
     *
     * @param base 基础参数值
     * @return 波动后的参数值（保留两位小数）
     */
    private double applyVariance(double base) {
        // 生成 0.8 ~ 1.2 之间的随机系数
        double variance = 0.8 + random.nextDouble() * 0.4;
        // 计算结果并四舍五入保留两位小数
        return Math.round(base * variance * 100.0) / 100.0;
    }
}