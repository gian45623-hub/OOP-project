package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import util.InputHandler;

public class MainMenuPanel extends JPanel {

    private final Color bgColor = new Color(10, 12, 15);
    private final Color accentColor = new Color(180, 150, 100);
    private final Color fgColor = new Color(220, 215, 200);

    public MainMenuPanel() {
        initialize();
    }

    private void initialize() {
        setLayout(new BorderLayout());
        setBackground(bgColor);

        // Custom Background with Gradient
        JPanel contentPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(25, 30, 40), 0, getHeight(), Color.BLACK);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        contentPanel.setLayout(new BorderLayout());
        add(contentPanel, BorderLayout.CENTER);

        // Title Section
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(100, 0, 0, 0));

        JLabel lblTitle = new JLabel("A E T H E R M O O R");
        lblTitle.setFont(new Font("Serif", Font.BOLD, 120));
        lblTitle.setForeground(accentColor);
        lblTitle.setAlignmentX(JPanel.CENTER_ALIGNMENT);
        titlePanel.add(lblTitle);

        JLabel lblSubtitle = new JLabel("A Broken Kingdom. Three Souls Lost. One Truth Yet To Burn.");
        lblSubtitle.setFont(new Font("Serif", Font.BOLD, 28));
        lblSubtitle.setForeground(fgColor);
        lblSubtitle.setAlignmentX(JPanel.CENTER_ALIGNMENT);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 20)));
        titlePanel.add(lblSubtitle);

        contentPanel.add(titlePanel, BorderLayout.NORTH);

        // Buttons Section
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 0, 100, 0));

        buttonPanel.add(createMenuButton("START NEW GAME", 1));
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        buttonPanel.add(createMenuButton("CREDITS", 3));
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        buttonPanel.add(createMenuButton("EXIT", 4));

        contentPanel.add(buttonPanel, BorderLayout.CENTER);
    }

    private JButton createMenuButton(String text, int choice) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 22));
        btn.setForeground(fgColor);
        btn.setBackground(new Color(30, 35, 45));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accentColor, 1),
                BorderFactory.createEmptyBorder(15, 40, 15, 40)));
        btn.setAlignmentX(JPanel.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(400, 60));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(accentColor);
                btn.setForeground(Color.BLACK);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(30, 35, 45));
                btn.setForeground(fgColor);
            }
        });

        btn.addActionListener(e -> {
            InputHandler.submitInput(String.valueOf(choice));
            if (choice == 4) {
                System.exit(0);
            }
        });

        return btn;
    }
}
