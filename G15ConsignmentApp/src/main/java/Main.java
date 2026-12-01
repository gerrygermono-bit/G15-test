import javax.swing.SwingUtilities;
import controller.MainMenuController;
import model.MainMenuModel;
import view.MainMenuView;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainMenuView view = new MainMenuView();
            MainMenuModel model = new MainMenuModel();
            new MainMenuController(view, model);
            view.setVisible(true);
        });
    }
}
