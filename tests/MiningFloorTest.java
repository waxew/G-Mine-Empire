import com.mineempire.game.gameplay.MiningFloor;
public class MiningFloorTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  MiningFloor a=new MiningFloor(),b=new MiningFloor();
  a.advance(4999);check(a.stock()==0);a.advance(1);check(a.stock()==10&&b.stock()==0);
  check(!a.upgrade(0));check(a.upgrade(40));check(a.cycleMillis()<5000&&a.payload()>10);
  a.advance(a.cycleMillis());check(a.stock()==22);check(a.collect(7)==7&&a.stock()==15);
  check(a.hire(60));a.advance(a.cycleMillis());check(a.stock()==39);
  MiningFloor c=new MiningFloor(),d=new MiningFloor();c.advance(60000);for(int i=0;i<60;i++)d.advance(1000);check(c.stock()==d.stock());
  c.advance(Long.MAX_VALUE);check(c.stock()<=MiningFloor.STORAGE);
  System.out.println("MiningFloor checks passed");
 }
}
