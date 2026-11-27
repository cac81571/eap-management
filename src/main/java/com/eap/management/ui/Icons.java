package com.eap.management.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.swing.AbstractButton;
import javax.swing.Icon;
import javax.swing.JMenuItem;
import javax.swing.UIManager;

import com.formdev.flatlaf.extras.FlatSVGIcon;

final class Icons {
    private static final int SIZE = 16;
    private static final Map<String, FlatSVGIcon> CACHE = new ConcurrentHashMap<>();
    private static final List<Image> APP = List.of(
            appMark(16),
            appMark(32),
            appMark(48),
            appMark(64));

    private Icons() {
    }

    static List<Image> appIcons() {
        return APP;
    }

    private static BufferedImage appMark(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int arc = Math.max(3, size / 5);
        g.setColor(new Color(0x9F1239));
        g.fillRoundRect(0, 0, size, size, arc, arc);
        g.setColor(new Color(0xE11D48));
        int inset = Math.max(1, size / 16);
        g.fillRoundRect(inset, inset, size - inset * 2, size - inset * 2, Math.max(2, arc - 1), Math.max(2, arc - 1));
        g.setColor(Color.WHITE);
        int fontSize = Math.max(8, Math.round(size * 0.52f));
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, fontSize));
        FontMetrics metrics = g.getFontMetrics();
        String mark = "EM";
        int x = (size - metrics.stringWidth(mark)) / 2;
        int y = (size - metrics.getHeight()) / 2 + metrics.getAscent();
        g.drawString(mark, x, y);
        g.dispose();
        return image;
    }

    static Icon play() {
        return load("play");
    }

    static Icon bug() {
        return load("bug");
    }

    static Icon stop() {
        return load("stop");
    }

    static Icon restart() {
        return load("restart");
    }

    static Icon build() {
        return load("build");
    }

    static Icon deploy() {
        return load("deploy");
    }

    static Icon buildDeploy() {
        return load("build-deploy");
    }

    static Icon folder() {
        return load("folder");
    }

    static Icon file() {
        return load("file");
    }

    static Icon tasks() {
        return load("tasks");
    }

    static Icon open() {
        return load("open");
    }

    static Icon browser() {
        return load("browser");
    }

    static Icon settings() {
        return load("settings");
    }

    static Icon moon() {
        return load("moon");
    }

    static Icon plus() {
        return load("plus");
    }

    static Icon edit() {
        return load("edit");
    }

    static Icon trash() {
        return load("trash");
    }

    static Icon clear() {
        return load("clear");
    }

    static void apply(AbstractButton button, Icon icon) {
        if (button == null || icon == null) {
            return;
        }
        button.setIcon(icon);
        if (!(button instanceof JMenuItem)) {
            button.setIconTextGap(6);
        }
    }

    private static Icon load(String name) {
        return CACHE.computeIfAbsent(name, Icons::create);
    }

    private static FlatSVGIcon create(String name) {
        FlatSVGIcon icon = new FlatSVGIcon("icons/" + name + ".svg", SIZE, SIZE);
        icon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> {
            Color foreground = UIManager.getColor("Button.foreground");
            return foreground == null ? color : foreground;
        }));
        return icon;
    }
}
