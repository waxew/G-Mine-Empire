import com.mineempire.game.gameplay.Mine;
import com.mineempire.game.gameplay.Goals;
import com.mineempire.game.gameplay.Shop;
import com.mineempire.game.gameplay.Daily;
public class MineTest {
 private static int count;
 private static void check(boolean b,String name){if(!b)throw new AssertionError(name);count++;}
 public static void main(String[] args){
 Mine m=new Mine(0);m.upgrade(0);check(m.level==1,"insufficient funds");
 for(int i=0;i<12;i++)m.dig(0);check(m.ore==60&&m.coins==0,"raw extraction");
 m.tick(1000);check(m.ore==50&&m.processed==10,"capacity");
 m.tick(6000);m.sell(6000);check(m.coins==60&&m.processed==0,"sale");
 m.hire(6000);check(m.workers==1&&m.coins==0,"hire");
 m.tick(36006000);check(m.processed==28800,"offline cap");
 m.sell(36006000);m.unlock(36006000);check(m.zone==1,"unlock");
 m.boost(36006000);int gems=m.gems;m.boost(36006000);check(m.gems==gems,"duplicate boost");
 long before=m.processed;m.tick(36006000);check(m.processed==before,"duplicate tick");
 m.tick(36007000);check(m.processed==before+6,"boost");
 m.tick(35000000);check(m.boostUntil==0,"clock rollback");
 m.upgradeTransport(35000000);m.upgradePlant(35000000);check(m.transport==2&&m.plant==2,"upgrades");
 Mine free=new Mine(0);for(int i=0;i<350;i++)free.dig(0);free.tick(175000);free.sell(175000);free.unlock(175000);free.unlock(175000);check(free.zone==2,"free path");
 check(Goals.eligible(m,0),"first sale goal");int g=m.gems;check(Goals.claim(m,0)&&m.gems==g+1,"claim reward");check(!Goals.claim(m,0)&&m.gems==g+1,"no duplicate reward");check(!Goals.claim(new Mine(0),5),"locked goal");Mine full=new Mine(0);full.processed=1000000;full.ore=100;full.tick(1000);check(full.ore+full.transit==100,"full warehouse preserves ore");Mine shop=new Mine(0);check(!Shop.buyManager(shop,0),"insufficient gems");shop.gems=8;check(Shop.buyManager(shop,0)&&shop.gems==0,"manager purchase");check(!Shop.buyManager(shop,0),"no duplicate manager");shop.dig(0);shop.tick(1000);check(shop.coins==5&&shop.processed==0&&shop.totalSold==5,"auto sale");Mine offline=new Mine(0),live=new Mine(0);for(Mine x:new Mine[]{offline,live}){x.workers=20;x.level=30;x.zone=2;x.transport=30;x.plant=30;x.manager=true;x.boostUntil=60000;}offline.tick(28800000);for(long t=1000;t<=28800000;t+=1000)live.tick(t);check(offline.coins==live.coins&&offline.ore==live.ore&&offline.totalSold==live.totalSold,"offline/live equivalence at capacity");check(offline.coins==8640000,"offline auto-sale capacity");Mine daily=new Mine(0);check(!Daily.claim(daily,0),"daily locked");daily.totalSold=100;check(Daily.claim(daily,0)&&daily.gems==7,"daily reward");check(!Daily.claim(daily,0),"daily duplicate");Daily.refresh(daily,86400000);check(!daily.dailyClaimed&&Daily.progress(daily)==0,"daily reset");Daily.refresh(daily,0);check(daily.dailyDay==1,"daily rollback");Mine gear=new Mine(0);gear.upgradeDrill(0);check(gear.drill==1,"drill affordability");gear.coins=150;gear.upgradeDrill(0);check(gear.drill==2&&gear.coins==0&&gear.miningYield(0)==10,"drill upgrade");gear.coins=100000;for(int i=0;i<4;i++)gear.unlock(0);check(gear.zone==4&&gear.coins==26250,"five zones free unlock");gear.unlock(0);check(gear.zone==4,"zone cap");gear.drill=Mine.MAX_DRILL;gear.upgradeDrill(0);check(gear.drill==Mine.MAX_DRILL,"drill cap");Mine staff=new Mine(0);staff.workers=1;staff.hireExtractionManager(0);check(!staff.extractionManager,"manager affordability");staff.coins=6500;staff.hireExtractionManager(0);staff.hireLogisticsManager(0);check(staff.extractionManager&&staff.logisticsManager&&staff.coins==0&&staff.rate()==2,"specialist managers");staff.ore=100;staff.tick(1000);check(staff.processed==20,"logistics capacity");staff.coins=6500;staff.hireExtractionManager(1000);check(staff.coins==6500,"no duplicate hire");check(staff.claimLogin(0)&&staff.gems==6,"login gift");check(!staff.claimLogin(0),"login duplicate");check(staff.claimLogin(86400000)&&!staff.claimLogin(0),"login next day and rollback");Mine chain=new Mine(0);chain.ore=100;chain.transport=3;chain.tick(1000);check(chain.ore==70&&chain.transit==20&&chain.processed==10,"independent transport buffer");chain.coins=6000;chain.hireProcessingManager(1000);check(chain.processingManager&&chain.coins==0,"processing manager purchase");chain.tick(2000);check(chain.processed==30&&chain.transit==30,"independent processing capacity");chain.coins=6000;chain.hireProcessingManager(2000);check(chain.coins==6000,"processing manager duplicate");check(chain.ore+chain.transit+chain.processed==100,"material conservation");System.out.println(count+" checks passed");
 }
}
