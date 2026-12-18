/// @Author: 袁凤鸣
/// @Date: 2026-12-18
/// @LastEditors: 袁凤鸣
/// @LastEditTime: 2026-12-18 17:56:13
/// @FilePath: src/main/java/cn/mingo/color/Rules.java
/// @Description: 解析单个设计色值，按光标上下文计算替换范围
package cn.mingo.color;

import java.util.Locale;
import java.util.regex.Pattern;

final class Rules {
    record Paint(String digits, boolean explicitAlpha) {}
    record Edit(int start, int end, String value) {}

    private static final Pattern HEX = Pattern.compile("#([0-9a-fA-F]{3}|[0-9a-fA-F]{6}|[0-9a-fA-F]{8})");
    private static final Pattern RGB = Pattern.compile(
        "(?i)(rgba?)\\(\\h*(\\d{1,3})\\h*,\\h*(\\d{1,3})\\h*,\\h*(\\d{1,3})\\h*" +
        "(?:,\\h*((?:0|1)(?:\\.\\d+)?|\\.\\d+)\\h*)?\\)");
    private static final Pattern ARG = Pattern.compile("(?<![\\w$])Color\\s*\\(\\s*(0[xX](?:[a-fA-F0-9]{2})?)?\\z");
    private static final Pattern END = Pattern.compile("\\s*(?:[,)]|\\z)");
    private static final Pattern START = Pattern.compile("(?:^|[=:,(\\[?{}>]|\\b(?:const|return|yield|case)\\b)\\s*\\z");
    private static final Pattern AFTER = Pattern.compile("\\s*(?:[,;)}\\]:?]|\\z)");
    private static final Pattern WHOLE = Pattern.compile("(?:const\\s+)?Color\\s*\\(\\s*0[xX][0-9a-fA-F]{8}\\s*,?\\s*\\)");
    private static final Pattern NUMBER = Pattern.compile("0[xX][0-9a-fA-F]{8}");
    private static final Pattern DIGITS = Pattern.compile("[0-9a-fA-F]{6,8}");

    static Paint parse(String raw) {
        if (raw == null || raw.length() > 100 || raw.indexOf('\n') >= 0 || raw.indexOf('\r') >= 0) return null;
        String text = raw.strip();
        var hex = HEX.matcher(text);
        if (hex.matches()) {
            String s = hex.group(1).toUpperCase(Locale.ROOT);
            if (s.length() == 3) s = s.replaceAll("(.)", "$1$1");
            return s.length() == 8 ? new Paint(s, true) : new Paint("FF" + s, false);
        }
        var rgb = RGB.matcher(text);
        if (!rgb.matches()) return null;
        boolean alpha = rgb.group(5) != null;
        if (alpha != (rgb.group(1).length() == 4)) return null;
        int r = Integer.parseInt(rgb.group(2)), g = Integer.parseInt(rgb.group(3)), b = Integer.parseInt(rgb.group(4));
        double a = alpha ? Double.parseDouble(rgb.group(5)) : 1;
        if (r > 255 || g > 255 || b > 255 || a > 1) return null;
        return new Paint(String.format(Locale.ROOT, "%02X%02X%02X%02X", Math.round(a * 255), r, g, b), alpha);
    }

    static Edit edit(CharSequence source, int start, int end, Paint paint) {
        if (paint == null || end - start > 128) return null;
        int from = Math.max(0, start - 256);
        String before = source.subSequence(from, start).toString();
        String after = source.subSequence(end, Math.min(end + 128, source.length())).toString();
        String selection = source.subSequence(start, end).toString();
        String digits = paint.digits();
        var arg = ARG.matcher(before);
        if (arg.find()) {
            if (!END.matcher(after).lookingAt() || (from > 0 && arg.start() == 0)) return null;
            String prefix = arg.group(1);
            if (prefix == null) {
                if (!selection.isEmpty() && !NUMBER.matcher(selection).matches()) return null;
                return new Edit(start, end, "0x" + digits);
            }
            boolean hasAlpha = prefix.length() == 4;
            if (!selection.isEmpty() && (selection.length() != (hasAlpha ? 6 : 8)
                    || !DIGITS.matcher(selection).matches())) return null;
            // 只有选区完整覆盖 RGB 或参数尚未补全时，才允许向左覆盖旧透明度。
            if (hasAlpha && paint.explicitAlpha()) return new Edit(start - 2, end, digits);
            return new Edit(start, end, hasAlpha ? digits.substring(2) : digits);
        }
        if (!selection.isEmpty() && !WHOLE.matcher(selection).matches()) return null;
        if (!START.matcher(before).find() || !AFTER.matcher(after).lookingAt()) return null;
        String constant = selection.startsWith("const") ? "const " : "";
        return new Edit(start, end, constant + "Color(0x" + digits + ")");
    }
}
