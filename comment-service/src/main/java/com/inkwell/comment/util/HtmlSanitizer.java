package com.inkwell.comment.util;

import java.util.regex.Pattern;

public class HtmlSanitizer {
    private static final Pattern SCRIPT_PATTERN = Pattern.compile("<script.*?>.*?</script>", Pattern.CASE_INSENSITIVE);
    private static final Pattern EVENT_HANDLER_PATTERN = Pattern.compile("on[a-z]+\\s*=\\s*\"[^\"]*\"|on[a-z]+\\s*=\\s*'[^']*'|on[a-z]+\\s*=\\s*[^\\s/>]+", Pattern.CASE_INSENSITIVE);
    private static final Pattern JAVASCRIPT_URL_PATTERN = Pattern.compile("href\\s*=\\s*\"\\s*javascript:.*?\"|href\\s*=\\s*'\\s*javascript:.*?'", Pattern.CASE_INSENSITIVE);
    private static final Pattern IFRAME_PATTERN = Pattern.compile("<iframe.*?>.*?</iframe>", Pattern.CASE_INSENSITIVE);

    public static String sanitize(String html) {
        if (html == null) return null;
        String sanitized = html;
        sanitized = SCRIPT_PATTERN.matcher(sanitized).replaceAll("");
        sanitized = EVENT_HANDLER_PATTERN.matcher(sanitized).replaceAll("");
        sanitized = JAVASCRIPT_URL_PATTERN.matcher(sanitized).replaceAll("");
        sanitized = IFRAME_PATTERN.matcher(sanitized).replaceAll("");
        return sanitized;
    }
}
