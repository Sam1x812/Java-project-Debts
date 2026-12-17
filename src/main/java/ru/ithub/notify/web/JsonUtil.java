package ru.ithub.notify.web;

import java.util.Collection;
import java.util.Map;

/**
 * Очень простой JSON без библиотек — чтобы в pom не плодить зависимости.
 * Хватает для нашего учебного API.
 */
public final class JsonUtil {

    private JsonUtil() {
    }

    public static String quote(String s) {
        if (s == null) {
            return "null";
        }
        return "\"" + s
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t")
                + "\"";
    }

    public static String obj(Map<String, ?> map) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, ?> e : map.entrySet()) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            sb.append(quote(e.getKey())).append(':').append(value(e.getValue()));
        }
        sb.append('}');
        return sb.toString();
    }

    public static String arr(Collection<?> items) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Object item : items) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            sb.append(value(item));
        }
        sb.append(']');
        return sb.toString();
    }

    private static String value(Object v) {
        if (v == null) {
            return "null";
        }
        if (v instanceof Number || v instanceof Boolean) {
            return String.valueOf(v);
        }
        if (v instanceof Map<?, ?> map) {
            @SuppressWarnings("unchecked")
            Map<String, ?> cast = (Map<String, ?>) map;
            return obj(cast);
        }
        if (v instanceof Collection<?> col) {
            return arr(col);
        }
        return quote(String.valueOf(v));
    }
}
