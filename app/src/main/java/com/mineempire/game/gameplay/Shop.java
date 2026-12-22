package com.mineempire.game.gameplay;
/** فروشگاه با ارز قابل کسب؛ هیچ تراکنش پول واقعی ندارد. */
public final class Shop {
 private Shop(){}
 public static final int MANAGER_PRICE=8, BOOST_PRICE=5;
 public static boolean buyManager(Mine m,long now){
  m.tick(now);
  if(m.manager||m.gems<MANAGER_PRICE)return false;
  m.gems-=MANAGER_PRICE;m.manager=true;return true;
 }
 public static boolean buyBoost(Mine m,long now){
  if(m.gems<BOOST_PRICE||now<m.boostUntil)return false;
  m.boost(now);return true;
 }
}
