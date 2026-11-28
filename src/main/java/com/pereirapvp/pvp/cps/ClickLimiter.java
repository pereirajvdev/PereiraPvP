package com.pereirapvp.pvp.cps;

import java.util.ArrayDeque;
import java.util.function.LongSupplier;

/**
 * Click-rate limiter and CPS counter for one mouse button.
 *
 * <p>The minimum gap between two accepted clicks is {@code ceil(1s / maxCps)}, so no one-second window can
 * hold more than {@code maxCps} clicks. Pure JDK with an injectable clock, so it can be tested directly.
 */
public final class ClickLimiter {

    private static final long SECOND_NANOS = 1_000_000_000L;

    private final LongSupplier nanoClock;
    private final ArrayDeque<Long> recentClicks = new ArrayDeque<>();
    private long nextAllowedNanos = Long.MIN_VALUE;

    public ClickLimiter() {
        this(System::nanoTime);
    }

    public ClickLimiter(LongSupplier nanoClock) {
        this.nanoClock = nanoClock;
    }

    /** Minimum gap between clicks, in nanoseconds, for the given limit (rounded up). */
    public static long minIntervalNanos(int maxCps) {
        int cps = Math.max(1, maxCps);
        return (SECOND_NANOS + cps - 1) / cps;
    }

    public boolean canClick() {
        return nextAllowedNanos == Long.MIN_VALUE || nanoClock.getAsLong() - nextAllowedNanos >= 0;
    }

    /** Records a click. Pass {@code maxCps <= 0} when the limiter is disabled (the gap is not enforced). */
    public void registerClick(int maxCps) {
        long now = nanoClock.getAsLong();
        recentClicks.addLast(now);
        nextAllowedNanos = maxCps > 0 ? now + minIntervalNanos(maxCps) : Long.MIN_VALUE;
    }

    /** Clicks registered in the last second. */
    public int clicksPerSecond() {
        long now = nanoClock.getAsLong();
        while (!recentClicks.isEmpty() && now - recentClicks.peekFirst() >= SECOND_NANOS) {
            recentClicks.removeFirst();
        }
        return recentClicks.size();
    }

    public void reset() {
        recentClicks.clear();
        nextAllowedNanos = Long.MIN_VALUE;
    }
}
