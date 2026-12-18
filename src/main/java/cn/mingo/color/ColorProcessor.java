/// @Author: 袁凤鸣
/// @Date: 2026-12-18
/// @LastEditors: 袁凤鸣
/// @LastEditTime: 2026-12-18 17:56:41
/// @FilePath: src/main/java/cn/mingo/color/ColorProcessor.java
/// @Description: 检查 Dart 编辑器及词法上下文，只替换本次粘贴文本
package cn.mingo.color;

import com.intellij.codeInsight.editorActions.CopyPastePreProcessor;
import com.intellij.lang.LanguageParserDefinitions;
import com.intellij.openapi.editor.*;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;

public final class ColorProcessor implements CopyPastePreProcessor {
    @Override public String preprocessOnCopy(PsiFile file, int[] starts, int[] ends, String text) {
        return null;
    }

    static boolean eligible(Editor editor, PsiFile file) {
        if (file == null || !"Dart".equals(file.getLanguage().getID()) || !file.getName().endsWith(".dart")
                || file.getName().endsWith(".g.dart") || file.getName().endsWith(".freezed.dart")
                || editor.isDisposed() || editor.isViewer() || editor.isColumnMode() || editor.isOneLineMode()
                || editor.getEditorKind() != EditorKind.MAIN_EDITOR || editor.getCaretModel().getCaretCount() != 1
                || !editor.getDocument().isWritable() || !ColorToggle.enabled()) return false;
        var header = editor.getDocument().getCharsSequence();
        return !header.subSequence(0, Math.min(512, header.length())).toString().contains("GENERATED CODE - DO NOT MODIFY");
    }

    static Rules.Edit compute(Editor editor, PsiFile file, Rules.Paint paint) {
        if (paint == null) return null;
        var doc = editor.getDocument();
        int start = editor.getSelectionModel().getSelectionStart();
        int end = editor.getSelectionModel().getSelectionEnd();
        var edit = Rules.edit(doc.getCharsSequence(), start, end, paint);
        if (edit == null || doc.getRangeGuard(edit.start(), end) != null) return null;
        var parser = LanguageParserDefinitions.INSTANCE.forLanguage(file.getLanguage());
        if (parser == null) return null;
        // 使用实时高亮词法信息，避免依赖尚未提交的语法树。
        var it = editor.getHighlighter().createIterator(Math.max(0, edit.start() - 1));
        while (!it.atEnd() && it.getStart() <= end) {
            var type = it.getTokenType();
            if (parser.getCommentTokens().contains(type) || parser.getStringLiteralElements().contains(type)) return null;
            it.advance();
        }
        return edit;
    }

    @Override public @NotNull String preprocessOnPaste(Project project, PsiFile file, Editor editor,
                                                       String text, RawText raw) {
        if (!eligible(editor, file)) return text;
        var edit = compute(editor, file, Rules.parse(text));
        return edit != null && edit.start() == editor.getSelectionModel().getSelectionStart() ? edit.value() : text;
    }
}
