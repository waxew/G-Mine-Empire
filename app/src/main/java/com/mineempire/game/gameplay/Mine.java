package com.mineempire.game.gameplay;
/** مدل مستقل اقتصاد؛ بدون وابستگی به اندروید. */
public final class Mine {
 public long coins=0,last,boostUntil=0,ore=0,processed=0;
 public int level=1,workers=0,zone=0,gems=5,transport=1,plant=1;
 public boolean fa=true;
 public int drill=1;
 public int character=0;
 public int discoveries=0;
 public long eventDay=Long.MIN_VALUE;
 public int eventProgress=0;
 public boolean eventClaimed=false;
 /** چالش روزانه چرخشی، بدون هزینه ورود و بدون خرید اجباری. */
 public void refreshEvent(long now){long day=Math.floorDiv(now,86400000L);if(day>eventDay){eventDay=day;eventProgress=0;eventClaimed=false;}}
 public int eventKind(){return (int)Math.floorMod(eventDay,3L);}
 public int eventTarget(){return eventKind()==0?30:eventKind()==1?3:200;}
 public void eventAdvance(int kind,long amount){if(!eventClaimed&&eventKind()==kind&&amount>0)eventProgress+=(int)Math.min(eventTarget()-eventProgress,amount);}
 public boolean claimEvent(long now){refreshEvent(now);if(eventClaimed||eventProgress<eventTarget())return false;eventClaimed=true;gems+=3;crystals+=2;return true;}
 public boolean desertUnlocked=false;
 public int desertWater=10, desertDepth=0, rubies=0, topaz=0, emeralds=0;
 public boolean unlockDesert(){if(desertUnlocked||zone<4||relics<3)return false;desertUnlocked=true;return true;}
 /** مسیرهای صحرا هزینه و پاداش متفاوت دارند؛ آب با سکه قابل تامین است. */
 public boolean desertExpedition(int route){if(!desertUnlocked||route<0||route>2)return false;int cost=route+2;if(desertWater<cost)return false;if(route==2&&desertDepth<3)return false;desertWater-=cost;desertDepth++;if(route==0)rubies++;else if(route==1)topaz+=2;else emeralds++;return true;}
 public boolean refillDesert(){if(!desertUnlocked||desertWater>=10||coins<100)return false;coins-=100;desertWater=10;return true;}
 public boolean tradeDesert(){if(!desertUnlocked||rubies<1||topaz<2||emeralds<1)return false;rubies--;topaz-=2;emeralds--;coins+=5000;return true;}
 public int explorationSteps=0, crystals=0, relics=0, craftedTools=0;
 /** پاداش قطعی اکتشاف؛ بدون خرید شانسی. */
 public void explore(){if(explorationSteps<20)explorationSteps++;}
 public boolean claimDiscovery(){return chooseDiscovery(0);}
 /** انتخاب مسیر با پاداش مشخص؛ هر اکتشاف فقط یک بار قابل دریافت است. */
 public boolean chooseDiscovery(int route){if(explorationSteps<20||route<0||route>2)return false;if(route==1&&drill<3)return false;if(route==2&&zone<2)return false;explorationSteps=0;discoveries++;eventAdvance(1,1);if(route==0){crystals++;}else if(route==1){crystals+=2;}else{relics++;}if(discoveries%5==0)relics++;return true;}
 public boolean craftTool(){if(crystals<3||craftedTools>=5)return false;crystals-=3;craftedTools++;return true;}
 public int unlockedCharacters(){return 1|(level>=3?2:0)|(drill>=3?4:0)|(zone>=2?8:0);}
 public boolean selectCharacter(int id){if(id<0||id>3||(unlockedCharacters()&(1<<id))==0)return false;character=id;return true;}
 public static final int MAX_DRILL=10;
 public boolean manager=false;
 public boolean extractionManager=false, logisticsManager=false, processingManager=false;
 public long transit=0, shaft=0;
 public int elevators=1,rightWorkers=1,rightLevel=1;
 public long rightOre=0,rightShaft=0;
 public int rightHalfCarry=0;
 /** نرخ دقیق در واحد نیم سنگ؛ باقیمانده در ذخیره بازی حفظ می شود. */
 public long rightRateTwice(){return rightUnlocked()?3L*rightWorkers*rightLevel*RATES[zone]*(extractionManager?2:1):0;}
 public static final long RIGHT_UNLOCK_COST=6250;
 public boolean rightUnlocked(){return elevators==2;}
 public long rightRate(){return (rightRateTwice()+1)/2;}
 public long rightWorkerCost(){return (long)Math.ceil(150*Math.pow(1.55,rightWorkers));}
 public boolean hireRight(long now){tick(now);if(!rightUnlocked()||rightWorkers>=20||coins<rightWorkerCost())return false;coins-=rightWorkerCost();rightWorkers++;return true;}
 public long rightLevelCost(){return (long)Math.ceil(100*Math.pow(1.55,rightLevel-1));}
 public boolean upgradeRight(long now){tick(now);if(!rightUnlocked()||rightLevel>=30||coins<rightLevelCost())return false;coins-=rightLevelCost();rightLevel++;return true;}
 private final MiningFloor[] extraFloors=new MiningFloor[9];
 public int extraFloorCount(){int n=0;for(MiningFloor f:extraFloors)if(f!=null)n++;return n;}
 public MiningFloor extraFloor(int index){return index>=0&&index<extraFloors.length?extraFloors[index]:null;}
 public long floorUnlockCost(){return 500L*(extraFloorCount()+1)*(extraFloorCount()+1);}
 public boolean unlockFloor(long now){tick(now);int n=extraFloorCount();long cost=floorUnlockCost();if(n>=extraFloors.length||coins<cost)return false;coins-=cost;extraFloors[n]=new MiningFloor();return true;}
 public boolean upgradeFloor(int index,long now){tick(now);MiningFloor f=extraFloor(index);if(f==null)return false;long cost=f.upgradeCost();if(!f.upgrade(coins))return false;coins-=cost;return true;}
 public boolean hireFloor(int index,long now){tick(now);MiningFloor f=extraFloor(index);if(f==null)return false;long cost=f.hireCost();if(!f.hire(coins))return false;coins-=cost;return true;}
 public void restoreFloor(int index,int level,int workers,long stock,long elapsed){if(index>=0&&index<extraFloors.length&&(index==0||extraFloors[index-1]!=null))extraFloors[index]=MiningFloor.restore(level,workers,stock,elapsed);}
 public int floors(){return Math.min(3,1+workers/3);}
 public long elevatorRate(){return elevators*transportRate();}
 public boolean buyElevator(long now){tick(now);if(elevators>=2||coins<RIGHT_UNLOCK_COST)return false;coins-=RIGHT_UNLOCK_COST;elevators++;return true;}
 private final boolean automaticMarket;
 public void hireProcessingManager(long now){tick(now);if(!processingManager&&coins>=6000){coins-=6000;processingManager=true;}}
 public long loginDay=Long.MIN_VALUE;
 public boolean claimLogin(long now){long day=Math.floorDiv(now,86400000L);if(day<=loginDay)return false;loginDay=day;gems++;return true;}
 public void hireExtractionManager(long now){tick(now);if(!extractionManager&&coins>=2500){coins-=2500;extractionManager=true;}}
 public void hireLogisticsManager(long now){tick(now);if(!logisticsManager&&coins>=4000){coins-=4000;logisticsManager=true;}}
 public long totalSold=0;
 public long dailyDay=Long.MIN_VALUE,dailyStart=0;
 public boolean dailyClaimed=false;
 public int claimedGoals=0;
 private static final int[] RATES={1,3,8,16,32},PRICES={0,250,1500,12000,60000};
 public Mine(long now){this(now,true);}
 /** حالت قدیمی فقط برای آزمون سازگاری اقتصاد. */
 public Mine(long now,boolean automaticMarket){this.automaticMarket=automaticMarket;last=now;Daily.refresh(this,now);refreshEvent(now);}
 public static int lastZone(){return RATES.length-1;}
 public long drillCost(){return 150L*drill*drill;}
 public void upgradeDrill(long now){tick(now);if(drill<MAX_DRILL&&coins>=drillCost()){coins-=drillCost();drill++;}}
 public long transportRate(){return transport*10L*(logisticsManager?2:1)*(character==1?125:100)/100;}
 public long processingRate(){return plant*10L*(logisticsManager?2:1)*(processingManager?2:1)*(character==3?125:100)/100;}
 /** گلوگاه ظرفیت اسمی تولید خودکار؛ 0 استخراج، 1 حمل، 2 فرآوری. */
 public long totalLeftRate(){long milli=rate()*1000;for(MiningFloor f:extraFloors){if(f==null)break;milli+=f.payload()*f.workers()*1000000/f.cycleMillis();}return (milli+999)/1000;}
 public int bottleneck(){long left=totalLeftRate(), right=rightRate(), capacity=transportRate();long delivered=Math.min(left,capacity)+Math.min(right,capacity);if(processingRate()<delivered)return 2;if(left>capacity||right>capacity)return 1;return 0;}
 public long rate(){return (long)workers*level*RATES[zone]*(extractionManager?2:1);}
 public long miningYield(long now){return 5L*level*RATES[zone]*drill*(now<boostUntil?2:1)*(character==2?150:character==0?120:100)/100*(100+craftedTools*10)/100;}
 public long upgradeCost(){return (long)Math.ceil(40*Math.pow(1.55,level-1));}
 public long workerCost(){return (long)Math.ceil(60*Math.pow(1.55,workers));}
 public long nextCost(){return zone<lastZone()?PRICES[zone+1]:0;}
 public long transportCost(){return 100L*transport*transport;}
 public long plantCost(){return 120L*plant*plant;}
 /** سقف تولید آفلاین و محدودیت ظرفیت، مستقل از نرخ فریم. */
 public void tick(long now){
 Daily.refresh(this,now);refreshEvent(now);
 if(now<last){last=now;boostUntil=0;return;}
 long start=Math.max(last,now-28800000L), seconds=(now-start)/1000;
 if(seconds==0)return;
 // شبیه سازی محدود به ۲۸۸۰۰ گام؛ نتیجه آفلاین با اجرای ثانیه ای یکسان است.
 long production=rate(), transportCapacity=transportRate(), plantCapacity=processingRate();
 for(long i=0;i<seconds;i++){
  long at=start+i*1000;
  ore=Math.min(1000000,ore+production*(at+1000<=boostUntil?2:1));
  if(automaticMarket){
   long sold=Math.min(processed,plantCapacity*(manager?2:1));processed-=sold;coins+=sold;totalSold+=sold;eventAdvance(2,sold);
   long refined=Math.min(transit,Math.min(plantCapacity,1000000-processed));transit-=refined;processed+=refined;
   long lifted=Math.min(shaft,Math.min(transportCapacity,1000000-transit));shaft-=lifted;transit+=lifted;
   // گردش اولویت بارگیری بین طبقات برای جلوگیری از گرسنگی صف.
   int count=extraFloorCount()+1;
   for(MiningFloor f:extraFloors){if(f==null)break;f.advance(1000);}
   long remaining=Math.min(transportCapacity,1000000-shaft);
   int first=(int)(((at/1000)%count+count)%count);
   for(int j=0;j<count&&remaining>0;j++){
    int index=(first+j)%count;long cargo;
    if(index==0){cargo=Math.min(ore,remaining);ore-=cargo;}
    else cargo=extraFloors[index-1].collect(remaining);
    shaft+=cargo;remaining-=cargo;
   }
   if(rightUnlocked()){
    long halfUnits=rightRateTwice()*(at+1000<=boostUntil?2:1)+rightHalfCarry;
    rightOre=Math.min(1000000,rightOre+halfUnits/2);rightHalfCarry=(int)(halfUnits%2);
    long rightLift=Math.min(rightShaft,Math.min(transportCapacity,1000000-transit));rightShaft-=rightLift;transit+=rightLift;
    long rightHaul=Math.min(rightOre,Math.min(transportCapacity,1000000-rightShaft));rightOre-=rightHaul;rightShaft+=rightHaul;
   }
   continue;
  }
  long moved=Math.min(ore,Math.min(transportCapacity,1000000-transit));
  ore-=moved;transit+=moved;
  long refined=Math.min(transit,Math.min(plantCapacity,1000000-processed));
  transit-=refined;processed+=refined;
  if(manager){coins+=processed;totalSold+=processed;eventAdvance(2,processed);processed=0;}
 }
 last=start+seconds*1000;
 }
 public void dig(long now){tick(now);eventAdvance(0,1);explore();ore=Math.min(1000000,ore+miningYield(now));}
 public void sell(long now){tick(now);if(automaticMarket)return;coins+=processed;totalSold+=processed;eventAdvance(2,processed);processed=0;}
 public void upgrade(long now){tick(now);if(level<30&&coins>=upgradeCost()){coins-=upgradeCost();level++;}}
 public void hire(long now){tick(now);if(workers<20&&coins>=workerCost()){coins-=workerCost();workers++;}}
 public void unlock(long now){tick(now);if(zone<lastZone()&&coins>=nextCost()){coins-=nextCost();zone++;gems+=5;}}
 public void boost(long now){tick(now);if(gems>=5&&now>=boostUntil){gems-=5;boostUntil=now+60000;}}
 public void upgradeTransport(long now){tick(now);if(transport<30&&coins>=transportCost()){coins-=transportCost();transport++;}}
 public void upgradePlant(long now){tick(now);if(plant<30&&coins>=plantCost()){coins-=plantCost();plant++;}}
}
