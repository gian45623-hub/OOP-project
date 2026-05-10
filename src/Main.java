import characters.*;
import characters.Character;
import engine.*;
import util.*;

public class Main {

    public static void main(String[] args) {
        // Run the game logic on a background thread so it doesn't freeze the UI
        new Thread(() -> {
            // Initialize the Main Frame and its panels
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

            // Switch to the Game Panel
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
            // Ensure the menu panel is shown
            javax.swing.SwingUtilities.invokeLater(() -> {
                ui.MainFrame.getInstance().showPanel("MENU");
            });

            // Wait for input from the GUI
            int choice = InputHandler.getInt(1, 4);
            switch (choice) {
                case 1 -> startGame = true;
                case 3 -> {
                    System.out.println("\n  +==========================================+");
                    System.out.println("  |                 CREDITS                  |");
                    System.out.println("  +==========================================+");
                    System.out.println("  | Game Design & Programming: The Developer |");
                    System.out.println("  | UI & Visuals: Aethermoor Team            |");
                    System.out.println("  | Story & World: The Lorekeeper            |");
                    System.out.println("  +------------------------------------------+");
                    InputHandler.waitForEnter();
                }
                case 4 -> System.exit(0);
            }
        }
    }

    private static Character chooseCharacter() {
        // Switch to Character Selection panel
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
