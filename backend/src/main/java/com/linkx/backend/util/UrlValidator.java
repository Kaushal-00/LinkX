package com.linkx.backend.util;

import java.net.URI;

public class UrlValidator {

    public static boolean isValid(String url) {

        if (url == null || url.isBlank()) {
            return false;
        }

        try {

            URI uri = URI.create(url);

            String scheme = uri.getScheme();
            int port = uri.getPort();

            boolean validScheme =
                    "http".equalsIgnoreCase(scheme) ||
                            "https".equalsIgnoreCase(scheme);

            boolean validPort =
                    port == -1 || (port >= 1 && port <= 65535);

            return validScheme
                    && uri.getHost() != null
                    && uri.getRawUserInfo() == null
                    && validPort;

        } catch (IllegalArgumentException e) {

            return false;
        }
    }
}