package net.scratch221171.simpletoolbelt.client.keymap;

/** 画面を開くと、切り替え式のキーもオフになる。オンだったかどうかはバニラが覚えている */
public interface ScreenReleasedToggle {
    boolean simpletoolbelt$wasOnBeforeScreen();
}
