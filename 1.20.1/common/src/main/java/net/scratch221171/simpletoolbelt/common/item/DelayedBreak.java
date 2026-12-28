package net.scratch221171.simpletoolbelt.common.item;

/**
 * クライアントでは壊し終えたブロックを、サーバーがまだ壊している途中かどうか。サーバーの処理が遅れると起こる。
 * mixinがServerPlayerGameModeに実装する。
 */
public interface DelayedBreak {
    boolean simpletoolbelt$isBreakDelayed();
}
