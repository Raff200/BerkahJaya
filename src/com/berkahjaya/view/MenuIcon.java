package com.berkahjaya.view;

import javax.swing.Icon;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Color;
import java.awt.BasicStroke;

public class MenuIcon implements Icon {
    
    public enum IconType {
        DASHBOARD, BARANG, CUSTOMER, KATEGORI, USER, TRANSAKSI, LAPORAN, STORE, LOGOUT
    }
    
    private IconType type;
    private int size;
    private Color color;
    
    public MenuIcon(IconType type, int size, Color color) {
        this.type = type;
        this.size = size;
        this.color = color;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        int s = size;
        int m = s / 2; // middle
        
        switch (type) {
            case DASHBOARD:
                // Draw a 2x2 grid (dashboard squares)
                g2.drawRoundRect(x + 2, y + 2, s/2 - 3, s/2 - 3, 3, 3);
                g2.drawRoundRect(x + s/2 + 1, y + 2, s/2 - 3, s/2 - 3, 3, 3);
                g2.drawRoundRect(x + 2, y + s/2 + 1, s/2 - 3, s/2 - 3, 3, 3);
                g2.drawRoundRect(x + s/2 + 1, y + s/2 + 1, s/2 - 3, s/2 - 3, 3, 3);
                break;
                
            case BARANG:
                // Draw a box (cube outline)
                g2.drawRect(x + 3, y + 6, s - 6, s - 9);
                g2.drawLine(x + 3, y + 6, x + m, y + 1);
                g2.drawLine(x + s - 3, y + 6, x + m, y + 1);
                g2.drawLine(x + m, y + 1, x + m, y + s - 3);
                g2.drawLine(x + 3, y + 6, x + s - 3, y + 6);
                break;
                
            case CUSTOMER:
                // Draw a person (circle head + curved body)
                g2.drawOval(x + m - 4, y + 2, 8, 8);
                g2.drawArc(x + 3, y + 12, s - 6, s, 0, 180);
                break;
                
            case KATEGORI:
                // Draw a list/tags
                g2.drawLine(x + 2, y + 5, x + s - 2, y + 5);
                g2.drawLine(x + 2, y + m, x + s - 2, y + m);
                g2.drawLine(x + 2, y + s - 5, x + s - 2, y + s - 5);
                break;
                
            case USER:
                // Draw a cog/settings
                g2.drawOval(x + 4, y + 4, s - 8, s - 8);
                g2.drawOval(x + m - 2, y + m - 2, 4, 4);
                g2.drawLine(x + m, y, x + m, y + 4);
                g2.drawLine(x + m, y + s - 4, x + m, y + s);
                g2.drawLine(x, y + m, x + 4, y + m);
                g2.drawLine(x + s - 4, y + m, x + s, y + m);
                break;
                
            case TRANSAKSI:
                // Draw a shopping cart
                g2.drawLine(x + 1, y + 3, x + 4, y + 3); // handle
                g2.drawLine(x + 4, y + 3, x + 7, y + s - 6); // slanted back
                g2.drawLine(x + 7, y + s - 6, x + s - 2, y + s - 6); // bottom
                g2.drawLine(x + s - 2, y + s - 6, x + s, y + 5); // slanted front
                g2.drawLine(x + 4, y + 5, x + s, y + 5); // top
                g2.drawOval(x + 8, y + s - 4, 3, 3); // wheel 1
                g2.drawOval(x + s - 4, y + s - 4, 3, 3); // wheel 2
                break;
                
            case LAPORAN:
                // Draw a document
                g2.drawRect(x + 4, y + 2, s - 8, s - 4);
                g2.drawLine(x + 7, y + 6, x + s - 7, y + 6);
                g2.drawLine(x + 7, y + 10, x + s - 7, y + 10);
                g2.drawLine(x + 7, y + 14, x + s - 10, y + 14);
                break;
                
            case STORE:
                // Draw a store / shop front
                g2.drawLine(x + 2, y + s - 2, x + s - 2, y + s - 2); // base
                g2.drawRect(x + 4, y + 8, s - 8, s - 10); // building
                g2.drawLine(x + 2, y + 8, x + s - 2, y + 8); // awning bottom
                g2.drawLine(x + 4, y + 2, x + 2, y + 8); // awning left
                g2.drawLine(x + s - 4, y + 2, x + s - 2, y + 8); // awning right
                g2.drawLine(x + 4, y + 2, x + s - 4, y + 2); // awning top
                g2.drawRect(x + m - 3, y + 12, 6, 6); // door
                break;
                
            case LOGOUT:
                // Draw a power / logout symbol
                g2.drawArc(x + 4, y + 5, s - 8, s - 8, -60, 300);
                g2.drawLine(x + m, y + 2, x + m, y + 10);
                break;
        }
        
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }
}
