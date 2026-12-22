package com.mineempire.game.payments;

import ir.cafebazaar.poolakey.entity.PurchaseInfo;
import java.util.ArrayList;
import java.util.List;

/** بازیابی ترتیبی خریدهای مصرف نشده؛ خطای یک خرید مانع بررسی بقیه نیست. */
public final class PurchaseRecovery {
 public interface Completion { void finished(int settled,int failed); void unavailable(Throwable error); }
 private final BazaarPaymentManager billing;
 private final PurchaseCoordinator coordinator;
 private boolean running;
 public PurchaseRecovery(BazaarPaymentManager billing,PurchaseCoordinator coordinator){
  this.billing=billing;this.coordinator=coordinator;
 }
 /** فراخوانی از رشته اصلی، پس از اتصال و پیکربندی اعتبارسنج مستقل. */
 public void recover(Completion completion){
  if(running||!BazaarCatalog.purchasesEnabled()){completion.unavailable(new IllegalStateException("Recovery unavailable"));return;}
  running=true;
  billing.pending(new BazaarPaymentManager.Result<List<PurchaseInfo>>(){
   public void success(List<PurchaseInfo> items){next(new ArrayList<>(items),0,0,0,completion);}
   public void failure(Throwable error){running=false;completion.unavailable(error);}
  });
 }
 private void next(List<PurchaseInfo> items,int index,int settled,int failed,Completion completion){
  if(index>=items.size()){running=false;completion.finished(settled,failed);return;}
  coordinator.settle(items.get(index),new BazaarPaymentManager.Result<Boolean>(){
   public void success(Boolean value){next(items,index+1,settled+(Boolean.TRUE.equals(value)?1:0),failed+(Boolean.TRUE.equals(value)?0:1),completion);}
   public void failure(Throwable error){next(items,index+1,settled,failed+1,completion);}
  });
 }
}
