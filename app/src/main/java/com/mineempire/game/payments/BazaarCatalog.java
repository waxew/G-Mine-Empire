package com.mineempire.game.payments;
/** شناسه های ثابت پیشنهادی محصولات مصرفی بازار؛ قیمت فقط از فروشگاه. */
public final class BazaarCatalog {
 private BazaarCatalog(){}
 public static final String[] IDS={"mine_gems_20","mine_gems_60","mine_gems_150"};
 public static int gemsFor(String sku){
  if("mine_gems_20".equals(sku))return 20;
  if("mine_gems_60".equals(sku))return 60;
  if("mine_gems_150".equals(sku))return 150;
  return 0;
 }
 /** تا اتصال و اعتبارسنجی واقعی، خرید پولی مجاز نیست. */
 public static boolean purchasesEnabled(){return false;}
}
