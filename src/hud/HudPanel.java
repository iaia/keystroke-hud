package hud;

import java.awt.*;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.UIManager;

final class HudPanel extends JPanel {
  record Row(String key, String text) {}

  private static final int PAD = 28, GAP = 20, LINE = 34, HEADER = 56, MAX_ROWS = 12;
  private final String first;
  private final List<Row> rows;
  private final Font big, normal, bold;
  private final int keyWidth;

  HudPanel(String first, List<Row> all) {
    this.first = first;
    rows = all.size() <= MAX_ROWS ? all : all.subList(0, MAX_ROWS);
    Font base = UIManager.getFont("Label.font");
    if (base == null) base = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    big = base.deriveFont(Font.BOLD, 30f);
    normal = base.deriveFont(Font.PLAIN, 18f);
    bold = base.deriveFont(Font.BOLD, 18f);
    setOpaque(true);
    int kw = 0, tw = 0;
    for (Row r : rows) {
      kw = Math.max(kw, getFontMetrics(bold).stringWidth(r.key()));
      tw = Math.max(tw, getFontMetrics(normal).stringWidth(r.text()));
    }
    keyWidth = kw;
    setPreferredSize(new Dimension(Math.max(PAD * 2 + kw + GAP + tw, 260), PAD * 2 + HEADER + LINE * rows.size() - 10));
  }

  @Override protected void paintComponent(Graphics graphics) {
    Graphics2D g = (Graphics2D) graphics.create();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    g.setColor(new Color(20, 20, 22));
    g.fillRect(0, 0, getWidth(), getHeight());
    g.setColor(Color.WHITE);
    g.setFont(big);
    g.drawString(first, (getWidth() - g.getFontMetrics().stringWidth(first)) / 2, PAD + g.getFontMetrics().getAscent() - 4);
    int y = PAD + HEADER;
    for (Row r : rows) {
      g.setFont(bold);
      g.setColor(Color.WHITE);
      g.drawString(r.key(), PAD, y + 18);
      g.setFont(normal);
      g.drawString(r.text(), PAD + keyWidth + GAP, y + 18);
      y += LINE;
    }
    g.dispose();
  }
}
