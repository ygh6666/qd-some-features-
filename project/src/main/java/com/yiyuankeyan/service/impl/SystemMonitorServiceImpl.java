package com.yiyuankeyan.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yiyuankeyan.cache.RedisCacheService;
import com.yiyuankeyan.service.SystemMonitorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.net.InetAddress;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SystemMonitorServiceImpl implements SystemMonitorService {

    private static final String TOKEN_KEY_PREFIX = "auth:token:";
    private static final String SESSION_KEY_PREFIX = "auth:session:";

    private final RedisCacheService redisCacheService;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public Map<String, Object> getServerInfo() {
        Map<String, Object> map = new LinkedHashMap<>();
        Runtime runtime = Runtime.getRuntime();
        RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();

        long jvmTotal = runtime.totalMemory();
        long jvmFree = runtime.freeMemory();
        long jvmMax = runtime.maxMemory();
        int jvmUsage = jvmMax <= 0 ? 0 : (int) (((jvmTotal - jvmFree) * 100.0) / jvmMax);

        long totalDisk = 0;
        long usableDisk = 0;
        File[] roots = File.listRoots();
        if (roots != null) {
            for (File root : roots) {
                totalDisk += root.getTotalSpace();
                usableDisk += root.getUsableSpace();
            }
        }
        int diskUsage = totalDisk == 0 ? 0 : (int) (((totalDisk - usableDisk) * 100.0) / totalDisk);

        long totalPhysicalMemory = 0;
        long freePhysicalMemory = 0;
        int cpuUsage = 0;
        try {
            com.sun.management.OperatingSystemMXBean osBean =
                    (com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
            totalPhysicalMemory = osBean.getTotalMemorySize();
            freePhysicalMemory = osBean.getFreeMemorySize();
            double cpuLoad = osBean.getCpuLoad();
            if (cpuLoad >= 0) {
                cpuUsage = (int) Math.round(cpuLoad * 100);
            }
        } catch (Exception e) {
            log.debug("Failed to get OS metrics: {}", e.getMessage());
        }
        int memoryUsage = totalPhysicalMemory == 0 ? 0 : (int) (((totalPhysicalMemory - freePhysicalMemory) * 100.0) / totalPhysicalMemory);

        map.put("serverName", getHostName());
        map.put("os", System.getProperty("os.name"));
        map.put("ip", getHostAddress());
        map.put("arch", System.getProperty("os.arch"));
        map.put("cpuCores", runtime.availableProcessors());
        map.put("cpuUsage", cpuUsage);
        map.put("totalMemory", formatBytes(totalPhysicalMemory));
        map.put("freeMemory", formatBytes(freePhysicalMemory));
        map.put("memoryUsage", memoryUsage);
        map.put("diskUsage", diskUsage);
        map.put("jvmUsage", jvmUsage);
        map.put("uptime", formatDuration(runtimeMXBean.getUptime()));
        return map;
    }

    @Override
    public Map<String, Object> getJvmInfo() {
        Runtime runtime = Runtime.getRuntime();
        RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();

        long heapMax = runtime.maxMemory();
        long heapTotal = runtime.totalMemory();
        long heapFree = runtime.freeMemory();
        long heapUsed = heapTotal - heapFree;
        int usage = heapMax == 0 ? 0 : (int) ((heapUsed * 100.0) / heapMax);

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("javaVersion", System.getProperty("java.version"));
        map.put("javaVendor", System.getProperty("java.vendor"));
        map.put("jvmName", System.getProperty("java.vm.name"));
        map.put("jvmVersion", System.getProperty("java.vm.version"));
        map.put("startTime", LocalDateTime.now().minusNanos(runtimeMXBean.getUptime() * 1_000_000));
        map.put("runTime", formatDuration(runtimeMXBean.getUptime()));
        map.put("heapMax", formatBytes(heapMax));
        map.put("heapUsed", formatBytes(heapUsed));
        map.put("jvmUsage", usage);
        return map;
    }

    @Override
    public Map<String, Object> getCacheInfo() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("type", "Redis");
        map.put("version", "-");
        map.put("mode", "-");
        map.put("clients", 0);
        map.put("usedMemory", "-");
        map.put("peakMemory", "-");
        map.put("keys", redisCacheService.keys("*").size());
        map.put("uptime", "-");

        try (RedisConnection conn = Objects.requireNonNull(stringRedisTemplate.getConnectionFactory()).getConnection()) {
            Properties info = conn.serverCommands().info();
            if (info != null) {
                map.put("version", valueOrDefault(info.getProperty("redis_version"), "-"));
                map.put("mode", valueOrDefault(info.getProperty("redis_mode"), "-"));
                map.put("clients", parseInt(info.getProperty("connected_clients"), 0));
                map.put("usedMemory", valueOrDefault(info.getProperty("used_memory_human"), "-"));
                map.put("peakMemory", valueOrDefault(info.getProperty("used_memory_peak_human"), "-"));
                long uptimeSec = parseLong(info.getProperty("uptime_in_seconds"), 0L);
                map.put("uptime", formatDuration(uptimeSec * 1000));
            }
        } catch (Exception e) {
            log.debug("Failed to read redis info: {}", e.getMessage());
        }
        return map;
    }

    @Override
    public List<String> getCacheKeys(String pattern) {
        String p = StringUtils.hasText(pattern) ? pattern : "*";
        return redisCacheService.keys(p).stream().sorted().toList();
    }

    @Override
    public void deleteCacheKey(String key) {
        if (!StringUtils.hasText(key)) {
            return;
        }
        redisCacheService.delete(key);
    }

    @Override
    public void clearCache() {
        redisCacheService.clearCurrentDb();
    }

    @Override
    public List<Map<String, Object>> getOnlineUsers() {
        List<Map<String, Object>> list = new ArrayList<>();
        Set<String> sessionKeys = redisCacheService.keys(SESSION_KEY_PREFIX + "*");
        for (String key : sessionKeys) {
            String value = redisCacheService.get(key);
            if (!StringUtils.hasText(value)) {
                continue;
            }
            try {
                Map<String, Object> session = objectMapper.readValue(value, new TypeReference<>() {
                });
                String tokenId = key.substring(SESSION_KEY_PREFIX.length());
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("tokenId", tokenId);
                item.put("username", session.get("username"));
                item.put("name", session.get("name"));
                item.put("department", session.get("department"));
                item.put("ip", session.get("ip"));
                item.put("location", session.get("location"));
                item.put("browser", session.get("browser"));
                item.put("os", session.get("os"));
                item.put("loginTime", session.get("loginTime"));
                list.add(item);
            } catch (Exception e) {
                log.debug("Failed to parse session key {}: {}", key, e.getMessage());
            }
        }
        return list.stream()
                .sorted((a, b) -> String.valueOf(b.get("loginTime")).compareTo(String.valueOf(a.get("loginTime"))))
                .collect(Collectors.toList());
    }

    @Override
    public void forceLogout(String tokenId) {
        if (!StringUtils.hasText(tokenId)) {
            return;
        }
        redisCacheService.delete(TOKEN_KEY_PREFIX + tokenId);
        redisCacheService.delete(SESSION_KEY_PREFIX + tokenId);
    }

    @Override
    public void forceLogoutAll() {
        redisCacheService.deleteKeys(redisCacheService.keys(TOKEN_KEY_PREFIX + "*"));
        redisCacheService.deleteKeys(redisCacheService.keys(SESSION_KEY_PREFIX + "*"));
    }

    private String getHostName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "unknown";
        }
    }

    private String getHostAddress() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "unknown";
        }
    }

    private String formatBytes(long bytes) {
        if (bytes <= 0) {
            return "0 B";
        }
        String[] units = {"B", "KB", "MB", "GB", "TB"};
        int index = (int) (Math.log(bytes) / Math.log(1024));
        double value = bytes / Math.pow(1024, index);
        return String.format(Locale.ROOT, "%.2f %s", value, units[index]);
    }

    private String formatDuration(long millis) {
        Duration duration = Duration.ofMillis(millis);
        long days = duration.toDays();
        long hours = duration.toHoursPart();
        long minutes = duration.toMinutesPart();
        long seconds = duration.toSecondsPart();
        if (days > 0) {
            return days + "d " + hours + "h " + minutes + "m";
        }
        if (hours > 0) {
            return hours + "h " + minutes + "m " + seconds + "s";
        }
        if (minutes > 0) {
            return minutes + "m " + seconds + "s";
        }
        return seconds + "s";
    }

    private String valueOrDefault(String value, String defaultValue) {
        return StringUtils.hasText(value) ? value : defaultValue;
    }

    private int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private long parseLong(String value, long defaultValue) {
        try {
            return Long.parseLong(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }
}
