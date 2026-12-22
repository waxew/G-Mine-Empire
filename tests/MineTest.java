import com.mineempire.game.gameplay.Mine;
import com.mineempire.game.gameplay.Goals;
import com.mineempire.game.gameplay.Shop;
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
 check(Goals.eligible(m,0),"first sale goal");int g=m.gems;check(Goals.claim(m,0)&&m.gems==g+1,"claim reward");check(!Goals.claim(m,0)&&m.gems==g+1,"no duplicate reward");check(!Goals.claim(new Mine(0),5),"locked goal");Mine full=new Mine(0);full.processed=1000000;full.ore=100;full.tick(1000);check(full.ore==100,"full warehouse preserves ore");Mine shop=new Mine(0);check(!Shop.buyManager(shop,0),"insufficient gems");shop.gems=8;check(Shop.buyManager(shop,0)&&shop.gems==0,"manager purchase");check(!Shop.buyManager(shop,0),"no duplicate manager");shop.dig(0);shop.tick(1000);check(shop.coins==5&&shop.processed==0&&shop.totalSold==5,"auto sale");System.out.println(count+" checks passed");
 }
}
