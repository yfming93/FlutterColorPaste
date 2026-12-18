/// @Author: 袁凤鸣
/// @Date: 2026-12-18
/// @LastEditors: 袁凤鸣
/// @LastEditTime: 2026-12-18 17:56:41
/// @FilePath: src/main/java/cn/mingo/color/ColorToggle.java
/// @Description: 在工具菜单持久化智能粘贴开关
package cn.mingo.color;

import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.actionSystem.*;
import com.intellij.openapi.project.DumbAware;
import org.jetbrains.annotations.NotNull;

public final class ColorToggle extends ToggleAction implements DumbAware {
    private static final String KEY = "cn.mingo.flutter.color.paste.enabled";

    static boolean enabled() {
        return PropertiesComponent.getInstance().getBoolean(KEY, true);
    }

    @Override public boolean isSelected(@NotNull AnActionEvent event) { return enabled(); }

    @Override public void setSelected(@NotNull AnActionEvent event, boolean value) {
        PropertiesComponent.getInstance().setValue(KEY, value, true);
    }

    @Override public @NotNull ActionUpdateThread getActionUpdateThread() { return ActionUpdateThread.BGT; }
}
