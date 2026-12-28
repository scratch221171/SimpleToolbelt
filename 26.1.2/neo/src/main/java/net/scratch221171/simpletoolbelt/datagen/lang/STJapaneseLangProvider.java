package net.scratch221171.simpletoolbelt.datagen.lang;

import net.minecraft.data.PackOutput;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.STKeyMappings;
import net.scratch221171.simpletoolbelt.common.registry.STItems;

public class STJapaneseLangProvider extends STLangProvider {

    public STJapaneseLangProvider(PackOutput output) {
        super(output, "ja_jp");
    }

    @Override
    protected void addTranslations() {
        add(Const.LangKey.MOD_MENU, "シンプルなツールベルトを追加します。");

        // アイテム
        addItem(STItems.TOOLBELT, "ツールベルト");
        addItem(STItems.NETHERITE_TOOLBELT, "ネザライトのツールベルト");
        add(Const.LangKey.Item.INITIALIZING_UUID, "初期化中...");
        add(Const.LangKey.Item.SHIFT_FOR_MORE_INFO, "[%s]を押してさらに表示");
        add(Const.LangKey.Item.TOOLBELT_HINT, "手に持って使用するか、GUI内で右クリックしてメニューを開きます。");
        add(Const.LangKey.Item.INSERT_HINT, "カーソルでアイテムを持って右クリックすると、中に入ります。");
        add(Const.LangKey.Item.EXTRA_PAGE, "追加ページ: %s");
        add(Const.LangKey.Item.ENERGY, "エネルギー: %s / %s FE");
        add(Const.LangKey.Item.FORCED_HOTBAR_SLOT, "固定スロット: %s");
        add(Const.LangKey.Item.SCROLL_ACCESS, "HUDへのスクロール: %s");
        add(Const.LangKey.Item.SCROLL_ACCESS_NEEDS_HOTKEY, "ベルト画面の「ホットキー」ボタンで割り当てると、HUDに表示されます");
        add(Const.LangKey.Item.ALREADY_TAKEN_OUT, "取り出し済みの道具を選んだ時: %s");
        add(Const.LangKey.Item.ALREADY_TAKEN_OUT_DO_NOTHING, "何もしない");
        add(Const.LangKey.Item.ALREADY_TAKEN_OUT_STOW, "しまう");
        add(Const.LangKey.Item.ALREADY_TAKEN_OUT_EQUIP, "手に持つ");
        add(Const.LangKey.Item.RETURN_TO_PREVIOUS, "直前の持ち物に戻る: %s");
        add(Const.LangKey.Item.KEY_UNASSIGNED, "未割り当て");
        add(Const.LangKey.Item.TOGGLE_AUTO_SWITCH, "自動切り替え: %s");
        add(Const.LangKey.Item.INVENTORY_FULL, "インベントリがいっぱいです！");
        add(Const.LangKey.Item.AUTO_SWITCH_FAILED, "自動持ち替え失敗：%s");
        addItem(STItems.MENU_OPENER, "メニューオープナー");
        add(Const.LangKey.Item.MENU_OPENER_HINT, "作業台など、メニューを持つブロックを入れられます。");
        add(Const.LangKey.Item.EMPTY, "空っぽ");
        add(Const.LangKey.Item.CONTAINS, "内容物：%s");

        // エンチャント
        add(Const.LangKey.Enchantment.HANDY, "手際");

        // スクリーン
        add(Const.LangKey.Screen.TOOLBELT_SCREEN_TITLE, "ツールベルト");
        add(Const.LangKey.Screen.RADIAL_MENU_SCREEN_TITLE, "ラジアルメニュー");
        add(Const.LangKey.Screen.RADIAL_MENU_TOOLTIP_STOW, "これをしまう");
        add(Const.LangKey.Screen.RADIAL_MENU_TOOLTIP_STOW_ALL, "全てしまう");
        add(Const.LangKey.Screen.RADIAL_MENU_RELEASE_TO_SELECT, "離して選択");
        add(Const.LangKey.Screen.RADIAL_MENU_PLACE_IN_OFFHAND, "%s: オフハンド");
        add(Const.LangKey.Screen.RADIAL_MENU_PLACE_IN_HOTBAR, "1-9: ホットバー");
        add(Const.LangKey.Screen.RADIAL_MENU_PAGE_INDEX, "ページ %s / %s");
        add(Const.LangKey.Screen.HUD_NO_HOTKEYS, "ホットキー未設定");
        add(Const.LangKey.Screen.KEYMAP_OPEN, "ホットキー");
        add(Const.LangKey.Screen.KEYMAP_TITLE, "ホットキーの割り当て");
        add(Const.LangKey.Screen.KEYMAP_ASSIGN, "左クリック: 割り当て");
        add(Const.LangKey.Screen.KEYMAP_CLEAR, "右クリック: 解除");
        add(Const.LangKey.Screen.KEYMAP_PRESS_KEY, "キーを押してください");

        // コマンド
        add(Const.LangKey.Command.NOT_FOUND, "ベルトが見つかりません");
        add(Const.LangKey.Command.PRINT_ALL, "以下のUUIDが保存されています: %s");
        add(Const.LangKey.Command.RESTORED, "以下のUUIDのベルトを復元しました: %s");

        // キー
        add(STKeyMappings.CATEGORY.id().toLanguageKey("key.category"), "Simple Toolbelt");
        add(Const.LangKey.Key.RADIAL_MENU, "ラジアルメニューを開く");
        add(Const.LangKey.Key.RETURN_TO_PREVIOUS, "直前の持ち物に戻る");
        add(Const.LangKey.Key.TOGGLE_AUTO_SWITCH, "ツールの自動切り替え");
    }
}
