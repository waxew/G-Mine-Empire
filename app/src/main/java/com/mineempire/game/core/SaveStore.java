package com.mineempire.game.core;
import android.content.SharedPreferences;
import com.mineempire.game.gameplay.Mine;
/** ذخیره سازگار با نسخه قبلی؛ فیلدهای جدید مقدار پیش فرض دارند. */
public final class SaveStore {
 private final SharedPreferences p;
 public SaveStore(SharedPreferences p){this.p=p;}
 private int bounded(String k,int d,int min,int max){return Math.max(min,Math.min(max,p.getInt(k,d)));}
 public Mine load(long now){Mine m=new Mine(p.getLong("last",now));m.coins=Math.max(0,p.getLong("coins",0));m.level=bounded("level",1,1,30);m.workers=bounded("workers",0,0,20);m.zone=bounded("zone",0,0,Mine.lastZone());m.drill=bounded("drill",1,1,Mine.MAX_DRILL);m.gems=Math.max(0,p.getInt("gems",5));m.boostUntil=p.getLong("boost",0);m.fa=p.getBoolean("fa",true);m.ore=Math.max(0,Math.min(1000000,p.getLong("ore",0)));m.processed=Math.max(0,Math.min(1000000,p.getLong("processed",0)));m.transport=bounded("transport",1,1,30);m.plant=bounded("plant",1,1,30);m.totalSold=Math.max(0,p.getLong("totalSold",0));m.claimedGoals=p.getInt("claimedGoals",0)&63;m.manager=p.getBoolean("manager",false);m.dailyDay=p.getLong("dailyDay",Long.MIN_VALUE);m.dailyStart=Math.max(0,p.getLong("dailyStart",m.totalSold));m.dailyClaimed=p.getBoolean("dailyClaimed",false);m.extractionManager=p.getBoolean("extractionManager",false);m.logisticsManager=p.getBoolean("logisticsManager",false);m.loginDay=p.getLong("loginDay",Long.MIN_VALUE);m.tick(now);return m;}
 public void save(Mine m){p.edit().putLong("coins",m.coins).putLong("last",m.last).putInt("level",m.level).putInt("workers",m.workers).putInt("zone",m.zone).putInt("drill",m.drill).putInt("gems",m.gems).putLong("boost",m.boostUntil).putBoolean("fa",m.fa).putLong("ore",m.ore).putLong("processed",m.processed).putInt("transport",m.transport).putInt("plant",m.plant).putLong("totalSold",m.totalSold).putInt("claimedGoals",m.claimedGoals).putBoolean("manager",m.manager).putLong("dailyDay",m.dailyDay).putLong("dailyStart",m.dailyStart).putBoolean("dailyClaimed",m.dailyClaimed).putBoolean("extractionManager",m.extractionManager).putBoolean("logisticsManager",m.logisticsManager).putLong("loginDay",m.loginDay).apply();}
}
