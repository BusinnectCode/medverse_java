package medverse;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A small JSON reader and writer so the SDK needs no dependency. Numbers are Long or Double. */
public final class Json {
    private final String s;
    private int i;

    private Json(String s) { this.s = s; }

    public static Object parse(String text) {
        Json j = new Json(text);
        j.ws();
        Object v = j.value();
        j.ws();
        if (j.i != j.s.length()) throw new IllegalArgumentException("Unexpected data after the JSON value");
        return v;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> object(String text) { return (Map<String, Object>) parse(text); }

    private void ws() { while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++; }

    private Object value() {
        char c = s.charAt(i);
        if (c == '{') {
            Map<String, Object> m = new LinkedHashMap<>();
            i++; ws();
            if (s.charAt(i) == '}') { i++; return m; }
            while (true) {
                ws();
                String k = string();
                ws(); i++; ws();
                m.put(k, value());
                ws();
                if (s.charAt(i++) == '}') return m;
            }
        }
        if (c == '[') {
            List<Object> l = new ArrayList<>();
            i++; ws();
            if (s.charAt(i) == ']') { i++; return l; }
            while (true) {
                ws();
                l.add(value());
                ws();
                if (s.charAt(i++) == ']') return l;
            }
        }
        if (c == '"') return string();
        if (s.startsWith("true", i)) { i += 4; return Boolean.TRUE; }
        if (s.startsWith("false", i)) { i += 5; return Boolean.FALSE; }
        if (s.startsWith("null", i)) { i += 4; return null; }
        int st = i;
        while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
        String n = s.substring(st, i);
        return n.contains(".") || n.contains("e") || n.contains("E") ? (Object) Double.valueOf(n) : (Object) Long.valueOf(n);
    }

    private String string() {
        StringBuilder b = new StringBuilder();
        i++;
        while (true) {
            char c = s.charAt(i++);
            if (c == '"') return b.toString();
            if (c != '\\') { b.append(c); continue; }
            char e = s.charAt(i++);
            switch (e) {
                case 'n': b.append('\n'); break;
                case 't': b.append('\t'); break;
                case 'r': b.append('\r'); break;
                case 'b': b.append('\b'); break;
                case 'f': b.append('\f'); break;
                case 'u': b.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; break;
                default: b.append(e);
            }
        }
    }

    public static String quote(String v) {
        StringBuilder b = new StringBuilder("\"");
        for (char c : v.toCharArray()) {
            if (c == '"' || c == '\\') b.append('\\').append(c);
            else if (c < 0x20) b.append(String.format("\\u%04x", (int) c));
            else b.append(c);
        }
        return b.append('"').toString();
    }

    /** Writes a Map, a collection, a text, a number, a boolean, an enum or an object with public fields. Fields that are null are left out. */
    public static String write(Object v) {
        if (v == null) return "null";
        if (v instanceof Number || v instanceof Boolean) return v.toString();
        if (v instanceof CharSequence || v instanceof Enum) return quote(v.toString());
        List<String> parts = new ArrayList<>();
        if (v instanceof Collection) {
            for (Object x : (Collection<?>) v) parts.add(write(x));
            return "[" + String.join(",", parts) + "]";
        }
        Map<?, ?> m = v instanceof Map ? (Map<?, ?>) v : fields(v);
        for (Map.Entry<?, ?> e : m.entrySet()) if (e.getValue() != null) parts.add(quote(e.getKey().toString()) + ":" + write(e.getValue()));
        return "{" + String.join(",", parts) + "}";
    }

    /** The public fields of an object under their API names, such as post_type for postType. */
    static Map<String, Object> fields(Object v) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (Field f : v.getClass().getFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            try { m.put(snake(f.getName()), f.get(v)); } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
        }
        return m;
    }

    /** Fills a new object of this type from a JSON object. Fields it does not know are ignored. */
    public static <T> T read(Class<T> type, Object raw) {
        Map<?, ?> m = (Map<?, ?>) raw;
        try {
            T out = type.getDeclaredConstructor().newInstance();
            for (Field f : type.getFields()) {
                Object v = m.get(snake(f.getName()));
                if (v != null && !Modifier.isStatic(f.getModifiers())) f.set(out, convert(f.getGenericType(), v));
            }
            return out;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static <T> List<T> readList(Class<T> type, Object raw) {
        List<T> out = new ArrayList<>();
        for (Object row : (List<?>) raw) out.add(read(type, row));
        return out;
    }

    private static Object convert(Type type, Object v) {
        if (type instanceof ParameterizedType || v instanceof Boolean || v instanceof String) return v;
        if (v instanceof Number) return type == int.class || type == Integer.class ? (Object) ((Number) v).intValue() : (Object) ((Number) v).longValue();
        return read((Class<?>) type, v);
    }

    private static String snake(String name) { return name.replaceAll("([A-Z]+)", "_$1").toLowerCase(java.util.Locale.ROOT); }
}
