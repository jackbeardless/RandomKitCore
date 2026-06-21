package com.jack.randomKitsCore.util;

public final class TimeUtil {

    private TimeUtil() {}

    public static String formatDuration(long ms) {
        if (ms <= 0) return "0s";
        long totalSeconds = ms / 1000;
        long days    = totalSeconds / 86400;
        long hours   = (totalSeconds % 86400) / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        if (days > 0)    return days + "d " + hours + "h";
        if (hours > 0)   return hours + "h " + minutes + "m";
        if (minutes > 0) return minutes + "m " + seconds + "s";
        return seconds + "s";
    }

    /** Formats a cooldown — returns "Ready" if ms <= 0. */
    public static String formatCooldown(long ms) {
        if (ms <= 0) return "Ready";
        if (ms < 1000) return "< 1s";
        return formatDuration(ms);
    }

    /** Formats as "Xm Ys" with one decimal on seconds for short durations. */
    public static String formatShort(long ms) {
        if (ms <= 0) return "0s";
        double seconds = ms / 1000.0;
        if (seconds < 60) return String.format("%.1fs", seconds);
        long mins = (long) seconds / 60;
        long secs = (long) seconds % 60;
        return mins + "m " + secs + "s";
    }

    public static long ticksToMs(long ticks) { return ticks * 50L; }
    public static long msToTicks(long ms)    { return ms / 50L; }
}
