package com.mineempire.game.gameplay;
/** طبقه مستقل؛ تولید بر اساس چرخه واقعی و ظرفیت انبار، بدون وابستگی به نمایش. */
public final class MiningFloor {
 public static final int MAX_LEVEL=30, MAX_WORKERS=20;
 public static final long STORAGE=1000000L;
 private int level=1,workers=1;
 private long stock=0,elapsed=0;
 public long elapsed(){return elapsed;}
 /** بازیابی محدودشده از ذخیره محلی. */
 public static MiningFloor restore(int level,int workers,long stock,long elapsed){
  MiningFloor f=new MiningFloor();f.level=Math.max(1,Math.min(MAX_LEVEL,level));f.workers=Math.max(1,Math.min(MAX_WORKERS,workers));f.stock=Math.max(0,Math.min(STORAGE,stock));f.elapsed=Math.max(0,Math.min(f.cycleMillis()-1,elapsed));return f;
 }
 public int level(){return level;}
 public int workers(){return workers;}
 public long stock(){return stock;}
 public long cycleMillis(){return Math.max(1500,5000-120L*(level-1));}
 public long payload(){return 10L+2L*(level-1);}
 public long upgradeCost(){return 40L*level*level;}
 public long hireCost(){return 60L*workers*workers;}
 public boolean upgrade(long budget){if(level>=MAX_LEVEL||budget<upgradeCost())return false;long old=cycleMillis();level++;elapsed=elapsed*cycleMillis()/old;return true;}
 public boolean hire(long budget){if(workers>=MAX_WORKERS||budget<hireCost())return false;workers++;return true;}
 /** هزینه باید توسط کیف پول مالک، در همان تراکنش کسر شود. */
 public void advance(long millis){
  if(millis<=0)return;
  long duration=cycleMillis();
  long cycles=millis/duration;
  elapsed+=millis%duration;
  cycles+=elapsed/duration;elapsed%=duration;
  long batch=payload()*workers;
  stock+=Math.min(cycles,(STORAGE-stock)/batch)*batch;
 }
 public long collect(long capacity){long amount=Math.min(stock,Math.max(0,capacity));stock-=amount;return amount;}
}
