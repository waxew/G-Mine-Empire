package com.mineempire.game.gameplay;
/** مدل مستقل اقتصاد؛ بدون وابستگی به اندروید. */
public final class Mine {
 public long coins=0,last,boostUntil=0,ore=0,processed=0;
 public int level=1,workers=0,zone=0,gems=5,transport=1,plant=1;
 public boolean fa=true;
 public boolean manager=false;
 public long totalSold=0;
 public int claimedGoals=0;
 private static final int[] RATES={1,3,8},PRICES={0,250,1500};
 public Mine(long now){last=now;}
 public long rate(){return (long)workers*level*RATES[zone];}
 public long miningYield(long now){return 5L*level*RATES[zone]*(now<boostUntil?2:1);}
 public long upgradeCost(){return (long)Math.ceil(40*Math.pow(1.55,level-1));}
 public long workerCost(){return (long)Math.ceil(60*Math.pow(1.55,workers));}
 public long nextCost(){return zone<2?PRICES[zone+1]:0;}
 public long transportCost(){return 100L*transport*transport;}
 public long plantCost(){return 120L*plant*plant;}
 /** سقف تولید آفلاین و محدودیت ظرفیت، مستقل از نرخ فریم. */
 public void tick(long now){
 if(now<last){last=now;boostUntil=0;return;}
 long start=Math.max(last,now-28800000L), seconds=(now-start)/1000;
 if(seconds==0)return;
 long boosted=Math.max(0,Math.min(seconds,(boostUntil-start)/1000));
 ore=Math.min(1000000,ore+rate()*(seconds+boosted));
 long moved=Math.min(manager?Long.MAX_VALUE:1000000-processed,Math.min(ore,Math.min(transport*10L,plant*10L)*seconds));
 ore-=moved;processed=manager?processed+moved:Math.min(1000000,processed+moved);
 last=start+seconds*1000;
 if(manager){coins+=processed;totalSold+=processed;processed=0;}
 }
 public void dig(long now){tick(now);ore=Math.min(1000000,ore+miningYield(now));}
 public void sell(long now){tick(now);coins+=processed;totalSold+=processed;processed=0;}
 public void upgrade(long now){tick(now);if(level<30&&coins>=upgradeCost()){coins-=upgradeCost();level++;}}
 public void hire(long now){tick(now);if(workers<20&&coins>=workerCost()){coins-=workerCost();workers++;}}
 public void unlock(long now){tick(now);if(zone<2&&coins>=nextCost()){coins-=nextCost();zone++;gems+=5;}}
 public void boost(long now){tick(now);if(gems>=5&&now>=boostUntil){gems-=5;boostUntil=now+60000;}}
 public void upgradeTransport(long now){tick(now);if(transport<30&&coins>=transportCost()){coins-=transportCost();transport++;}}
 public void upgradePlant(long now){tick(now);if(plant<30&&coins>=plantCost()){coins-=plantCost();plant++;}}
}
