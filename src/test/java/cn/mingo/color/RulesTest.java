/// @Author: 袁凤鸣
/// @Date: 2026-12-18
/// @LastEditors: 袁凤鸣
/// @LastEditTime: 2026-12-18 17:57:14
/// @FilePath: src/test/java/cn/mingo/color/RulesTest.java
/// @Description: 验证颜色解析、边界及替换范围
package cn.mingo.color;

public final class RulesTest {
    private static int count;

    private static void check(String code, String input, String expected) {
        int start = code.indexOf('|'), end = code.lastIndexOf('|') - 1;
        String source = code.replace("|", "");
        var edit = Rules.edit(source, start, end, Rules.parse(input));
        String value = edit == null ? "-" : source.substring(0, edit.start()) + edit.value() + source.substring(edit.end());
        if (!expected.equals(value)) throw new AssertionError(code + " " + input + " => " + value);
        count++;
    }

    public static void main(String[] args) {
        check("color: ||,", "#f8f8f8", "color: Color(0xFFF8F8F8),");
        check("color: const ||", "#ABC", "color: const Color(0xFFAABBCC)");
        check("var x = ||;", " #11223344 ", "var x = Color(0x11223344);");
        check("Color(||)", "rgb(255,0, 0)", "Color(0xFFFF0000)");
        check("Color(0x||)", "rgba(255, 0, 0, 0.5)", "Color(0x80FF0000)");
        check("Color(0x80||)", "#ABCDEF", "Color(0x80ABCDEF)");
        check("Color(0x80||)", "#00123456", "Color(0x00123456)");
        check("Color(0x80|123456|)", "#ABCDEF", "Color(0x80ABCDEF)");
        check("Color(0x80|123456|)", "#11223344", "Color(0x11223344)");
        check("Color(0x11|123456|)", "rgba(255,0,0,.5)", "Color(0x80FF0000)");
        check("Color(0x|80123456|)", "#ABCDEF", "Color(0xFFABCDEF)");
        check("Color(|0x80123456|)", "#ABCDEF", "Color(0xFFABCDEF)");
        check("|Color(0x80123456)|", "#ABCDEF", "Color(0xFFABCDEF)");
        check("|const Color(0x80123456)|", "#ABCDEF", "const Color(0xFFABCDEF)");
        check("||", "rgba(0,0,0,0)", "Color(0x00000000)");
        check("||", "rgba(255,255,255,1)", "Color(0xFFFFFFFF)");
        for (String s : new String[]{"123456","F8F8F8","#12","#1234","#1234567","#xxx","rgba(1,2,3)",
                "rgb(1,2,3,0)","rgb(256,0,0)","rgba(0,0,0,1.1)","#fff\n","#fff;","#abc #abc","0x12345678"})
            check("||", s, "-");
        for (String s : new String[]{"Color(0x12|ABC|DEF)","Color(0x12|12345|)","Color(0x12||ABCDEF)",
                "OtherColor(0x11|123456|)","abc||","||abc","color: |a + b|","Color(0x||FF)"})
            check(s, "#11223344", "-");
        System.out.println("通过 " + count + " 个颜色及选区用例");
    }
}
