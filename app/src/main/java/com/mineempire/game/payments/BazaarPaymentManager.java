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
 public void disconnect(){
  generation++;
  Connection old=connection;connection=null;payment=null;
  state=publicKey.isEmpty()?State.NOT_CONFIGURED:State.DISCONNECTED;
  if(old!=null)old.disconnect();
 }
}
