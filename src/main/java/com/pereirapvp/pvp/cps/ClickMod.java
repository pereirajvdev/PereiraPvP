package com.pereirapvp.pvp.cps;

import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;

import com.google.common.collect.Lists;

import java.util.Queue;
import java.util.concurrent.ThreadLocalRandom;

public class ClickMod {

    private static final Queue<Long> leftClicks = Lists.newLinkedList();
    private static final Queue<Long> rightClicks = Lists.newLinkedList();

    private static long nextLeftClickTime = 0L;
    private static long nextRightClickTime = 0L;

    /* =========================
       DELAY HUMANO VARIÁVEL
       ========================= */

    public static boolean canLeftClick() {
        return System.currentTimeMillis() >= nextLeftClickTime;
    }

    public static boolean canRightClick() {
        return System.currentTimeMillis() >= nextRightClickTime;
    }

    public static void registerLeftClick() {
        long now = System.currentTimeMillis();
        nextLeftClickTime = now + generateHumanDelay();
        leftClicks.add(now + 1000L);
    }

    public static void registerRightClick() {
        long now = System.currentTimeMillis();
        nextRightClickTime = now + generateHumanDelay();
        rightClicks.add(now + 1000L);
    }

    /* =========================
       DELAY RANDOMIZADO
       ========================= */
   
    private static long generateHumanDelay() {

        int targetCps = KeystrokesConfig.loadConfig().maxCPS;

        double cps = targetCps;
        double baseDelay;

        if (cps <= 25) {
            // curva empírica principal
            baseDelay = -5.0 * cps + 130.0; // 10→80 | 20→30
        } else {
            // after 20: diminishing returns (log)
            baseDelay = 0.01;
        }

        // variação percentual (12% é bem humano)
        double variationPercent = 0.12;

        double minDelay = baseDelay * (1.0 - variationPercent);
        double maxDelay = baseDelay * (1.0 + variationPercent);

        long delay = (long) ThreadLocalRandom.current()
                .nextDouble(minDelay, maxDelay);

        // micro jitter humano (latência real)
        delay += ThreadLocalRandom.current().nextLong(-3, 4);

        return Math.max(1, delay);
    }

    /* =========================
       CPS DISPLAY
       ========================= */

    public static int getLeftCps() {
        return getClicksFromQueue(leftClicks);
    }

    public static int getRightCps() {
        return getClicksFromQueue(rightClicks);
    }

    private static int getClicksFromQueue(Queue<Long> queue) {
        long now = System.currentTimeMillis();
        while (!queue.isEmpty() && queue.peek() < now) {
            queue.remove();
        }
        return queue.size();
    }
}