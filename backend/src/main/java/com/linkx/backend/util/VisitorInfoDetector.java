package com.linkx.backend.util;

import java.net.URI;
import java.util.Locale;

public final class VisitorInfoDetector {


    // Prevent Object Creation

    private VisitorInfoDetector() {
    }


    // Normalize User-Agent

    private static String normalize(String userAgent) {

        if (userAgent == null) {
            return "";
        }

        return userAgent.toLowerCase(Locale.ROOT);
    }


    // Detect Known Automated Clients

    private static boolean isBot(String ua) {

        return ua.contains("bot")
                || ua.contains("crawler")
                || ua.contains("spider")
                || ua.contains("headlesschrome");
    }


    // Detect Browser

    public static String detectBrowser(String userAgent) {

        String ua = normalize(userAgent);

        if (ua.isBlank()) {
            return "Unknown";
        }

        if (isBot(ua)) {
            return "Bot";
        }

        if (ua.contains("postmanruntime/")) {
            return "Postman";
        }

        if (ua.contains("edg/")
                || ua.contains("edga/")
                || ua.contains("edgios/")) {

            return "Edge";
        }

        if (ua.contains("opr/")
                || ua.contains("opera/")
                || ua.contains("opios/")) {

            return "Opera";
        }

        if (ua.contains("samsungbrowser/")) {
            return "Samsung Internet";
        }

        if (ua.contains("firefox/")
                || ua.contains("fxios/")) {

            return "Firefox";
        }

        if (ua.contains("chrome/")
                || ua.contains("crios/")
                || ua.contains("chromium/")) {

            return "Chrome";
        }

        if (ua.contains("safari/")) {
            return "Safari";
        }

        return "Other";
    }


    // Detect Device Type

    public static String detectDeviceType(String userAgent) {

        String ua = normalize(userAgent);

        if (ua.isBlank()) {
            return "Unknown";
        }

        if (isBot(ua)) {
            return "Bot";
        }

        if (ua.contains("ipad")
                || ua.contains("tablet")
                || (ua.contains("android")
                && !ua.contains("mobile"))) {

            return "Tablet";
        }

        if (ua.contains("mobile")
                || ua.contains("iphone")
                || ua.contains("ipod")
                || ua.contains("android")) {

            return "Mobile";
        }

        if (ua.contains("windows")
                || ua.contains("macintosh")
                || ua.contains("linux")
                || ua.contains("x11")
                || ua.contains("cros")) {

            return "Desktop";
        }

        return "Unknown";
    }


    // Detect Operating System

    public static String detectOperatingSystem(String userAgent) {

        String ua = normalize(userAgent);

        if (ua.isBlank()) {
            return "Unknown";
        }

        if (ua.contains("iphone")
                || ua.contains("ipad")
                || ua.contains("ipod")) {

            return "iOS";
        }

        if (ua.contains("android")) {
            return "Android";
        }

        if (ua.contains("windows")) {
            return "Windows";
        }

        if (ua.contains("cros")) {
            return "Chrome OS";
        }

        if (ua.contains("macintosh")
                || ua.contains("mac os x")) {

            return "macOS";
        }

        if (ua.contains("linux")) {
            return "Linux";
        }

        return "Unknown";
    }


    // Extract Referring Website Hostname

    public static String extractReferrerHost(String referer) {

        if (referer == null || referer.isBlank()) {
            return null;
        }

        try {

            URI uri = URI.create(referer.strip());

            String scheme = uri.getScheme();
            String host = uri.getHost();

            boolean validScheme =
                    "http".equalsIgnoreCase(scheme)
                            || "https".equalsIgnoreCase(scheme);

            if (!validScheme
                    || host == null
                    || uri.getRawUserInfo() != null) {

                return null;
            }

            if (host.length() > 253) {
                return null;
            }

            // Avoid retaining IP literals as referral sources

            if (host.matches("[0-9.]+")
                    || host.contains(":")) {

                return null;
            }

            return host.toLowerCase(Locale.ROOT);

        } catch (IllegalArgumentException e) {

            return null;
        }
    }
}