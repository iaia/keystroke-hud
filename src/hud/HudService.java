package hud;

import com.intellij.ide.IdeEventQueue;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.actionSystem.ActionManager;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.KeyboardShortcut;
import com.intellij.openapi.actionSystem.Shortcut;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.keymap.Keymap;
import com.intellij.openapi.keymap.KeymapManager;
import com.intellij.openapi.keymap.KeymapUtil;
import com.intellij.ui.WindowRoundedCornersManager;
import java.awt.AWTEvent;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.JWindow;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

@Service(Service.Level.APP)
public final class HudService implements Disposable {
  private static final float OPACITY = 0.72f;
  private static final Float CORNER_RADIUS = 28f;

  private boolean started;
  private JWindow window;
  // 2 打目待ちは時間切れでも終わり、その通知は無いので、表示中だけ状態を見に行く
  private final Timer watcher = new Timer(50, e -> { if (!isWaiting()) hide(); });

  void start() {
    if (started) return;
    started = true;
    IdeEventQueue.getInstance().addPreprocessor((IdeEventQueue.EventDispatcher) this::observe, this);
  }

  private boolean observe(AWTEvent event) {
    if (event instanceof KeyEvent key && key.getID() == KeyEvent.KEY_PRESSED && !isModifier(key.getKeyCode())) {
      KeyStroke stroke = KeyStroke.getKeyStrokeForEvent(key);
      // IDE がこのキーを処理した後の状態を見る
      SwingUtilities.invokeLater(() -> { if (isWaiting()) show(stroke); else hide(); });
    }
    return false;
  }

  private static boolean isModifier(int code) {
    return code == KeyEvent.VK_META || code == KeyEvent.VK_CONTROL || code == KeyEvent.VK_ALT || code == KeyEvent.VK_SHIFT;
  }

  private static boolean isWaiting() {
    return IdeEventQueue.getInstance().getKeyEventDispatcher().isWaitingForSecondKeyStroke();
  }

  private static List<HudPanel.Row> rowsFor(KeyStroke first) {
    Keymap keymap = KeymapManager.getInstance().getActiveKeymap();
    ActionManager actions = ActionManager.getInstance();
    List<HudPanel.Row> rows = new ArrayList<>();
    for (String id : keymap.getActionIdList()) {
      for (Shortcut shortcut : keymap.getShortcuts(id)) {
        if (!(shortcut instanceof KeyboardShortcut k) || k.getSecondKeyStroke() == null || !k.getFirstKeyStroke().equals(first)) continue;
        AnAction action = actions.getAction(id);
        if (action == null) continue;
        String text = action.getTemplatePresentation().getText();
        rows.add(new HudPanel.Row(KeymapUtil.getKeystrokeText(k.getSecondKeyStroke()), text == null || text.isBlank() ? id : text));
      }
    }
    rows.sort(Comparator.comparing(HudPanel.Row::key).thenComparing(HudPanel.Row::text));
    return rows;
  }

  private void show(KeyStroke first) {
    hide();
    List<HudPanel.Row> rows = rowsFor(first);
    Window owner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
    if (rows.isEmpty() || owner == null) return;
    window = new JWindow(owner);
    window.setFocusableWindowState(false);
    window.setContentPane(new HudPanel(KeymapUtil.getKeystrokeText(first), rows));
    window.pack();
    // 背景色のアルファ値では IDE の中で透けないので、ウィンドウごと薄くする
    window.setOpacity(OPACITY);
    roundCorners(window);
    Rectangle b = owner.getBounds();
    window.setLocation(b.x + (b.width - window.getWidth()) / 2, b.y + (b.height - window.getHeight()) / 2);
    window.setVisible(true);
    roundCorners(window);
    watcher.start();
  }

  private static void roundCorners(JWindow w) {
    if (WindowRoundedCornersManager.isAvailable()) {
      WindowRoundedCornersManager.setRoundedCorners(w, CORNER_RADIUS);
    } else {
      w.setShape(new RoundRectangle2D.Float(0, 0, w.getWidth(), w.getHeight(), CORNER_RADIUS * 2, CORNER_RADIUS * 2));
    }
  }

  private void hide() {
    watcher.stop();
    if (window != null) {
      window.dispose();
      window = null;
    }
  }

  @Override public void dispose() { hide(); }
}
