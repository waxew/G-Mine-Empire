package com.mineempire.game.ads;

/** تنظیمات مرکزی تبلیغات؛ تا اتصال و آزمون SDK غیرفعال است. */
public final class AdPolicy {
    private AdPolicy() {}
    public static final boolean ADS_ENABLED = false;
    public static final boolean INTERSTITIAL_ENABLED = true;
    public static final boolean REWARDED_ENABLED = true;
    public static final String REWARDED_ZONE = "6b2ae2eac3e91a3aecf09f47";
    public static final String INTERSTITIAL_ZONE = "6b2ae3204008d92cd0c29c89";
    public static final long INTERSTITIAL_COOLDOWN_MS = 30L * 60 * 1000;
    public static final int INTERSTITIAL_DAILY_LIMIT = 5;
    public static final int REWARDED_DAILY_LIMIT = 15;

    public static boolean canShowInterstitial(boolean vip, boolean firstLaunch,
            boolean shownThisSession, int dailyCount, long now, long lastShown) {
        return ADS_ENABLED && eligibleInterstitial(vip, firstLaunch, shownThisSession, dailyCount, now, lastShown);
    }

    /** قواعد مستقل از SDK برای آزمون و کنترل نمایش. */
    public static boolean eligibleInterstitial(boolean vip, boolean firstLaunch,
            boolean shownThisSession, int dailyCount, long now, long lastShown) {
        return INTERSTITIAL_ENABLED && !vip && !firstLaunch
                && !shownThisSession && dailyCount >= 0
                && dailyCount < INTERSTITIAL_DAILY_LIMIT
                && now >= 0 && lastShown >= 0 && now >= lastShown
                && (lastShown == 0 || now - lastShown >= INTERSTITIAL_COOLDOWN_MS);
    }

    public static boolean canRequestReward(int dailyCount) {
        return ADS_ENABLED && eligibleReward(dailyCount);
    }

    public static boolean eligibleReward(int dailyCount) {
        return REWARDED_ENABLED && dailyCount >= 0
                && dailyCount < REWARDED_DAILY_LIMIT;
    }
}
