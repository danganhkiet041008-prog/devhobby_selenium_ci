package com.devhobby.selenium.config;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/** Đọc cấu hình: system property (-D) có ưu tiên hơn config.properties. */
public final class Config {
    private static final Properties FILE = new Properties();

    static {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) FILE.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("Không đọc được config.properties", e);
        }
    }

    private Config() {}

    public static String get(String key) {
        String sys = System.getProperty(key);
        if (sys != null && !sys.isBlank() && !sys.startsWith("${")) return sys.trim();
        return FILE.getProperty(key, "").trim();
    }

    public static String baseUrl()   { return get("base.url").replaceAll("/+$", ""); }
    public static String browser()   { return get("browser").toLowerCase(); }
    public static boolean headless() { return !"false".equalsIgnoreCase(get("headless")); }
    public static int timeout()      { String t = get("timeout.seconds"); return t.isEmpty() ? 10 : Integer.parseInt(t); }
    public static String url(String pathKey) { return baseUrl() + get(pathKey); }
}
