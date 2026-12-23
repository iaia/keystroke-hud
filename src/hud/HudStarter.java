package hud;

import com.intellij.ide.AppLifecycleListener;
import com.intellij.ide.plugins.DynamicPluginListener;
import com.intellij.ide.plugins.IdeaPluginDescriptor;
import com.intellij.openapi.application.ApplicationManager;
import java.util.List;

public final class HudStarter {
  private static void start() {
    ApplicationManager.getApplication().getService(HudService.class).start();
  }

  public static final class OnStart implements AppLifecycleListener {
    @Override public void appFrameCreated(List<String> commandLineArgs) { start(); }
  }

  /** 再起動なしで入れたとき用。 */
  public static final class OnLoad implements DynamicPluginListener {
    @Override public void pluginLoaded(IdeaPluginDescriptor descriptor) {
      if ("local.keystroke-hud".equals(descriptor.getPluginId().getIdString())) start();
    }
  }
}
