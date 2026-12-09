package com.zurrtum.create.client.content.equipment.clipboard;

import com.mojang.blaze3d.platform.ClipboardManager;
import org.jspecify.annotations.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 26.4 port of {@code net.minecraft.client.gui.font.TextFieldHelper} (removed upstream).
 * Same behaviour as the 1.21.x original: a cursor/selection state machine over a
 * supplier-backed text value with clipboard access and an optional validation callback.
 */
public class ClipboardTextHelper {
    private final Supplier<String> text;
    private final Consumer<String> onChange;
    private final Supplier<String> clipboardGetter;
    private final Consumer<String> clipboardSetter;
    private final BooleanSupplier validator;

    private int cursorPos;
    private int selectionAnchor = -1;

    public ClipboardTextHelper(
        Supplier<String> text,
        Consumer<String> onChange,
        Supplier<String> clipboardGetter,
        Consumer<String> clipboardSetter,
        BooleanSupplier validator
    ) {
        this.text = text;
        this.onChange = onChange;
        this.clipboardGetter = clipboardGetter;
        this.clipboardSetter = clipboardSetter;
        this.validator = validator;
    }

    public int getCursorPos() {
        return cursorPos;
    }

    public int getSelectionPos() {
        return selectionAnchor;
    }

    public void setCursorPos(int pos, boolean extendSelection) {
        int len = text.get().length();
        int clamped = Math.clamp(pos, 0, len);
        if (extendSelection) {
            if (selectionAnchor == -1) {
                selectionAnchor = cursorPos;
            }
        } else {
            selectionAnchor = -1;
        }
        cursorPos = clamped;
    }

    public void setCursorToEnd() {
        cursorPos = text.get().length();
        selectionAnchor = -1;
    }

    public void selectAll() {
        cursorPos = text.get().length();
        selectionAnchor = 0;
    }

    public boolean isSelecting() {
        return selectionAnchor != -1 && selectionAnchor != cursorPos;
    }

    public void insertText(String newText) {
        String value = text.get();
        int anchor = selectionAnchor == -1 ? cursorPos : selectionAnchor;
        int start = Math.min(cursorPos, anchor);
        int end = Math.max(cursorPos, anchor);
        String result = value.substring(0, start) + newText + value.substring(end);
        if (!validator.getAsBoolean()) {
            return;
        }
        onChange.accept(result);
        cursorPos = start + newText.length();
        selectionAnchor = -1;
    }

    public void copy() {
        if (isSelecting()) {
            clipboardSetter.accept(selectedText());
        }
    }

    public void cut() {
        if (isSelecting()) {
            clipboardSetter.accept(selectedText());
            deleteSelection();
        }
    }

    public void paste() {
        insertText(clipboardGetter.get());
    }

    public void removeCharsFromCursor(int amount) {
        if (isSelecting()) {
            deleteSelection();
            return;
        }
        if (amount == 0) {
            return;
        }
        String value = text.get();
        if (amount < 0) {
            int from = Math.max(0, cursorPos + amount);
            String result = value.substring(0, from) + value.substring(cursorPos);
            if (!validator.getAsBoolean()) {
                return;
            }
            onChange.accept(result);
            cursorPos = from;
        } else {
            int to = Math.min(value.length(), cursorPos + amount);
            String result = value.substring(0, cursorPos) + value.substring(to);
            if (!validator.getAsBoolean()) {
                return;
            }
            onChange.accept(result);
        }
    }

    /** Exposes the candidate text for validation callbacks that need it. */
    public String currentText() {
        return text.get();
    }

    public void moveByChars(int amount, boolean extendSelection) {
        setCursorPos(cursorPos + amount, extendSelection);
    }

    public void moveByWords(int amount) {
        moveByWords(amount, false);
    }

    public void moveByWords(int amount, boolean extendSelection) {
        String value = text.get();
        int pos = cursorPos;
        int step = amount < 0 ? -1 : 1;
        // skip whitespace first, then word characters
        while (pos > 0 && pos < value.length() && Character.isWhitespace(value.charAt(pos))) {
            pos += step;
        }
        while (pos > 0 && pos < value.length() && !Character.isWhitespace(value.charAt(pos))) {
            pos += step;
        }
        setCursorPos(Math.clamp(pos, 0, value.length()), extendSelection);
    }

    public void setSelectionRange(int anchor, int cursor) {
        selectionAnchor = Math.clamp(anchor, 0, text.get().length());
        cursorPos = Math.clamp(cursor, 0, text.get().length());
    }

    private String selectedText() {
        String value = text.get();
        int start = Math.min(cursorPos, selectionAnchor);
        int end = Math.max(cursorPos, selectionAnchor);
        return value.substring(start, end);
    }

    private void deleteSelection() {
        String value = text.get();
        int start = Math.min(cursorPos, selectionAnchor);
        int end = Math.max(cursorPos, selectionAnchor);
        String result = value.substring(0, start) + value.substring(end);
        if (!validator.getAsBoolean()) {
            return;
        }
        onChange.accept(result);
        cursorPos = start;
        selectionAnchor = -1;
    }

    /**
     * 26.4: TextFieldHelper was removed; clipboard access moved to a lazily-created
     * {@link ClipboardManager} (previously reachable via {@code minecraft.clipboard()}).
     */
    @Nullable
    private static ClipboardManager clipboard;

    @Nullable
    public static String getClipboardContents(Minecraft minecraft) {
        return clipboard == null ? "" : clipboard.getClipboard();
    }

    public static void setClipboardContents(Minecraft minecraft, String contents) {
        if (clipboard == null) {
            clipboard = new ClipboardManager();
        }
        clipboard.setClipboard(contents);
    }

    /** Convenience for callers that only need the component text of an entry. */
    public static String textOf(Component component) {
        return component.getString();
    }
}