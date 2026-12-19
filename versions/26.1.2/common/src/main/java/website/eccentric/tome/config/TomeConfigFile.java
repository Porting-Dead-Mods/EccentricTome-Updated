package website.eccentric.tome.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class TomeConfigFile {
    private static final String TABLE = "common";

    private TomeConfigFile() {
    }

    public static void load(Path file) {
        Values values = Values.DEFAULT;
        try {
            if (Files.exists(file)) {
                values = read(Files.readString(file));
            } else {
                Files.createDirectories(file.getParent());
                Files.writeString(file, write(values));
            }
        } catch (IOException ignored) {
        }
        TomeConfig.load(values.disableOverlay(), values.items(), values.aliases());
    }

    public static Values read(String text) {
        Map<String, String> entries = entries(text);
        return new Values(
                entries.containsKey("disable_overlay") ? Boolean.parseBoolean(entries.get("disable_overlay")) : Values.DEFAULT.disableOverlay(),
                entries.containsKey("items") ? strings(entries.get("items")) : Values.DEFAULT.items(),
                entries.containsKey("aliases") ? strings(entries.get("aliases")) : Values.DEFAULT.aliases());
    }

    public static String write(Values values) {
        return "#Common configuration settings\n"
                + "[" + TABLE + "]\n"
                + "\t#Disable overlay previewing tome conversion\n"
                + "\tdisable_overlay = " + values.disableOverlay() + "\n"
                + "\t#Whitelisted items\n"
                + "\titems = " + array(values.items()) + "\n"
                + "\t#Mod aliases\n"
                + "\taliases = " + array(values.aliases()) + "\n";
    }

    private static Map<String, String> entries(String text) {
        Map<String, String> entries = new HashMap<>();
        String table = "";
        String key = null;
        StringBuilder value = new StringBuilder();
        for (String rawLine : text.split("\\R")) {
            String line = stripComment(rawLine).trim();
            if (key != null) {
                value.append(' ').append(line);
            } else if (line.startsWith("[") && line.endsWith("]") && !line.contains("=")) {
                table = line.substring(1, line.length() - 1).trim();
                continue;
            } else if (line.contains("=")) {
                key = line.substring(0, line.indexOf('=')).trim();
                value.append(line.substring(line.indexOf('=') + 1).trim());
            } else {
                continue;
            }
            if (depth(value) <= 0) {
                if (table.equals(TABLE)) {
                    entries.put(key, value.toString().trim());
                }
                key = null;
                value.setLength(0);
            }
        }
        return entries;
    }

    private static String stripComment(String line) {
        char quote = 0;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (quote != 0) {
                if (c == '\\' && quote == '"') {
                    i++;
                } else if (c == quote) {
                    quote = 0;
                }
            } else if (c == '"' || c == '\'') {
                quote = c;
            } else if (c == '#') {
                return line.substring(0, i);
            }
        }
        return line;
    }

    private static int depth(CharSequence value) {
        int depth = 0;
        char quote = 0;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (quote != 0) {
                if (c == '\\' && quote == '"') {
                    i++;
                } else if (c == quote) {
                    quote = 0;
                }
            } else if (c == '"' || c == '\'') {
                quote = c;
            } else if (c == '[') {
                depth++;
            } else if (c == ']') {
                depth--;
            }
        }
        return depth;
    }

    private static List<String> strings(String value) {
        List<String> strings = new ArrayList<>();
        for (int i = 0; i < value.length(); i++) {
            char quote = value.charAt(i);
            if (quote != '"' && quote != '\'') {
                continue;
            }
            StringBuilder string = new StringBuilder();
            int j = i + 1;
            while (j < value.length() && value.charAt(j) != quote) {
                char c = value.charAt(j);
                if (c == '\\' && quote == '"' && j + 1 < value.length()) {
                    j++;
                    c = switch (value.charAt(j)) {
                        case 'n' -> '\n';
                        case 't' -> '\t';
                        default -> value.charAt(j);
                    };
                }
                string.append(c);
                j++;
            }
            strings.add(string.toString());
            i = j;
        }
        return strings;
    }

    private static String array(List<String> values) {
        return values.stream()
                .map(value -> "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"")
                .collect(Collectors.joining(", ", "[", "]"));
    }

    public record Values(boolean disableOverlay, List<String> items, List<String> aliases) {
        public static final Values DEFAULT = new Values(false, TomeConfig.DEFAULT_ITEMS, TomeConfig.DEFAULT_ALIASES);
    }
}
