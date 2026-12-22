package com.mineempire.game.gameplay;
/** اهداف دائمی با شناسه ثابت؛ پاداش فقط یک بار قابل دریافت است. */
public final class Goals {
 private Goals(){}
 public static final int COUNT=10;
 public static final String[] EN={"First sale","Hire 3 workers","Reach level 5","Discover silver","Sell 5,000 units","Discover gold","Discover platinum","Discover diamond","Sell 100,000 units","Max drill"};
 public static final String[] FA={"اولین فروش","استخدام ۳ کارگر","رسیدن به سطح ۵","کشف نقره","فروش ۵۰۰۰ واحد","کشف طلا","کشف پلاتین","کشف الماس","فروش ۱۰۰ هزار واحد","دریل سطح نهایی"};
 private static final long[] TARGET={1,3,5,1,5000,2,3,4,100000,10};
 private static final int[] REWARD={1,2,3,3,5,5,8,12,10,5};
 public static long progress(Mine m,int id){switch(id){case 0:case 4:case 8:return m.totalSold;case 1:return m.workers;case 2:return m.level;case 3:case 5:case 6:case 7:return m.zone;case 9:return m.drill;default:throw new IllegalArgumentException("goal");}}
 public static long target(int id){return TARGET[id];}
 public static int reward(int id){return REWARD[id];}
 public static boolean claimed(Mine m,int id){return (m.claimedGoals&(1<<id))!=0;}
 public static boolean eligible(Mine m,int id){return !claimed(m,id)&&progress(m,id)>=target(id);}
 public static boolean claim(Mine m,int id){if(!eligible(m,id))return false;m.claimedGoals|=1<<id;m.gems+=reward(id);return true;}
}
