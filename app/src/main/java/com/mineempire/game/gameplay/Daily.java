package com.mineempire.game.gameplay;
/** ماموریت روزانه با مرز روز UTC. */
public final class Daily {
 private Daily(){}
 public static final long TARGET=100;
 public static final int REWARD=2;
 public static void refresh(Mine m,long now){long day=Math.floorDiv(now,86400000L);if(day>m.dailyDay){m.dailyDay=day;m.dailyStart=m.totalSold;m.dailyClaimed=false;}}
 public static long progress(Mine m){return Math.max(0,m.totalSold-m.dailyStart);}
 public static boolean claim(Mine m,long now){refresh(m,now);if(m.dailyClaimed||progress(m)<TARGET)return false;m.dailyClaimed=true;m.gems+=REWARD;return true;}
}
