package dev.raul.oskar.learning.java.awt;

import java.awt.Font;
import java.awt.Graphics;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.util.List;

/** Un recibo que se imprime. Es pintar otra vez: el sistema pide cada página y puede pedir la misma varias veces. */
public record Receipt(List<String> lines) implements Printable {

    private static final int LINE_HEIGHT = 16;

    public Receipt {
        lines = List.copyOf(lines);
    }

    static int linesPerPage(PageFormat format) {
        return Math.max(1, (int) (format.getImageableHeight() / LINE_HEIGHT));
    }

    @Override
    public int print(Graphics graphics, PageFormat format, int page) {
        int perPage = linesPerPage(format);
        int from = page * perPage;
        if (from >= lines.size()) {
            return NO_SUCH_PAGE; // así sabe que terminó
        }
        graphics.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        int y = (int) format.getImageableY() + LINE_HEIGHT - 4; // los márgenes los pone el formato
        for (String line : lines.subList(from, Math.min(from + perPage, lines.size()))) {
            graphics.drawString(line, (int) format.getImageableX(), y);
            y += LINE_HEIGHT;
        }
        return PAGE_EXISTS;
    }
}
