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
 private final java.util.Set<String> active=new java.util.HashSet<>();
 public PurchaseCoordinator(BazaarPaymentManager billing,SaveStore store,Mine mine,Verifier verifier){
  this.billing=billing;this.store=store;this.mine=mine;this.verifier=verifier;
 }
 public void settle(PurchaseInfo item,BazaarPaymentManager.Result<Boolean> result){
  if(android.os.Looper.myLooper()!=android.os.Looper.getMainLooper()){main.post(()->settle(item,result));return;}
  if(verifier==null||item==null||!"com.mineempire.game".equals(item.getPackageName())||item.getPurchaseState()!=PurchaseState.PURCHASED||BazaarCatalog.gemsFor(item.getProductId())<=0||item.getPurchaseToken().isEmpty()){
   result.failure(new SecurityException("Purchase verification unavailable or invalid"));return;
  }
  String token=item.getPurchaseToken();
  if(!active.add(token)){result.failure(new IllegalStateException("Purchase already being processed"));return;}
  try{
   verifier.verify(item,new BazaarPaymentManager.Result<Boolean>(){
    public void success(Boolean verified){main.post(()->{
     if(!active.remove(token))return;
     if(!Boolean.TRUE.equals(verified)){result.failure(new SecurityException("Purchase rejected"));return;}
     SaveStore.GrantResult grant=store.grantVerifiedPurchase(mine,token,item.getProductId());
     if(grant!=SaveStore.GrantResult.GRANTED&&grant!=SaveStore.GrantResult.ALREADY_GRANTED){result.failure(new IllegalStateException("Reward not saved"));return;}
     billing.consumeGranted(item,grant,result);
    });}
    public void failure(Throwable error){main.post(()->{if(active.remove(token))result.failure(error);});}
   });
  }catch(RuntimeException error){active.remove(token);result.failure(error);}
 }
}
