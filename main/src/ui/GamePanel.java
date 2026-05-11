package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.concurrent.ThreadLocalRandom;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.sound.midi.InvalidMidiDataException;
import java.awt.image.FilteredImageSource;
import java.awt.image.ImageProducer;
import java.awt.image.RGBImageFilter;
import java.awt.Toolkit;
import javax.sound.midi.MidiEvent;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Sequence;
import javax.sound.midi.Sequencer;
import javax.sound.midi.ShortMessage;
import javax.sound.midi.Track;

import util.InputHandler;

public class GamePanel extends JPanel {
    private enum SceneType {
        TITLE, DUSKWALL_MARKET, ROAD, FOREST, WAYSTATION, VILLAGE, TAVERN, VALDENMERE, SPIRE, FORTRESS, REFUGEE_CAMP,
        SACRED_FLAME, VAULT, COMBAT
    }

    private static GamePanel instance;
    private JTextArea textArea;
    private JScrollPane textScrollPane;
    private JPanel actionPanel;
    private JPanel uiTray;
    private GameCanvas canvas;
    private JLabel timerLabel;
    private JLabel sceneLabel;
    private JButton musicToggleButton;
    private Timer countdownTimer;
    private Sequencer musicSequencer;
    private int secondsRemaining = 90;
    private int timerMinChoice;
    private int timerMaxChoice;
    private boolean musicPlaying;
    private SceneType currentScene = SceneType.TITLE;
    private String currentSceneTitle = "A E T H E R M O O R";
    private String storyContext = "";

    // Darker, Grittier Palette na design/bacground na ginagamit sa buong laro
    private final Color bgColor = new Color(10, 12, 15);
    private final Color fgColor = new Color(220, 215, 200);
    private final Color accentColor = new Color(180, 150, 100);
    private final Color trayColor = new Color(15, 18, 22, 240);
    private final Color trayBorder = new Color(45, 42, 38);
    private final Color buttonBg = new Color(28, 32, 36);
    private final Color buttonBgHover = new Color(40, 45, 52);

    // Fonts
    private final Font logFont = new Font("Monospaced", Font.PLAIN, 15);
    private final Font uiFont = new Font("SansSerif", Font.BOLD, 13);
    private final Font titleFont = new Font("Serif", Font.BOLD, 22);

    public GamePanel() {
        setLayout(new BorderLayout());
        setBackground(bgColor);
        initialize();
        instance = this;
        redirectSystemOut();
        SwingUtilities.invokeLater(this::layoutResponsiveComponents);
    }

    private void initialize() {
        // Main Visual Area pero para sa akin main visual area lang to
        canvas = new GameCanvas();
        canvas.setLayout(null);
        add(canvas, BorderLayout.CENTER);

        // Bottom UI Tray na parang lagayan ng action/choices at story log
        uiTray = new JPanel(null);
        uiTray.setOpaque(true);
        uiTray.setBackground(trayColor);
        uiTray.setPreferredSize(new Dimension(0, 240));
        uiTray.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, trayBorder));
        add(uiTray, BorderLayout.SOUTH);

        // Story Log (Left side of tray) para to sa narration/story ng laro
        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setForeground(fgColor);
        textArea.setBackground(trayColor);
        textArea.setFont(logFont);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setMargin(new Insets(10, 15, 10, 15));

        textScrollPane = new JScrollPane(textArea);
        textScrollPane.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, trayBorder));
        textScrollPane.getViewport().setOpaque(false);
        textScrollPane.setOpaque(false);
        textScrollPane.getVerticalScrollBar().setUI(createScrollBarUI());
        uiTray.add(textScrollPane);

        // Action Panel (Right side of tray) dito naman yung choices ng player
        actionPanel = new JPanel();
        actionPanel.setLayout(new BoxLayout(actionPanel, BoxLayout.Y_AXIS));
        actionPanel.setOpaque(false);
        uiTray.add(actionPanel);

        // HUD Elements (Floating on canvas)
        // scene label yung title ng current scene
        sceneLabel = new JLabel(currentSceneTitle);
        sceneLabel.setFont(titleFont);
        sceneLabel.setForeground(accentColor);
        sceneLabel.setOpaque(true);
        sceneLabel.setBackground(new Color(10, 12, 15, 180));
        sceneLabel.setHorizontalAlignment(JLabel.CENTER);
        sceneLabel.setBorder(BorderFactory.createLineBorder(trayBorder, 1));
        canvas.add(sceneLabel);

        timerLabel = new JLabel();
        timerLabel.setFont(uiFont.deriveFont(15f));
        timerLabel.setForeground(fgColor);
        timerLabel.setBackground(new Color(10, 12, 15, 180));
        timerLabel.setOpaque(true);
        timerLabel.setHorizontalAlignment(JLabel.CENTER);
        timerLabel.setBorder(BorderFactory.createLineBorder(trayBorder, 1));
        timerLabel.setVisible(false);
        canvas.add(timerLabel);

        musicToggleButton = createStyledButton("Music: Off");
        musicToggleButton.setFont(uiFont.deriveFont(11f));
        musicToggleButton.addActionListener(e -> toggleMusic());
        canvas.add(musicToggleButton);
        // para nagbabago yung size ng game panel kapag nagbabago yung size ng screen
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layoutResponsiveComponents();
            }
        });
    }

    public void cleanup() {
        stopChoiceTimer();
        if (musicSequencer != null) {
            musicSequencer.stop();
            musicSequencer.close();
        }
    }

    // yung mismong game screen
    private class GameCanvas extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            paintSceneBackground(g2, getWidth(), getHeight());

            int groundY = (int) (getHeight() * 0.9);
            int charH = (int) (getHeight() * 0.5);
            String selected = System.getProperty("aethermoor.selectedCharacter");

            if (selected == null) {
                drawCharacter(g2, "Mage", (int) (getWidth() * 0.2), groundY, charH - 40);
                drawCharacter(g2, "Knight", (int) (getWidth() * 0.5), groundY, charH);
                drawCharacter(g2, "Priest", (int) (getWidth() * 0.8), groundY, charH - 20);
            } else {
                drawCharacter(g2, selected, (int) (getWidth() * 0.5), groundY, charH + 20);
            }
            g2.dispose();
        }
    }

    private void layoutResponsiveComponents() {
        int w = getWidth();
        int h = getHeight();
        int trayH = 240;

        if (w == 0 || h == 0)
            return;

        // HUD Positions para to sa title/scene name, timer, at music button
        sceneLabel.setBounds(20, 20, 300, 50);
        timerLabel.setBounds(w - 220, 20, 90, 50);
        musicToggleButton.setBounds(w - 120, 20, 100, 50);

        // Tray Layout para to sa story log at choices
        int logWidth = (int) (w * 0.65);
        textScrollPane.setBounds(0, 0, logWidth, trayH);
        actionPanel.setBounds(logWidth + 20, 20, Math.max(10, w - logWidth - 40), trayH - 40);

        uiTray.revalidate();
    }

    // para sa pag lagay ng background images ng scene para to sa aesthetic HAHAH
    private void paintSceneBackground(Graphics2D g2, int width, int height) {
        String sceneName = currentScene.name().toLowerCase();
        java.awt.Image bg = loadImage("src/assets/images/scene_" + sceneName + ".png");
        if (bg != null) {
            double aspect = (double) bg.getWidth(null) / bg.getHeight(null);
            int dw = width, dh = height;
            if ((double) width / height > aspect)
                dh = (int) (width / aspect);
            else
                dw = (int) (height * aspect);
            g2.drawImage(bg, (width - dw) / 2, (height - dh) / 2, dw, dh, null);
        } else {
            g2.setPaint(new java.awt.GradientPaint(0, 0, new Color(20, 25, 30), 0, height, Color.BLACK));
            g2.fillRect(0, 0, width, height);
        }
    }

    // ginagamit yung character image tapos nilalagay sa screen pero dapat kasya
    // sila sa screen yung character nilagay na din na ginagamit base sa pinili mong
    // character para di mag ka iba yung character na lumalabas
    private void drawCharacter(Graphics2D g2, String charClass, int x, int gy, int h) {
        String path = "src/assets/images/char_" + charClass.toLowerCase() + ".gif";
        java.awt.Image img = loadImage(path);
        if (img == null)
            img = loadImage(path.replace(".gif", ".png"));

        if (img != null) {
            int imgW = img.getWidth(canvas);
            int imgH = img.getHeight(canvas);
            if (imgW > 0 && imgH > 0) {
                double aspect = (double) imgW / imgH;
                int dw = (int) (h * aspect);
                g2.drawImage(img, x - dw / 2, gy - h, dw, h, canvas);
            } else {
                canvas.repaint();
            }
        } else {
            g2.setColor(accentColor);
            g2.drawRect(x - 20, gy - h, 40, h);
        }
    }

    // cache para malaman kung nasaan yung image tapos nilalagay sa screen
    private java.util.Map<String, java.awt.Image> cache = new java.util.HashMap<>();

    private java.awt.Image loadImage(String p) {
        if (!cache.containsKey(p)) {
            try {
                java.io.File f = new java.io.File(p);
                if (f.exists()) {
                    if (p.toLowerCase().endsWith(".gif")) {
                        java.awt.Image gif = new javax.swing.ImageIcon(f.getAbsolutePath()).getImage();
                        cache.put(p, makeTransparent(gif));
                    } else {
                        cache.put(p, javax.imageio.ImageIO.read(f));
                    }
                } else {
                    cache.put(p, null);
                }
            } catch (Exception e) {
                cache.put(p, null);
            }
        }
        return cache.get(p);
    }

    // para ginagamit sa transparency ng image
    private java.awt.Image makeTransparent(java.awt.Image img) {
        if (img == null)
            return null;
        RGBImageFilter filter = new RGBImageFilter() {
            public final int filterRGB(int x, int y, int rgb) {
                int r = (rgb >> 16) & 0xff;
                int g = (rgb >> 8) & 0xff;
                int b = rgb & 0xff;
                if (r > 250 && g > 250 && b > 250)
                    return 0x00FFFFFF & rgb;
                return rgb;
            }
        };
        ImageProducer ip = new FilteredImageSource(img.getSource(), filter);
        return Toolkit.getDefaultToolkit().createImage(ip);
    }

    // update scene from text dapat yung title ng scene, pag sinabi kasing combat
    // dapat combat yung scene, tapos yung scene context dapat yung pinagsama na
    // title + story context para malaman yung scene
    private void updateSceneFromText(String t) {
        storyContext = (storyContext + " " + t).toLowerCase();
        if (storyContext.length() > 4000)
            storyContext = storyContext.substring(storyContext.length() - 4000);
        SceneType ns = currentScene;
        String nt = currentSceneTitle;
        if (containsAny(t, "ACT I", "ACT II", "ACT III"))
            nt = t.trim();
        if (containsAny(storyContext, "combat:", "attacks!", "confronts you", "guard", "battle")) {
            ns = SceneType.COMBAT;
            nt = "Combat";
        } else if (containsAny(storyContext, "vault", "flame")) {
            ns = SceneType.VAULT;
            nt = "The Vault";
        } else if (containsAny(storyContext, "duskwall")) {
            ns = SceneType.DUSKWALL_MARKET;
            nt = "Duskwall";
        } else if (containsAny(storyContext, "forest")) {
            ns = SceneType.FOREST;
            nt = "The Forest";
        } else if (containsAny(storyContext, "valdenmere")) {
            ns = SceneType.VALDENMERE;
            nt = "Valdenmere";
        }
        currentScene = ns;
        currentSceneTitle = nt;
        sceneLabel.setText(currentSceneTitle);
    }

    // ginagamit to sa update scene from text para alam kung alin yung scene
    private boolean containsAny(String s, String... n) {
        for (String x : n)
            if (s.toLowerCase().contains(x))
                return true;
        return false;
    }

    // para ginagamit sa transparency ng image na ginagamit sa scene
    private void redirectSystemOut() {
        OutputStream out = new OutputStream() {
            @Override
            public void write(int b) {
                appendOutput(String.valueOf((char) b));
            }

            @Override
            public void write(byte[] b, int off, int len) {
                appendOutput(new String(b, off, len));
            }
        };
        System.setOut(new PrintStream(out, true));
    }

    // para makuha yung instance ng game panel
    public static GamePanel getInstance() {
        return instance;
    }

    // para sa pag add ng text sa game panel
    public void appendOutput(String t) {
        SwingUtilities.invokeLater(() -> {
            updateSceneFromText(t);
            textArea.append(t);
            textArea.setCaretPosition(textArea.getDocument().getLength());
            canvas.repaint();
        });
    }

    // para sa pag add ng number choices sa game panel pero dapat kasya sila sa
    // screen
    public void showNumberChoices(int min, int max) {
        SwingUtilities.invokeLater(() -> {
            actionPanel.removeAll();
            if (max - min + 1 >= 3)
                startChoiceTimer(min, max);
            else
                stopChoiceTimer();
            for (int i = min; i <= max; i++) {
                JButton b = createStyledButton(String.valueOf(i));
                final int choice = i;
                b.addActionListener(e -> {
                    stopChoiceTimer();
                    clearButtons();
                    InputHandler.submitInput(String.valueOf(choice));
                });
                actionPanel.add(b);
                actionPanel.add(Box.createRigidArea(new Dimension(0, 8)));
            }
            actionPanel.revalidate();
            actionPanel.repaint();
        });
    }

    // para sa pag add ng continue button sa game panel pag walang pinipili
    public void showContinueButton() {
        SwingUtilities.invokeLater(() -> {
            actionPanel.removeAll();
            stopChoiceTimer();
            JButton b = createStyledButton("Continue");
            b.addActionListener(e -> {
                clearButtons();
                InputHandler.submitInput("");
            });
            actionPanel.add(b);
            actionPanel.revalidate();
            actionPanel.repaint();
        });
    }

    // para sa pag clear ng buttons sa game panel pagkatapos pumili
    public void clearButtons() {
        SwingUtilities.invokeLater(() -> {
            actionPanel.removeAll();
            actionPanel.revalidate();
            actionPanel.repaint();
        });
    }

    // para sa pag create ng styled button sa game panel yun lng AHAHA
    private JButton createStyledButton(String t) {
        JButton b = new JButton(t);
        b.setFont(uiFont);
        b.setForeground(fgColor);
        b.setBackground(buttonBg);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(trayBorder, 1));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.addChangeListener(e -> b.setBackground(b.getModel().isRollover() ? buttonBgHover : buttonBg));
        return b;
    }

    // para sa pag start ng choice timer sa game panel pag may time limit at 90
    // seconds yung time limit tapos pag naubos yung time pipili sya ng random
    // number tas submit nya yun
    public void startChoiceTimer(int min, int max) {
        timerMinChoice = min;
        timerMaxChoice = max;
        secondsRemaining = 90;
        timerLabel.setVisible(true);
        updateTimerLabel();
        if (countdownTimer != null)
            countdownTimer.stop();
        countdownTimer = new Timer(1000, e -> {
            if (secondsRemaining > 0) {
                secondsRemaining--;
                updateTimerLabel();
            } else {
                countdownTimer.stop();
                int r = ThreadLocalRandom.current().nextInt(timerMinChoice, timerMaxChoice + 1);
                appendOutput("\n[Time Up: Random choice " + r + "]\n");
                InputHandler.submitInput(String.valueOf(r));
            }
        });
        countdownTimer.start();
    }

    // para sa pag stop ng choice timer sa game panel makapili if hindi na mana need
    // ng timer sa scene
    public void stopChoiceTimer() {
        if (countdownTimer != null)
            countdownTimer.stop();
        timerLabel.setVisible(false);
    }

    // para sa pag update ng timer label sa game panel at mag change ng color
    // depende sa time remaining
    private void updateTimerLabel() {
        timerLabel.setText(String.format("%d:%02d", secondsRemaining / 60, secondsRemaining % 60));
        timerLabel.setForeground(secondsRemaining <= 10 ? Color.RED : fgColor);
    }

    // para sa pag toggle ng music sa game panel
    private void toggleMusic() {
        if (musicPlaying)
            stopMusic();
        else
            startMusic();
    }

    // para sa pag start ng music sa game panel
    private void startMusic() {
        try {
            if (musicSequencer == null) {
                musicSequencer = MidiSystem.getSequencer();
                musicSequencer.open();
                musicSequencer.setSequence(createBackgroundMusic());
                musicSequencer.setLoopCount(Sequencer.LOOP_CONTINUOUSLY);
            }
            musicSequencer.start();
            musicPlaying = true;
            musicToggleButton.setText("Music: On");
        } catch (Exception e) {
        }
    }

    // para sa pag stop ng music sa game panel
    private void stopMusic() {
        if (musicSequencer != null)
            musicSequencer.stop();
        musicPlaying = false;
        musicToggleButton.setText("Music: Off");
    }

    // para sa pag create ng background music
    private Sequence createBackgroundMusic() throws InvalidMidiDataException {
        Sequence seq = new Sequence(Sequence.PPQ, 24);
        Track t = seq.createTrack();
        ShortMessage m = new ShortMessage();
        m.setMessage(ShortMessage.PROGRAM_CHANGE, 0, 48, 0);
        t.add(new MidiEvent(m, 0));
        int[] mel = { 57, 60, 64, 60, 55, 59, 62, 59 };
        long tick = 0;
        for (int x : mel) {
            ShortMessage on = new ShortMessage();
            on.setMessage(ShortMessage.NOTE_ON, 0, x, 50);
            t.add(new MidiEvent(on, tick));
            ShortMessage off = new ShortMessage();
            off.setMessage(ShortMessage.NOTE_OFF, 0, x, 0);
            t.add(new MidiEvent(off, tick + 24));
            tick += 24;
        }
        return seq;
    }

    // para sa pag create ng scroll bar ui na parang sa game yung design pero pwede
    // din tanggalin to HAHAHAHA
    private BasicScrollBarUI createScrollBarUI() {
        return new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = accentColor;
                trackColor = trayColor;
            }

            @Override
            protected JButton createDecreaseButton(int o) {
                return new JButton() {
                    {
                        setPreferredSize(new Dimension(0, 0));
                    }
                };
            }

            @Override
            protected JButton createIncreaseButton(int o) {
                return new JButton() {
                    {
                        setPreferredSize(new Dimension(0, 0));
                    }
                };
            }
        };
    }
}
