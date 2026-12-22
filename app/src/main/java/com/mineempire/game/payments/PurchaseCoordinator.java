package com.mineempire.game.payments;

import com.mineempire.game.core.SaveStore;
import com.mineempire.game.gameplay.Mine;
import ir.cafebazaar.poolakey.entity.PurchaseInfo;
import ir.cafebazaar.poolakey.entity.PurchaseState;

/** هماهنگ کننده خرید؛ بدون تایید مستقل سرور هیچ پاداشی ثبت نمی شود. */
public final class PurchaseCoordinator {
 public interface Verifier {
  void verify(PurchaseInfo purchase,BazaarPaymentManager.Result<Boolean> result);
 }
 private final BazaarPaymentManager billing;
 private final SaveStore store;
 private final Mine mine;
 private final Verifier verifier;
 private final android.os.Handler main=new android.os.Handler(android.os.Looper.getMainLooper());
 private final java.util.Map<String,Object> active=new java.util.HashMap<>();
 private static final long TIMEOUT_MS=30000;
 private boolean closed;
 public void close(){closed=true;active.clear();main.removeCallbacksAndMessages(null);}
 public PurchaseCoordinator(BazaarPaymentManager billing,SaveStore store,Mine mine,Verifier verifier){
  this.billing=billing;this.store=store;this.mine=mine;this.verifier=verifier;
 }
 public void settle(PurchaseInfo item,BazaarPaymentManager.Result<Boolean> result){
  if(android.os.Looper.myLooper()!=android.os.Looper.getMainLooper()){main.post(()->settle(item,result));return;}
  if(closed||verifier==null||item==null||!"com.mineempire.game".equals(item.getPackageName())||item.getPurchaseState()!=PurchaseState.PURCHASED||BazaarCatalog.gemsFor(item.getProductId())<=0||item.getPurchaseToken().isEmpty()){
   result.failure(new SecurityException("Purchase verification unavailable or invalid"));return;
  }
  String token=item.getPurchaseToken();
  if(active.containsKey(token)){result.failure(new IllegalStateException("Purchase already being processed"));return;}
  final Object attempt=new Object();active.put(token,attempt);
  final Runnable timeout=()->{if(active.get(token)==attempt){active.remove(token);result.failure(new java.util.concurrent.TimeoutException("Purchase settlement timed out"));}};
  main.postDelayed(timeout,TIMEOUT_MS);
  try{
   verifier.verify(item,new BazaarPaymentManager.Result<Boolean>(){
    public void success(Boolean verified){main.post(()->{
     if(active.get(token)!=attempt)return;
     if(!Boolean.TRUE.equals(verified)){active.remove(token);main.removeCallbacks(timeout);result.failure(new SecurityException("Purchase rejected"));return;}
     SaveStore.GrantResult grant=store.grantVerifiedPurchase(mine,token,item.getProductId());
     if(grant!=SaveStore.GrantResult.GRANTED&&grant!=SaveStore.GrantResult.ALREADY_GRANTED){active.remove(token);main.removeCallbacks(timeout);result.failure(new IllegalStateException("Reward not saved"));return;}
     billing.consumeGranted(item,grant,new BazaarPaymentManager.Result<Boolean>(){
      public void success(Boolean value){main.post(()->{if(active.get(token)==attempt){active.remove(token);main.removeCallbacks(timeout);result.success(value);}});}
      public void failure(Throwable error){main.post(()->{if(active.get(token)==attempt){active.remove(token);main.removeCallbacks(timeout);result.failure(error);}});}
     });
    });}
    public void failure(Throwable error){main.post(()->{if(active.get(token)==attempt){active.remove(token);main.removeCallbacks(timeout);result.failure(error);}});}
   });
  }catch(RuntimeException error){active.remove(token);main.removeCallbacks(timeout);result.failure(error);}
 }
}
