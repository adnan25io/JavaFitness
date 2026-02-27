import ui.MainFrame;

import javax.swing.SwingUtilities;

// Application entry point for the fitness tracker.
public class App {
    // Launch the Swing UI on the Event Dispatch Thread.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
