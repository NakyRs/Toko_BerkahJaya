package berkahjaya;

import berkahjaya.ui.LoginForm;
import berkahjaya.util.ThemeUtil;
import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        // Global Swing dark overrides — applied before any window opens
        UIManager.put("Panel.background",            ThemeUtil.BASE);
        UIManager.put("OptionPane.background",       ThemeUtil.ELEVATED);
        UIManager.put("OptionPane.messageForeground", ThemeUtil.BRIGHT);
        UIManager.put("Button.background",           ThemeUtil.MUTED);
        UIManager.put("Button.foreground",           ThemeUtil.BODY);
        UIManager.put("Button.font",                 ThemeUtil.FONT_BODY);
        UIManager.put("Label.foreground",            ThemeUtil.BODY);
        UIManager.put("Label.font",                  ThemeUtil.FONT_BODY);
        UIManager.put("TextField.background",        ThemeUtil.INPUT_BG);
        UIManager.put("TextField.foreground",        ThemeUtil.BRIGHT);
        UIManager.put("TextField.caretForeground",   ThemeUtil.LIME);
        UIManager.put("PasswordField.background",    ThemeUtil.INPUT_BG);
        UIManager.put("PasswordField.foreground",    ThemeUtil.BRIGHT);
        UIManager.put("ComboBox.background",         ThemeUtil.ELEVATED);
        UIManager.put("ComboBox.foreground",         ThemeUtil.BRIGHT);
        UIManager.put("Spinner.background",          ThemeUtil.ELEVATED);
        UIManager.put("Spinner.foreground",          ThemeUtil.BRIGHT);
        UIManager.put("ScrollPane.background",       ThemeUtil.ELEVATED);
        UIManager.put("Viewport.background",         ThemeUtil.ELEVATED);
        UIManager.put("Table.background",            ThemeUtil.ELEVATED);
        UIManager.put("Table.foreground",            ThemeUtil.BODY);
        UIManager.put("Table.gridColor",             ThemeUtil.STROKE);
        UIManager.put("TableHeader.background",      ThemeUtil.SURFACE);
        UIManager.put("TableHeader.foreground",      ThemeUtil.DIM);
        UIManager.put("SplitPane.background",        ThemeUtil.BASE);
        UIManager.put("SplitPaneDivider.background", ThemeUtil.STROKE);
        UIManager.put("ScrollBar.background",        ThemeUtil.SURFACE);
        UIManager.put("ScrollBar.thumb",             ThemeUtil.MUTED);
        UIManager.put("ScrollBar.thumbHighlight",    ThemeUtil.STROKE);
        UIManager.put("ScrollBar.width",             8);
        UIManager.put("ToolTip.background",          ThemeUtil.ELEVATED);
        UIManager.put("ToolTip.foreground",          ThemeUtil.BRIGHT);
        UIManager.put("ToolTip.border",              BorderFactory.createLineBorder(ThemeUtil.STROKE));
        UIManager.put("ToolTip.font",                ThemeUtil.FONT_SMALL);
        UIManager.put("PopupMenu.background",        ThemeUtil.ELEVATED);
        UIManager.put("PopupMenu.foreground",        ThemeUtil.BODY);
        UIManager.put("MenuItem.background",         ThemeUtil.ELEVATED);
        UIManager.put("MenuItem.foreground",         ThemeUtil.BODY);
        UIManager.put("MenuItem.selectionBackground",new Color(0x1F2A14));
        UIManager.put("MenuItem.selectionForeground",ThemeUtil.LIME);
        UIManager.put("List.background",             ThemeUtil.ELEVATED);
        UIManager.put("List.foreground",             ThemeUtil.BODY);
        UIManager.put("List.selectionBackground",    new Color(0x1F2A14));
        UIManager.put("List.selectionForeground",    ThemeUtil.LIME);

        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
