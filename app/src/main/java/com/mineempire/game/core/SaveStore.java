package com.mineempire.game.core;
import android.content.SharedPreferences;
import com.mineempire.game.gameplay.Mine;
/** ذخیره سازگار با نسخه قبلی؛ فیلدهای جدید مقدار پیش فرض دارند. */
public final class SaveStore {
 private final SharedPreferences p;
 public SaveStore(SharedPreferences p){this.p=p;}
 private int bounded(String k,int d,int min,int max){return Math.max(min,Math.min(max,p.getInt(k,d)));}
 public Mine load(long now){Mine m=new Mine(p.getLong("last",now));m.coins=Math.max(0,p.getLong("coins",0));m.level=bounded("level",1,1,30);m.workers=bounded("workers",0,0,20);m.zone=bounded("zone",0,0,Mine.lastZone());m.drill=bounded("drill",1,1,Mine.MAX_DRILL);m.gems=Math.max(0,p.getInt("gems",5));m.boostUntil=p.getLong("boost",0);m.fa=p.getBoolean("fa",true);m.ore=Math.max(0,Math.min(1000000,p.getLong("ore",0)));m.processed=Math.max(0,Math.min(1000000,p.getLong("processed",0)));m.transport=bounded("transport",1,1,30);m.plant=bounded("plant",1,1,30);m.totalSold=Math.max(0,p.getLong("totalSold",0));m.claimedGoals=p.getInt("claimedGoals",0)&1023;m.manager=p.getBoolean("manager",false);m.dailyDay=p.getLong("dailyDay",Long.MIN_VALUE);m.dailyStart=Math.max(0,p.getLong("dailyStart",m.totalSold));m.dailyClaimed=p.getBoolean("dailyClaimed",false);m.extractionManager=p.getBoolean("extractionManager",false);m.logisticsManager=p.getBoolean("logisticsManager",false);m.loginDay=p.getLong("loginDay",Long.MIN_VALUE);m.elevators=bounded("elevators",1,1,2);m.rightWorkers=bounded("rightWorkers",1,1,20);m.rightLevel=bounded("rightLevel",1,1,30);m.rightHalfCarry=bounded("rightHalfCarry",0,0,1);m.rightOre=Math.max(0,Math.min(1000000,p.getLong("rightOre",0)));m.rightShaft=Math.max(0,Math.min(1000000,p.getLong("rightShaft",0)));m.shaft=Math.max(0,Math.min(1000000,p.getLong("shaft",0)));m.transit=Math.max(0,Math.min(1000000,p.getLong("transit",0)));m.processingManager=p.getBoolean("processingManager",false);m.desertUnlocked=p.getBoolean("desertUnlocked",false);m.desertWater=bounded("desertWater",10,0,10);m.desertDepth=bounded("desertDepth",0,0,Integer.MAX_VALUE);m.rubies=bounded("rubies",0,0,Integer.MAX_VALUE);m.topaz=bounded("topaz",0,0,Integer.MAX_VALUE);m.emeralds=bounded("emeralds",0,0,Integer.MAX_VALUE);m.eventDay=p.getLong("eventDay",Long.MIN_VALUE);m.eventProgress=bounded("eventProgress",0,0,m.eventTarget());m.eventClaimed=p.getBoolean("eventClaimed",false);m.discoveries=bounded("discoveries",0,0,Integer.MAX_VALUE);m.explorationSteps=bounded("explorationSteps",0,0,20);m.crystals=bounded("crystals",0,0,Integer.MAX_VALUE);m.relics=bounded("relics",0,0,Integer.MAX_VALUE);m.craftedTools=bounded("craftedTools",0,0,5);m.selectCharacter(p.getInt("character",0));for(int i=0;i<bounded("extraFloorCount",0,0,9);i++){String k="floor_"+i+"_";m.restoreFloor(i,bounded(k+"level",1,1,30),bounded(k+"workers",1,1,20),p.getLong(k+"stock",0),p.getLong(k+"elapsed",0));}m.tick(now);return m;}
 private SharedPreferences.Editor snapshot(Mine m){SharedPreferences.Editor e=p.edit().putLong("coins",m.coins).putLong("last",m.last).putInt("level",m.level).putInt("workers",m.workers).putInt("zone",m.zone).putInt("character",m.character).putBoolean("desertUnlocked",m.desertUnlocked).putInt("desertWater",m.desertWater).putInt("desertDepth",m.desertDepth).putInt("rubies",m.rubies).putInt("topaz",m.topaz).putInt("emeralds",m.emeralds).putLong("eventDay",m.eventDay).putInt("eventProgress",m.eventProgress).putBoolean("eventClaimed",m.eventClaimed).putInt("discoveries",m.discoveries).putInt("explorationSteps",m.explorationSteps).putInt("crystals",m.crystals).putInt("relics",m.relics).putInt("craftedTools",m.craftedTools).putInt("drill",m.drill).putInt("gems",m.gems).putLong("boost",m.boostUntil).putBoolean("fa",m.fa).putLong("ore",m.ore).putLong("processed",m.processed).putInt("transport",m.transport).putInt("plant",m.plant).putLong("totalSold",m.totalSold).putInt("claimedGoals",m.claimedGoals).putBoolean("manager",m.manager).putLong("dailyDay",m.dailyDay).putLong("dailyStart",m.dailyStart).putBoolean("dailyClaimed",m.dailyClaimed).putBoolean("extractionManager",m.extractionManager).putBoolean("logisticsManager",m.logisticsManager).putLong("loginDay",m.loginDay).putInt("elevators",m.elevators).putInt("rightWorkers",m.rightWorkers).putInt("rightLevel",m.rightLevel).putInt("rightHalfCarry",m.rightHalfCarry).putLong("rightOre",m.rightOre).putLong("rightShaft",m.rightShaft).putLong("shaft",m.shaft).putLong("transit",m.transit).putBoolean("processingManager",m.processingManager);
 e.putInt("extraFloorCount",m.extraFloorCount());
 for(int i=0;i<m.extraFloorCount();i++){com.mineempire.game.gameplay.MiningFloor f=m.extraFloor(i);String k="floor_"+i+"_";e.putInt(k+"level",f.level()).putInt(k+"workers",f.workers()).putLong(k+"stock",f.stock()).putLong(k+"elapsed",f.elapsed());}
 return e;}
 public void save(Mine m){snapshot(m).apply();}
 public enum GrantResult { GRANTED, ALREADY_GRANTED, REJECTED, STORAGE_FAILED }
 /** فقط پس از اعتبارسنجی مستقل خرید و روی رشته اصلی فراخوانی شود. */
 public GrantResult grantVerifiedPurchase(Mine m,String token,String sku){
  int amount=com.mineempire.game.payments.BazaarCatalog.gemsFor(sku);
  if(token==null||token.trim().isEmpty()||token.length()>4096||amount<=0)return GrantResult.REJECTED;
  String key;
  try{
   byte[] digest=java.security.MessageDigest.getInstance("SHA-256").digest(token.getBytes(java.nio.charset.StandardCharsets.UTF_8));
   StringBuilder hex=new StringBuilder("purchase_");
   for(byte b:digest)hex.append(String.format(java.util.Locale.ROOT,"%02x",b&255));
   key=hex.toString();
  }catch(java.security.NoSuchAlgorithmException e){return GrantResult.REJECTED;}
  String prior=p.getString(key,null);
  if(prior!=null)return prior.equals(sku)?GrantResult.ALREADY_GRANTED:GrantResult.REJECTED;
  if(m.gems>Integer.MAX_VALUE-amount)return GrantResult.REJECTED;
  int old=m.gems;m.gems+=amount;
  if(snapshot(m).putString(key,sku).commit())return GrantResult.GRANTED;
  m.gems=old;
  // SharedPreferences can update memory even on failed disk write; remove the uncommitted marker.
  p.edit().putInt("gems",old).remove(key).commit();
  return GrantResult.STORAGE_FAILED;
 }
}
