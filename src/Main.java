import gui.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import repository.DataPaths;
import ui.Theme;

public class Main {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        Theme.load(DataPaths.asset("fonts"));
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        UIManager.put("ToolTip.font", Theme.body(11));
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
