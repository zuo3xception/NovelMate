package com.myagent.novelmate.common.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

/**
 * JSON 工具类
 */
public final class JsonUtils {

    private JsonUtils() {
        // 私有构造函数防止实例化
    }

    /**
     * 将列表序列化为 JSON 字符串
     */
    public static String toJsonArray(List<String> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        try {
            return getDefaultMapper().writeValueAsString(list);
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    /**
     * 将 Map 序列化为 JSON 字符串
     */
    public static String toJsonString(Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        try {
            return getDefaultMapper().writeValueAsString(map);
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    /**
     * 将 JSON 字符串解析为列表
     */
    public static List<String> parseJsonArray(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return getDefaultMapper().readValue(json, new TypeReference<List<String>>() {});
        } catch (JsonProcessingException e) {
            return List.of();
        }
    }

    /**
     * 将 JSON 字符串解析为 Map
     */
    public static Map<String, Object> parseJsonMap(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        try {
            return getDefaultMapper().readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (JsonProcessingException e) {
            return Map.of();
        }
    }

    /**
     * 获取默认 ObjectMapper 实例
     */
    private static ObjectMapper getDefaultMapper() {
        return new ObjectMapper();
    }
}