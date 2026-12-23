# Keystroke HUD

IntelliJ IDEA で 2 段階のショートカットの 1 打目を押すと、次に押せるキーを半透明のパネルで出すプラグイン。
表示する内容は、使用中の Keymap から自動で拾う。

## ビルド

IDE に付属の Java だけでビルドする (Gradle は不要)。

```sh
./build.sh
```

IDE の場所が `~/Applications/IntelliJ IDEA.app` でなければ、`IDEA_APP` で指定する。

## インストール

`Settings` → `Plugins` → ⚙ → `Install Plugin from Disk...` で `dist/keystroke-hud.zip` を選ぶ。

## 調整

`src/hud/HudService.java` の `OPACITY` (濃さ) と `CORNER_RADIUS` (角の丸み)。

## 対応バージョン

2026.3 系のみ。IDE の内部 API を使っているので、上げるときは `plugin.xml` の `since-build` / `until-build` を直して動作を確かめる。
