package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.File;
import javax.swing.Timer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import util.InputHandler;

// dto character select panel na dadaanan bago mag start ang laro
public class CharacterSelectPanel extends JPanel {

    private final Color bgColor = new Color(15, 18, 22);
    private final Color accentColor = new Color(180, 150, 100);
    private final Color fgColor = new Color(220, 215, 200);

    public CharacterSelectPanel() {
        initialize();
    }

    private void initialize() {
        setLayout(new BorderLayout());
        setBackground(bgColor);

        JLabel header = new JLabel("CHOOSE YOUR STORY", SwingConstants.CENTER);
        header.setFont(new Font("Serif", Font.BOLD, 48));
        header.setForeground(accentColor);
        header.setBorder(BorderFactory.createEmptyBorder(40, 0, 40, 0));
        add(header, BorderLayout.NORTH);
        // para sa tatlong character

        JPanel gridPanel = new JPanel(new GridLayout(1, 3, 30, 0));
        gridPanel.setOpaque(false);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(0, 50, 50, 50));

        gridPanel.add(createCharacterCard("ERYN VOSS", "The Mage",
                "\"I was right. I was always right.\n\n Now I'll prove it.\"",
                "High damage. Low defense. Raw power mechanic.", 1, "char_mage"));

        gridPanel.add(createCharacterCard("CADEN ASHFORD", "The Knight",
                "\"I did something I can never undo.\n\n That doesn't mean I stop.\"",
                "High HP. Strong defense. Rage mechanic.", 2, "char_knight"));

        gridPanel.add(createCharacterCard("SOLIA REN", "The Priest",
                "\"I don't know if anyone is listening.\n\n I'll pray anyway.\"",
                "Balanced. Healer. Faith mechanic.", 3, "char_priest"));

        add(gridPanel, BorderLayout.CENTER);
    }

    // para sa tatlong character card
    private JPanel createCharacterCard(String name, String sub, String quote, String desc, int choice,
            String baseImgName) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(25, 28, 35));
        card.setBorder(BorderFactory.createLineBorder(new Color(45, 48, 55), 2));

        // pra makita ang character image
        JPanel portraitContainer = new JPanel(new BorderLayout());
        portraitContainer.setOpaque(false);
        portraitContainer.setPreferredSize(new Dimension(300, 400));
        portraitContainer.setMaximumSize(new Dimension(300, 400));

        String[] extensions = { ".gif", ".png" };
        Image finalImg = null;
        for (String ext : extensions) {
            String path = "src/assets/images/" + baseImgName + ext;
            File f = new File(path);
            if (f.exists()) {
                finalImg = new ImageIcon(path).getImage();
                break;
            }
        }
        // nilalagay yung image ng character sa card
        if (finalImg != null) {
            final Image imgToDraw = finalImg;
            JPanel portrait = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    if (imgToDraw != null) {
                        int iw = imgToDraw.getWidth(this);
                        int ih = imgToDraw.getHeight(this);
                        if (iw > 0 && ih > 0) {
                            double aspect = (double) iw / ih;
                            int targetH = getHeight() - 20;
                            int targetW = (int) (targetH * aspect);
                            if (targetW > getWidth() - 20) {
                                targetW = getWidth() - 20;
                                targetH = (int) (targetW / aspect);
                            }
                            int x = (getWidth() - targetW) / 2;
                            int y = (getHeight() - targetH) / 2;
                            g.drawImage(imgToDraw, x, y, targetW, targetH, this);
                        }
                    }
                }
            };
            portrait.setOpaque(false);
            portraitContainer.add(portrait, BorderLayout.CENTER);
        } else {
            JLabel missing = new JLabel("[Portrait Missing]", SwingConstants.CENTER);
            missing.setForeground(Color.GRAY);
            portraitContainer.add(missing, BorderLayout.CENTER);
        }

        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(portraitContainer);
        card.add(Box.createRigidArea(new Dimension(0, 20)));

        JLabel nameLbl = new JLabel(name.trim(), SwingConstants.CENTER);
        nameLbl.setFont(new Font("Serif", Font.BOLD, 28));
        nameLbl.setForeground(accentColor);
        nameLbl.setAlignmentX(JPanel.CENTER_ALIGNMENT);
        card.add(nameLbl);

        JLabel subLbl = new JLabel(sub, SwingConstants.CENTER);
        subLbl.setFont(new Font("SansSerif", Font.ITALIC, 18));
        subLbl.setForeground(fgColor.darker());
        subLbl.setAlignmentX(JPanel.CENTER_ALIGNMENT);
        card.add(subLbl);

        card.add(Box.createRigidArea(new Dimension(0, 10))); // Reduced gap

        String htmlQuote = quote.trim().replace("\n\n", "\n").replace("\n", "<br/>");
        JLabel quoteLbl = new JLabel(
                "<html><div style='text-align: center; width: 260px;'><i>" + htmlQuote + "</i></div></html>",
                SwingConstants.CENTER);
        quoteLbl.setFont(new Font("Serif", Font.PLAIN, 16));
        quoteLbl.setForeground(fgColor);
        quoteLbl.setAlignmentX(JPanel.CENTER_ALIGNMENT);
        card.add(quoteLbl);

        String htmlDesc = desc.trim().replace("\n\n", "\n").replace("\n", "<br/>");
        JLabel descLbl = new JLabel(
                "<html><div style='text-align: center; width: 260px;'>" + htmlDesc + "</div></html>",
                SwingConstants.CENTER);
        descLbl.setFont(new Font("SansSerif", Font.PLAIN, 14));
        descLbl.setForeground(accentColor.darker());
        descLbl.setAlignmentX(JPanel.CENTER_ALIGNMENT);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(descLbl);

        card.add(Box.createVerticalGlue());

        JButton selectBtn = new JButton("SELECT");
        selectBtn.setFont(new Font("SansSerif", Font.BOLD, 18));
        selectBtn.setForeground(Color.BLACK);
        selectBtn.setBackground(accentColor);
        selectBtn.setFocusPainted(false);
        selectBtn.setAlignmentX(JPanel.CENTER_ALIGNMENT);
        selectBtn.setMaximumSize(new Dimension(150, 45));
        selectBtn.addActionListener(e -> {
            InputHandler.submitInput(String.valueOf(choice));
        });

        card.add(selectBtn);
        card.add(Box.createRigidArea(new Dimension(0, 30)));

        return card;
    }
}
