/// @Author: 袁凤鸣
/// @Date: 2026-12-18
/// @LastEditors: 袁凤鸣
/// @LastEditTime: 2026-12-18 17:56:41
/// @FilePath: src/main/java/cn/mingo/color/AlphaHandler.java
/// @Description: 在原生粘贴读取选区前处理需要覆盖旧透明度的情况
package cn.mingo.color;

import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.*;
import com.intellij.openapi.editor.actionSystem.EditorActionHandler;
import com.intellij.openapi.editor.actions.PasteAction;
import com.intellij.openapi.ide.CopyPasteManager;
import com.intellij.psi.PsiDocumentManager;
import org.jetbrains.annotations.NotNull;
import java.awt.datatransfer.DataFlavor;

public final class AlphaHandler extends EditorActionHandler {
    private final EditorActionHandler original;

    public AlphaHandler(EditorActionHandler original) { this.original = original; }

    @Override protected boolean isEnabledForCaret(@NotNull Editor editor, @NotNull Caret caret, DataContext context) {
        return original.isEnabled(editor, caret, context);
    }

    @Override protected void doExecute(@NotNull Editor editor, Caret caret, DataContext context) {
        if (!replaceAlpha(editor, context)) original.execute(editor, caret, context);
    }

    private boolean replaceAlpha(Editor editor, DataContext context) {
        var project = editor.getProject();
        if (project == null || project.isDisposed() || PasteAction.TRANSFERABLE_PROVIDER.getData(context) != null) return false;
        var selection = editor.getSelectionModel();
        int start = selection.getSelectionStart(), end = selection.getSelectionEnd();
        if (start < 4 || (end != start && end - start != 6)) return false;
        var doc = editor.getDocument();
        if (!"0x".equalsIgnoreCase(doc.getCharsSequence().subSequence(start - 4, start - 2).toString())) return false;
        long stamp = doc.getModificationStamp();
        var file = PsiDocumentManager.getInstance(project).getPsiFile(doc);
        if (!ColorProcessor.eligible(editor, file)) return false;
        String text = CopyPasteManager.getInstance().getContents(DataFlavor.stringFlavor);
        var edit = ColorProcessor.compute(editor, file, Rules.parse(text));
        if (edit == null || edit.start() != start - 2) return false;
        // 不修改系统剪贴板，也不拆成先删除再粘贴两个撤销步骤。
        WriteCommandAction.runWriteCommandAction(project, "粘贴 Flutter 颜色", null, () -> {
            if (editor.isDisposed() || stamp != doc.getModificationStamp() || start != selection.getSelectionStart()
                    || end != selection.getSelectionEnd() || !doc.isWritable() || doc.getRangeGuard(edit.start(), end) != null) return;
            doc.replaceString(edit.start(), end, edit.value());
            selection.removeSelection();
            editor.getCaretModel().moveToOffset(edit.start() + edit.value().length());
            editor.getScrollingModel().scrollToCaret(ScrollType.RELATIVE);
        }, file);
        return true;
    }
}
