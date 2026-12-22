package com.mineempire.game.payments;

import android.content.Context;
import ir.cafebazaar.poolakey.Payment;
import ir.cafebazaar.poolakey.Connection;
import ir.cafebazaar.poolakey.config.PaymentConfiguration;
import ir.cafebazaar.poolakey.config.SecurityCheck;
import kotlin.Unit;

/** اتصال مستقل به بازار؛ بدون کلید عمومی معتبر، اتصال آغاز نمی شود. */
public final class BazaarPaymentManager {
 public enum State { NOT_CONFIGURED, DISCONNECTED, CONNECTING, CONNECTED, FAILED }
 private final Context context;
 private final String publicKey;
 private Payment payment;
 private Connection connection;
 private State state;
 private int generation;
 private boolean purchasing;
 private final java.util.Map<String,String> quotedPrices=new java.util.HashMap<>();
 public BazaarPaymentManager(Context context,String publicKey){
  this.context=context.getApplicationContext();
  this.publicKey=publicKey==null?"":publicKey.trim();
  state=this.publicKey.isEmpty()?State.NOT_CONFIGURED:State.DISCONNECTED;
 }
 public State state(){return state;}
 /** فراخوانی از رشته اصلی؛ پاسخ های اتصال قدیمی نادیده گرفته می شوند. */
 public void connect(){
  if(state==State.NOT_CONFIGURED||state==State.CONNECTING||state==State.CONNECTED)return;
  disconnect();
  final int attempt=++generation;
  state=State.CONNECTING;
  try{
   payment=new Payment(context,new PaymentConfiguration(new SecurityCheck.Enable(publicKey),false));
   connection=payment.connect(callback->{
    callback.connectionSucceed(()->{if(attempt==generation)state=State.CONNECTED;return Unit.INSTANCE;});
    callback.connectionFailed(error->{if(attempt==generation)state=State.FAILED;return Unit.INSTANCE;});
    callback.disconnected(()->{if(attempt==generation)state=State.DISCONNECTED;return Unit.INSTANCE;});
    return Unit.INSTANCE;
   });
  }catch(RuntimeException error){state=State.FAILED;}
 }
 public interface Result<T>{void success(T value);void failure(Throwable error);}
 private boolean ready(){return state==State.CONNECTED&&payment!=null;}
 private <T> boolean requireReady(Result<T> result){if(ready())return true;result.failure(new IllegalStateException("Bazaar not connected"));return false;}
 /** قیمت قالب بندی شده مستقیما از بازار دریافت می شود. */
 public void prices(Result<java.util.Map<String,String>> result){
  if(!requireReady(result))return;
  final int attempt=generation;
  payment.getInAppSkuDetails(java.util.Arrays.asList(BazaarCatalog.IDS),callback->{
   callback.getSkuDetailsSucceed(items->{if(attempt==generation){java.util.Map<String,String> prices=new java.util.HashMap<>();for(ir.cafebazaar.poolakey.entity.SkuDetails item:items)if(BazaarCatalog.gemsFor(item.getSku())>0&&!item.getPrice().isEmpty())prices.put(item.getSku(),item.getPrice());quotedPrices.clear();quotedPrices.putAll(prices);result.success(java.util.Collections.unmodifiableMap(prices));}return Unit.INSTANCE;});
   callback.getSkuDetailsFailed(error->{if(attempt==generation)result.failure(error);return Unit.INSTANCE;});return Unit.INSTANCE;
  });
 }
 /** خریدهای مصرف نشده؛ این تابع به تنهایی مجوز اعطای پاداش نیست. */
 public void pending(Result<java.util.List<ir.cafebazaar.poolakey.entity.PurchaseInfo>> result){
  if(!requireReady(result))return;
  final int attempt=generation;
  payment.getPurchasedProducts(callback->{
   callback.querySucceed(items->{if(attempt==generation){java.util.List<ir.cafebazaar.poolakey.entity.PurchaseInfo> valid=new java.util.ArrayList<>();for(ir.cafebazaar.poolakey.entity.PurchaseInfo item:items)if(eligible(item))valid.add(item);result.success(java.util.Collections.unmodifiableList(valid));}return Unit.INSTANCE;});
   callback.queryFailed(error->{if(attempt==generation)result.failure(error);return Unit.INSTANCE;});return Unit.INSTANCE;
  });
 }
 private boolean eligible(ir.cafebazaar.poolakey.entity.PurchaseInfo item){
  return item!=null&&context.getPackageName().equals(item.getPackageName())&&item.getPurchaseState()==ir.cafebazaar.poolakey.entity.PurchaseState.PURCHASED&&BazaarCatalog.gemsFor(item.getProductId())>0&&!item.getPurchaseToken().isEmpty();
 }
 /** آغاز خرید فقط پس از فعال سازی تجاری و دریافت قیمت معتبر. */
 public void purchase(androidx.activity.result.ActivityResultRegistry registry,String sku,Result<ir.cafebazaar.poolakey.entity.PurchaseInfo> result){
  if(!BazaarCatalog.purchasesEnabled()||BazaarCatalog.gemsFor(sku)<=0){result.failure(new IllegalStateException("Purchases disabled"));return;}
  if(!requireReady(result))return;
  final int attempt=generation;
  if(purchasing||!quotedPrices.containsKey(sku)){result.failure(new IllegalStateException("Purchase busy or price unavailable"));return;}
  purchasing=true;
  payment.purchaseProduct(registry,new ir.cafebazaar.poolakey.request.PurchaseRequest(sku,null,null),callback->{
   callback.purchaseSucceed(item->{if(attempt==generation){purchasing=false;if(eligible(item)&&sku.equals(item.getProductId()))result.success(item);else result.failure(new SecurityException("Unexpected purchase"));}return Unit.INSTANCE;});
   callback.purchaseCanceled(()->{if(attempt==generation){purchasing=false;result.failure(new java.util.concurrent.CancellationException("Purchase canceled"));}return Unit.INSTANCE;});
   callback.purchaseFailed(error->{if(attempt==generation){purchasing=false;result.failure(error);}return Unit.INSTANCE;});
   callback.failedToBeginFlow(error->{if(attempt==generation){purchasing=false;result.failure(error);}return Unit.INSTANCE;});
   return Unit.INSTANCE;
  });
 }
 /** مصرف فقط پس از ثبت پایدار پاداش؛ اعتبارسنجی مستقل بر عهده فراخواننده است. */
 public void consumeGranted(ir.cafebazaar.poolakey.entity.PurchaseInfo item,com.mineempire.game.core.SaveStore.GrantResult grant,Result<Boolean> result){
  if(!eligible(item)||(grant!=com.mineempire.game.core.SaveStore.GrantResult.GRANTED&&grant!=com.mineempire.game.core.SaveStore.GrantResult.ALREADY_GRANTED)){result.failure(new SecurityException("Purchase not durably granted"));return;}
  if(!requireReady(result))return;
  final int attempt=generation;
  payment.consumeProduct(item.getPurchaseToken(),callback->{
   callback.consumeSucceed(()->{if(attempt==generation)result.success(true);return Unit.INSTANCE;});
   callback.consumeFailed(error->{if(attempt==generation)result.failure(error);return Unit.INSTANCE;});
   return Unit.INSTANCE;
  });
 }
 public void disconnect(){
  generation++;
  purchasing=false;quotedPrices.clear();
  Connection old=connection;connection=null;payment=null;
  state=publicKey.isEmpty()?State.NOT_CONFIGURED:State.DISCONNECTED;
  if(old!=null)old.disconnect();
 }
}
