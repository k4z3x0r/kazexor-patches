package app.zaxor.extension.discord;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;

/** Parses local Vendetta/Bunny spec-2 theme colors into native resource color mappings. */
public final class DiscordThemeColorParser {
    private static final int MAX_JSON_CHARS = 512 * 1024;
    private static final int MAX_THEME_COLORS = 4096;
    private static final int MAX_MAPPED_COLORS = 1024;
    private static final Pattern RESOURCE_NAME = Pattern.compile("^[a-z][a-z0-9_]{0,79}$");
    private static final String[] THEME_SUFFIXES = {"ash", "dark", "light", "onyx"};

    public interface ResourceColorLookup {
        Integer findColor(String resourceName);
    }

    public static final class Result {
        public final String table;
        public final int mapped;
        public final int unmapped;
        public final int ambiguous;
        public final int ignored;
        public final String error;

        private Result(String table, int mapped, int unmapped, int ambiguous, int ignored, String error) {
            this.table = table;
            this.mapped = mapped;
            this.unmapped = unmapped;
            this.ambiguous = ambiguous;
            this.ignored = ignored;
            this.error = error;
        }

        static Result failure(String error) {
            return new Result("", 0, 0, 0, 0, error);
        }
    }

    private DiscordThemeColorParser() {
    }

    public static Result parse(String source, ResourceColorLookup lookup) {
        if (source == null || source.isEmpty() || source.length() > MAX_JSON_CHARS || lookup == null) {
            return Result.failure("invalid_size");
        }
        try {
            JSONObject root = new JSONObject(source);
            JSONObject colors = root.optJSONObject("colors");
            JSONObject raw = colors != null ? colors.optJSONObject("raw") : root.optJSONObject("rawColors");
            JSONObject semantic = colors != null ? colors.optJSONObject("semantic") : root.optJSONObject("semanticColors");
            if (raw == null && semantic == null) return Result.failure("unsupported_format");

            TreeMap<Integer, Integer> mappings = new TreeMap<>();
            Set<Integer> ambiguousKeys = new HashSet<>();
            Counters counters = new Counters();
            if (raw != null) {
                for (String key : keys(raw)) {
                    if (++counters.colors > MAX_THEME_COLORS) return Result.failure("too_many_colors");
                    add(raw, key, key.toLowerCase(Locale.ROOT), lookup, mappings, ambiguousKeys, counters);
                }
            }
            if (semantic != null) {
                if (colors != null) {
                    parseRevengeSemantic(semantic, lookup, mappings, ambiguousKeys, counters);
                } else {
                    parseLegacySemantic(semantic, lookup, mappings, ambiguousKeys, counters);
                }
            }
            for (Integer key : ambiguousKeys) mappings.remove(key);
            if (mappings.isEmpty()) return Result.failure("no_matching_resources");
            if (mappings.size() > MAX_MAPPED_COLORS) return Result.failure("too_many_mapped_colors");

            StringBuilder table = new StringBuilder(3 + mappings.size() * 14).append("v2:");
            for (Map.Entry<Integer, Integer> entry : mappings.entrySet()) {
                table.append(hex6(entry.getKey())).append(hex8(entry.getValue()));
            }
            return new Result(table.toString(), mappings.size(), counters.unmapped,
                    ambiguousKeys.size(), counters.ignored, "");
        } catch (JSONException e) {
            return Result.failure("invalid_json");
        } catch (IllegalArgumentException e) {
            return Result.failure("too_many_colors");
        }
    }

    private static void parseLegacySemantic(JSONObject semantic, ResourceColorLookup lookup,
                                            TreeMap<Integer, Integer> mappings, Set<Integer> ambiguousKeys,
                                            Counters counters) throws JSONException {
        for (String name : keys(semantic)) {
            Object rawValues = semantic.get(name);
            if (!(rawValues instanceof JSONArray)) {
                counters.ignored++;
                continue;
            }
            JSONArray values = (JSONArray) rawValues;
            if (values.length() < 1 || values.length() > 3) {
                counters.ignored++;
                continue;
            }
            if (values.length() > 0) addValue(name, values.optString(0, ""), name.toLowerCase(Locale.ROOT) + "_ash", lookup, mappings, ambiguousKeys, counters);
            if (values.length() > 0) addValue(name, values.optString(0, ""), name.toLowerCase(Locale.ROOT) + "_dark", lookup, mappings, ambiguousKeys, counters);
            if (values.length() > 1) addValue(name, values.optString(1, ""), name.toLowerCase(Locale.ROOT) + "_light", lookup, mappings, ambiguousKeys, counters);
            if (values.length() > 2) addValue(name, values.optString(2, ""), name.toLowerCase(Locale.ROOT) + "_onyx", lookup, mappings, ambiguousKeys, counters);
        }
    }

    private static void parseRevengeSemantic(JSONObject semantic, ResourceColorLookup lookup,
                                             TreeMap<Integer, Integer> mappings, Set<Integer> ambiguousKeys,
                                             Counters counters) throws JSONException {
        for (String base : keys(semantic)) {
            String suffix = suffixForBase(base);
            JSONObject values = semantic.optJSONObject(base);
            if (suffix == null || values == null) {
                counters.ignored++;
                continue;
            }
            for (String name : keys(values)) {
                add(values, name, name.toLowerCase(Locale.ROOT) + "_" + suffix,
                        lookup, mappings, ambiguousKeys, counters);
            }
        }
    }

    private static String suffixForBase(String base) {
        if ("dark".equals(base)) return "ash";
        if ("darker".equals(base)) return "dark";
        if ("light".equals(base)) return "light";
        if ("midnight".equals(base)) return "onyx";
        return null;
    }

    private static void add(JSONObject owner, String themeKey, String resourceName,
                            ResourceColorLookup lookup, TreeMap<Integer, Integer> mappings,
                            Set<Integer> ambiguousKeys, Counters counters) throws JSONException {
        Object value = owner.get(themeKey);
        if (!(value instanceof String)) {
            counters.ignored++;
            return;
        }
        addValue(themeKey, (String) value, resourceName, lookup, mappings, ambiguousKeys, counters);
    }

    private static void addValue(String themeKey, String value, String resourceName,
                                 ResourceColorLookup lookup, TreeMap<Integer, Integer> mappings,
                                 Set<Integer> ambiguousKeys, Counters counters) {
        if (++counters.colors > MAX_THEME_COLORS) throw new IllegalArgumentException("too_many_colors");
        if (themeKey == null || !themeKey.matches("^[A-Za-z][A-Za-z0-9_]{0,79}$")
                || !RESOURCE_NAME.matcher(resourceName).matches()) {
            counters.ignored++;
            return;
        }
        Integer target = parseColor(value);
        if (target == null) {
            counters.ignored++;
            return;
        }
        Integer original;
        try {
            original = lookup.findColor(resourceName);
        } catch (Throwable ignored) {
            original = null;
        }
        if (original == null) {
            counters.unmapped++;
            return;
        }
        int sourceRgb = original & 0xFFFFFF;
        if (ambiguousKeys.contains(sourceRgb)) return;
        Integer previous = mappings.putIfAbsent(sourceRgb, target);
        if (previous != null && !previous.equals(target)) {
            mappings.remove(sourceRgb);
            ambiguousKeys.add(sourceRgb);
        }
    }

    private static Integer parseColor(String value) {
        if ("transparent".equalsIgnoreCase(value)) return 0;
        if (value == null || !value.startsWith("#")) return null;
        try {
            if (value.length() == 7) return 0xFF000000 | Integer.parseInt(value.substring(1), 16);
            if (value.length() == 9) {
                long rgba = Long.parseLong(value.substring(1), 16);
                int rgb = (int) ((rgba >>> 8) & 0xFFFFFF);
                int alpha = (int) (rgba & 0xFF);
                return (alpha << 24) | rgb;
            }
        } catch (NumberFormatException ignored) {
        }
        return null;
    }

    private static Iterable<String> keys(JSONObject object) {
        java.util.ArrayList<String> result = new java.util.ArrayList<>();
        java.util.Iterator<String> it = object.keys();
        while (it.hasNext()) result.add(it.next());
        return result;
    }

    private static String hex6(int color) {
        return String.format(Locale.ROOT, "%06x", color & 0xFFFFFF);
    }

    private static String hex8(int color) {
        return String.format(Locale.ROOT, "%06x%02x", color & 0xFFFFFF, (color >>> 24) & 0xFF);
    }

    private static final class Counters {
        int colors;
        int unmapped;
        int ignored;
    }
}
