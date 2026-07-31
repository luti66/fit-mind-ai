package com.fitmind.tools;

import com.fitmind.tools.ToolModels.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Core service for all fitness-related calculations.
 *
 * This is the pure-logic layer — no Spring AI dependencies.
 * Each public method maps 1:1 to a tool exposed via Spring AI Function Calling.
 */
@Service
public class FitnessToolService {

    // ================================================================
    //  BMI Tool
    // ================================================================

    /**
     * Calculate BMI with WHO classification and stage-appropriate advice.
     *
     * Formula: weight(kg) / height(m)²
     * WHO classification thresholds for Asian populations.
     */
    public BmiResult calculateBmi(int heightCm, BigDecimal weightKg) {
        BigDecimal heightM = BigDecimal.valueOf(heightCm)
                .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        BigDecimal bmi = weightKg.divide(heightM.multiply(heightM), 1, RoundingMode.HALF_UP);
        double bmiVal = bmi.doubleValue();

        String category;
        String advice;

        if (bmiVal < 18.5) {
            category = "Underweight (偏瘦)";
            advice = "当前偏瘦，建议均衡饮食、增加优质蛋白摄入和适当力量训练。";
        } else if (bmiVal < 24.0) {
            category = "Normal (正常范围)";
            advice = "体重在健康范围内，继续保持均衡饮食和规律运动可维持良好状态。";
        } else if (bmiVal < 27.0) {
            category = "Overweight (超重)";
            advice = "轻微超重，建议控制热量摄入并增加日常活动量。";
        } else if (bmiVal < 30.0) {
            category = "Moderate Obesity (中度肥胖)";
            advice = "进入肥胖区间，建议制定系统的减脂计划：控制饮食热量、增加低冲击有氧运动。";
        } else if (bmiVal < 35.0) {
            category = "Severe Obesity (重度肥胖)";
            advice = "大体重阶段优先低冲击运动（步行、椭圆机、游泳），稳定热量缺口，避免跑跳和高冲击 HIIT。";
        } else {
            category = "Extreme Obesity (极重度肥胖)";
            advice = "极重度肥胖阶段，建议在医生指导下进行减重。运动以关节保护为优先：水中运动、坐姿训练、短时步行。";
        }

        return new BmiResult(bmi, category, advice);
    }

    // ================================================================
    //  Calorie Estimation Tool
    // ================================================================

    /**
     * A small built-in food database keyed by Chinese and English food names.
     * Values are [calories_per_100g, protein_g, fat_g, carbs_g].
     *
     * In production this would be replaced with a real food database API.
     */
    private static final Map<String, double[]> FOOD_DB = new LinkedHashMap<>();

    static {
        // Staple foods (主食)
        FOOD_DB.put("rice",          new double[]{116, 2.6, 0.3, 25.9});
        FOOD_DB.put("白米饭",          new double[]{116, 2.6, 0.3, 25.9});
        FOOD_DB.put("noodle",        new double[]{138, 4.1, 0.5, 28.5});
        FOOD_DB.put("面条",            new double[]{138, 4.1, 0.5, 28.5});
        FOOD_DB.put("bread",         new double[]{265, 8.0, 3.2, 49.0});
        FOOD_DB.put("馒头",            new double[]{221, 7.0, 1.1, 44.2});
        FOOD_DB.put("steamed bread", new double[]{221, 7.0, 1.1, 44.2});

        // Protein (蛋白质)
        FOOD_DB.put("chicken breast",  new double[]{165, 31.0, 3.6, 0.0});
        FOOD_DB.put("鸡胸肉",            new double[]{165, 31.0, 3.6, 0.0});
        FOOD_DB.put("egg",             new double[]{155, 13.0, 11.0, 1.1});
        FOOD_DB.put("鸡蛋",              new double[]{155, 13.0, 11.0, 1.1});
        FOOD_DB.put("beef",           new double[]{250, 26.0, 15.0, 0.0});
        FOOD_DB.put("牛肉",             new double[]{250, 26.0, 15.0, 0.0});
        FOOD_DB.put("fish",           new double[]{100, 19.0, 2.0, 0.0});
        FOOD_DB.put("鱼",              new double[]{100, 19.0, 2.0, 0.0});
        FOOD_DB.put("tofu",           new double[]{76,  8.0,  4.8, 1.9});
        FOOD_DB.put("豆腐",             new double[]{76,  8.0,  4.8, 1.9});

        // Vegetables (蔬菜)
        FOOD_DB.put("broccoli",    new double[]{34,  2.8, 0.4, 6.6});
        FOOD_DB.put("西兰花",        new double[]{34,  2.8, 0.4, 6.6});
        FOOD_DB.put("cucumber",    new double[]{15,  0.7, 0.1, 3.6});
        FOOD_DB.put("黄瓜",          new double[]{15,  0.7, 0.1, 3.6});
        FOOD_DB.put("tomato",      new double[]{18,  0.9, 0.2, 3.9});
        FOOD_DB.put("番茄",          new double[]{18,  0.9, 0.2, 3.9});

        // Fruits (水果)
        FOOD_DB.put("apple",   new double[]{52,  0.3, 0.2, 14.0});
        FOOD_DB.put("苹果",      new double[]{52,  0.3, 0.2, 14.0});
        FOOD_DB.put("banana",   new double[]{89,  1.1, 0.3, 23.0});
        FOOD_DB.put("香蕉",      new double[]{89,  1.1, 0.3, 23.0});

        // Takeout / dishes (外卖 / 菜品)
        FOOD_DB.put("fried rice",    new double[]{180, 4.5,  5.0, 30.0});
        FOOD_DB.put("蛋炒饭",          new double[]{180, 4.5,  5.0, 30.0});
        FOOD_DB.put("stir fry",      new double[]{150, 8.0,  8.0, 12.0});
        FOOD_DB.put("炒菜",            new double[]{150, 8.0,  8.0, 12.0});
        FOOD_DB.put("hotpot",        new double[]{250, 15.0, 18.0, 6.0});
        FOOD_DB.put("火锅",            new double[]{250, 15.0, 18.0, 6.0});
        FOOD_DB.put("dumpling",      new double[]{150, 6.0,  5.0, 20.0});
        FOOD_DB.put("饺子",            new double[]{150, 6.0,  5.0, 20.0});
        FOOD_DB.put("rice noodle",   new double[]{110, 2.0,  1.0, 23.0});
        FOOD_DB.put("米粉",            new double[]{110, 2.0,  1.0, 23.0});

        // Category-based fallback values (cal/100g, protein, fat, carbs)
        FOOD_DB.put("__staple__",     new double[]{200, 5.0,  2.0, 40.0});
        FOOD_DB.put("__protein__",    new double[]{180, 25.0, 8.0, 1.0});
        FOOD_DB.put("__vegetable__",  new double[]{25,  1.5,  0.3, 5.0});
        FOOD_DB.put("__fruit__",      new double[]{60,  0.5,  0.2, 15.0});
        FOOD_DB.put("__takeout__",    new double[]{180, 8.0,  10.0, 18.0});
        FOOD_DB.put("__default__",    new double[]{120, 5.0,  4.0, 16.0});
    }

    public CalorieResult estimateFood(String foodName, BigDecimal amountGrams) {
        double grams = amountGrams.doubleValue();
        String nameLower = foodName.toLowerCase().trim();
        String matchType;
        double[] per100;

        // 1. Exact match
        if (FOOD_DB.containsKey(nameLower)) {
            per100 = FOOD_DB.get(nameLower);
            matchType = "exact_match";
        }
        // 2. Partial match (food name contains a known keyword)
        else {
            per100 = matchByKeyword(nameLower);
            matchType = per100 != null ? "category_estimate" : "generic_estimate";
            if (per100 == null) {
                per100 = FOOD_DB.get("__default__");
            }
        }

        double factor = grams / 100.0;
        BigDecimal calories = BigDecimal.valueOf(per100[0] * factor).setScale(0, RoundingMode.HALF_UP);
        BigDecimal protein  = BigDecimal.valueOf(per100[1] * factor).setScale(1, RoundingMode.HALF_UP);
        BigDecimal fat      = BigDecimal.valueOf(per100[2] * factor).setScale(1, RoundingMode.HALF_UP);
        BigDecimal carbs    = BigDecimal.valueOf(per100[3] * factor).setScale(1, RoundingMode.HALF_UP);

        return new CalorieResult(foodName, calories, protein, fat, carbs, matchType);
    }

    private double[] matchByKeyword(String nameLower) {
        if (nameLower.contains("chicken") || nameLower.contains("鸡") || nameLower.contains("beef")
                || nameLower.contains("牛肉") || nameLower.contains("fish") || nameLower.contains("鱼")
                || nameLower.contains("egg") || nameLower.contains("蛋") || nameLower.contains("tofu")
                || nameLower.contains("豆腐") || nameLower.contains("meat") || nameLower.contains("肉")) {
            return FOOD_DB.get("__protein__");
        }
        if (nameLower.contains("rice") || nameLower.contains("noodle") || nameLower.contains("面")
                || nameLower.contains("bread") || nameLower.contains("馒头") || nameLower.contains("dumpling")
                || nameLower.contains("饺子") || nameLower.contains("wonton") || nameLower.contains("馄饨")) {
            return FOOD_DB.get("__staple__");
        }
        if (nameLower.contains("broccoli") || nameLower.contains("西兰花") || nameLower.contains("cucumber")
                || nameLower.contains("黄瓜") || nameLower.contains("tomato") || nameLower.contains("番茄")
                || nameLower.contains("vegetable") || nameLower.contains("蔬菜") || nameLower.contains("salad")
                || nameLower.contains("沙拉")) {
            return FOOD_DB.get("__vegetable__");
        }
        if (nameLower.contains("apple") || nameLower.contains("苹果") || nameLower.contains("banana")
                || nameLower.contains("香蕉") || nameLower.contains("fruit") || nameLower.contains("水果")) {
            return FOOD_DB.get("__fruit__");
        }
        if (nameLower.contains("takeout") || nameLower.contains("外卖") || nameLower.contains("hotpot")
                || nameLower.contains("火锅") || nameLower.contains("fried") || nameLower.contains("炒")
                || nameLower.contains("stir") || nameLower.contains("restaurant") || nameLower.contains("餐厅")) {
            return FOOD_DB.get("__takeout__");
        }
        return null;
    }

    // ================================================================
    //  Weight Analysis Tool
    // ================================================================

    /**
     * Analyze weight trend and provide assessment.
     *
     * Healthy rate: 0.5–1.0 kg/week for most people.
     * Too fast > 1.0 kg/week may indicate muscle loss or unsustainable methods.
     * Plateau: change < 0.2 kg/week for 2+ weeks.
     */
    public WeightAnalysisResult analyzeWeight(BigDecimal current, BigDecimal weekAgo, BigDecimal monthAgo) {
        BigDecimal weeklyChange = weekAgo.subtract(current).setScale(1, RoundingMode.HALF_UP);
        BigDecimal monthlyChange = monthAgo.subtract(current).setScale(1, RoundingMode.HALF_UP);
        BigDecimal weeklyRate = monthlyChange.divide(BigDecimal.valueOf(4.33), 1, RoundingMode.HALF_UP);

        double wk = weeklyChange.doubleValue();
        double mo = monthlyChange.doubleValue();

        String assessment;
        String recommendation;

        if (Math.abs(wk) < 0.2 && Math.abs(mo) < 1.0) {
            if (mo > 0) {
                assessment = "plateau_gaining";
                recommendation = "体重有上升趋势，建议检视近期的饮食热量和运动量是否达标。";
            } else {
                assessment = "plateau";
                recommendation = "体重处于平台期，持续1-2周属正常现象。可尝试调整饮食结构或增加运动多样性来突破。";
            }
        } else if (wk > 0) {
            assessment = "gaining";
            recommendation = "体重上升中，建议回顾本周饮食记录和运动量，检查是否有热量盈余。";
        } else if (wk < 1.0) {
            assessment = "on_track";
            recommendation = "减脂节奏良好，每周" + weeklyChange.abs().setScale(1) + "kg的下降速度在安全范围内，继续保持。";
        } else {
            assessment = "too_fast";
            recommendation = "减重速度偏快（每周超过1kg），建议适当增加热量摄入以确保营养充足，避免肌肉流失。";
        }

        return new WeightAnalysisResult(weeklyChange, monthlyChange, weeklyRate, assessment, recommendation);
    }

    // ================================================================
    //  Weather Tool (mock)
    // ================================================================

    /**
     * Mock weather data for Chinese cities.
     *
     * This is a demo stub — in production, integrate with
     * a real weather API (e.g. OpenWeatherMap, CN Weather).
     *
     * @see <a href="https://openweathermap.org/api">OpenWeatherMap API</a>
     */
    private static final Map<String, double[][]> CITY_WEATHER = new LinkedHashMap<>();

    static {
        // [temperature, humidity, windSpeed]
        // Index 0 = sunny, 1 = cloudy, 2 = rainy
        CITY_WEATHER.put("shanghai", new double[][]{
                {28.0, 65, 12.0}, {24.0, 70, 15.0}, {20.0, 85, 18.0}
        });
        CITY_WEATHER.put("上海", new double[][]{
                {28.0, 65, 12.0}, {24.0, 70, 15.0}, {20.0, 85, 18.0}
        });
        CITY_WEATHER.put("beijing", new double[][]{
                {30.0, 40, 8.0},  {26.0, 50, 12.0}, {22.0, 70, 15.0}
        });
        CITY_WEATHER.put("北京", new double[][]{
                {30.0, 40, 8.0},  {26.0, 50, 12.0}, {22.0, 70, 15.0}
        });
        CITY_WEATHER.put("guangzhou", new double[][]{
                {32.0, 75, 10.0}, {28.0, 80, 14.0}, {25.0, 90, 20.0}
        });
        CITY_WEATHER.put("广州", new double[][]{
                {32.0, 75, 10.0}, {28.0, 80, 14.0}, {25.0, 90, 20.0}
        });
        CITY_WEATHER.put("shenzhen", new double[][]{
                {31.0, 78, 11.0}, {27.0, 82, 15.0}, {24.0, 88, 22.0}
        });
        CITY_WEATHER.put("深圳", new double[][]{
                {31.0, 78, 11.0}, {27.0, 82, 15.0}, {24.0, 88, 22.0}
        });
        CITY_WEATHER.put("chengdu", new double[][]{
                {26.0, 70, 6.0},  {22.0, 75, 8.0},  {18.0, 85, 10.0}
        });
        CITY_WEATHER.put("成都", new double[][]{
                {26.0, 70, 6.0},  {22.0, 75, 8.0},  {18.0, 85, 10.0}
        });
        CITY_WEATHER.put("hangzhou", new double[][]{
                {27.0, 68, 10.0}, {23.0, 72, 14.0}, {19.0, 82, 16.0}
        });
        CITY_WEATHER.put("杭州", new double[][]{
                {27.0, 68, 10.0}, {23.0, 72, 14.0}, {19.0, 82, 16.0}
        });
    }

    private static final String[] CONDITIONS = {"sunny", "cloudy", "rainy"};
    private static final String[][] EXERCISE_SUGGESTIONS = {
            {"天气晴朗，非常适合户外运动。推荐：快走、慢跑、骑行。",
             "多云天气，适合户外运动。推荐：步行、户外拉伸、轻度有氧。"},
            {"体感舒适，适合户外运动。推荐：快走、瑜伽、太极拳。",
             "多云，适合低强度户外运动。推荐：散步、户外拉伸。"},
            {"有雨，建议室内运动。推荐：室内拉伸、椅子训练、瑜伽。",
             "雨天，推荐室内活动。避免户外跑跳。"}
    };

    public WeatherResult queryWeather(String city, String dateStr) {
        String cityKey = city.toLowerCase().trim();
        String date = (dateStr != null && !dateStr.isBlank())
                ? dateStr : LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);

        double[][] weatherData = CITY_WEATHER.get(cityKey);
        if (weatherData == null) {
            // For unknown cities, return generic data
            return new WeatherResult(
                    city, date, "unknown",
                    BigDecimal.valueOf(22.0), 60, BigDecimal.valueOf(10.0),
                    true, "暂无该城市天气数据，建议查询后决定运动方式。"
            );
        }

        // Deterministic "forecast" based on date hash
        int dayOfYear = dateToDayOfYear(date);
        int conditionIndex = dayOfYear % 3; // 0=sunny, 1=cloudy, 2=rainy
        double[] data = weatherData[conditionIndex];

        BigDecimal temp = BigDecimal.valueOf(data[0]);
        int humidity = (int) data[1];
        BigDecimal wind = BigDecimal.valueOf(data[2]);

        String condition = CONDITIONS[conditionIndex];
        boolean suitableForOutdoor = conditionIndex < 2 && temp.doubleValue() >= 5 && temp.doubleValue() <= 40;

        String suggestionIndex;
        if (suitableForOutdoor) {
            suggestionIndex = conditionIndex == 0
                    ? (temp.doubleValue() > 33 ? "天气炎热但无雨，" + EXERCISE_SUGGESTIONS[0][1] : EXERCISE_SUGGESTIONS[0][0])
                    : EXERCISE_SUGGESTIONS[1][1];
        } else {
            suggestionIndex = EXERCISE_SUGGESTIONS[2][conditionIndex == 2 ? 0 : 1];
        }

        return new WeatherResult(city, date, condition, temp, humidity, wind,
                suitableForOutdoor, suggestionIndex);
    }

    private static int dateToDayOfYear(String dateStr) {
        try {
            return LocalDate.parse(dateStr).getDayOfYear();
        } catch (Exception e) {
            return LocalDate.now().getDayOfYear();
        }
    }

    // ================================================================
    //  Daily Report Tool
    // ================================================================

    /**
     * Generate a structured daily report in Markdown.
     *
     * This is not an LLM call — it's a deterministic template engine.
     * The report is later used by the Agent or scheduler for notification.
     */
    public ReportResult generateReport(ReportRequest request) {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd (EEE)"));

        StringBuilder md = new StringBuilder();
        md.append("# FitMind 日报 — ").append(date).append("\n\n");
        md.append("---\n\n");

        // Section 1: Body metrics
        md.append("## 身体指标\n\n");
        if (request.weightKg() != null && request.bmi() != null) {
            double wk = request.weightKg().doubleValue();
            double bmi = request.bmi().doubleValue();
            md.append("- **体重**: ").append(String.format("%.1f", wk)).append(" kg\n");
            md.append("- **BMI**: ").append(String.format("%.1f", bmi)).append("\n");
            String cat = bmi < 24 ? "正常" : bmi < 28 ? "超重" : "肥胖";
            md.append("- **状态**: ").append(cat).append("\n");
        } else {
            md.append("- **体重**: 今日未记录\n");
        }
        md.append("\n");

        // Section 2: Nutrition
        md.append("## 饮食与运动\n\n");
        if (request.caloriesConsumed() != null) {
            md.append("- **热量摄入**: ").append(request.caloriesConsumed().intValue()).append(" kcal\n");
        }
        if (request.exerciseMinutes() != null) {
            md.append("- **运动时长**: ").append(request.exerciseMinutes()).append(" 分钟\n");
        }
        md.append("\n");

        // Section 3: Tasks & streak
        md.append("## 任务完成\n\n");
        if (request.completionRate() != null) {
            md.append("- **完成率**: ").append(request.completionRate()).append("%\n");
            if (request.completionRate() >= 80) {
                md.append("- 评价: 今日完成度高，继续保持。\n");
            } else if (request.completionRate() >= 50) {
                md.append("- 评价: 部分完成，明天可以调整计划降低阻力。\n");
            } else {
                md.append("- 评价: 完成率较低，Agent 将分析原因并调整明日计划。\n");
            }
        }
        if (request.streakDays() != null && request.streakDays() > 0) {
            md.append("- **连续坚持**: ").append(request.streakDays()).append(" 天\n");
        }
        md.append("\n");

        // Section 4: Risks
        if (request.hasActiveRisks() != null && request.hasActiveRisks()) {
            md.append("## 注意事项\n\n");
            md.append("存在活跃风险标记，Agent 已采用保守策略生成明日计划。\n\n");
        }

        // Section 5: Notes
        if (request.notes() != null && !request.notes().isBlank()) {
            md.append("## 用户备注\n\n");
            md.append("> ").append(request.notes()).append("\n\n");
        }

        md.append("---\n");
        md.append("> 由 FitMind AI Agent 自动生成 | 仅供健康参考，不构成医疗建议\n");

        String summary;
        if (request.completionRate() != null && request.completionRate() >= 80) {
            summary = "又是高效的一天！" + (request.streakDays() != null ? "连续" + request.streakDays() + "天坚持！" : "");
        } else if (request.completionRate() != null && request.completionRate() >= 50) {
            summary = "今天完成了" + request.completionRate() + "%的任务，明天继续。";
        } else {
            summary = "今天完成不多，没关系。Agent 已记录并会调整明日计划。";
        }

        return new ReportResult(
                "FitMind Daily Report",
                date,
                md.toString().trim(),
                summary
        );
    }
}
