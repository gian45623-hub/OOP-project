import characters.*;
import characters.Character;
import engine.*;
import util.*;

public class Main {

    public static void main(String[] args) {
        // para sa game logic para hindi mag freeze ang UI
        new Thread(() -> {
            // ni initailize ang main frame para sa game
            javax.swing.SwingUtilities.invokeLater(() -> {
                ui.MainFrame app = ui.MainFrame.getInstance();
                app.addPanel(new ui.MainMenuPanel(), "MENU");
                app.addPanel(new ui.CharacterSelectPanel(), "SELECT");
                app.addPanel(new ui.GamePanel(), "GAME");
                app.showPanel("MENU");
                app.setVisible(true);
            });

            showMainMenu();
            Character player = chooseCharacter();

            // para lumipat ng panel
            javax.swing.SwingUtilities.invokeLater(() -> {
                ui.MainFrame.getInstance().showPanel("GAME");
            });

            StoryManager storyManager = new StoryManager(player);
            GameEngine engine = new GameEngine(player, storyManager);
            engine.start();
        }).start();
    }

    private static void showMainMenu() {
        boolean startGame = false;
        while (!startGame) {
            // para makita menu panel
            javax.swing.SwingUtilities.invokeLater(() -> {
                ui.MainFrame.getInstance().showPanel("MENU");
            });

            // dito iniintay ang input ng user pra malaro na HAHA
            int choice = InputHandler.getInt(1, 4);
            switch (choice) {
                case 1 -> startGame = true;
                case 3 -> {
                    System.out.println("\n  +==========================================+");
                    System.out.println("  |                 CREDITS                  |");
                    System.out.println("  +==========================================+");
                    System.out.println("  | Game Design & Programming: Gian          |");
                    System.out.println("  | UI & Visuals: Gian                       |");
                    System.out.println("  | Story & World: Gian & Harry              |");
                    System.out.println("  |             HAHAHAHAHHAHA                |");
                    System.out.println("  +------------------------------------------+");
                    InputHandler.waitForEnter();
                }
                case 4 -> System.exit(0);
            }
        }
    }

    private static Character chooseCharacter() {
        // para makita character select panel
        javax.swing.SwingUtilities.invokeLater(() -> {
            ui.MainFrame.getInstance().showPanel("SELECT");
        });

        int choice = InputHandler.getInt(1, 3);

        return switch (choice) {
            case 1 -> {
                System.setProperty("aethermoor.selectedCharacter", "Mage");
                yield new Mage();
            }
            case 2 -> {
                System.setProperty("aethermoor.selectedCharacter", "Knight");
                yield new Knight();
            }
            case 3 -> {
                System.setProperty("aethermoor.selectedCharacter", "Priest");
                yield new Priest();
            }
            default -> throw new IllegalStateException("Invalid choice");
        };
    }
}
