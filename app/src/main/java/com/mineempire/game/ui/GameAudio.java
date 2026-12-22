package com.mineempire.game.ui;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.SystemClock;
import android.view.View;
import android.view.HapticFeedbackConstants;
/** بازخورد صوتی سبک و مستقل؛ بدون فایل خارجی یا مجوز اضافی. */
final class GameAudio {
 private ToneGenerator tone;
 private long lastDig=-1000;
 boolean sound=true,haptic=true;
 void resume(){if(tone==null&&sound)try{tone=new ToneGenerator(AudioManager.STREAM_MUSIC,35);}catch(RuntimeException ignored){tone=null;}}
 void pause(){if(tone!=null){tone.release();tone=null;}}
 void play(int kind,View view){
  long now=SystemClock.uptimeMillis();
  if(kind==0&&now-lastDig<90)return;
  if(kind==0)lastDig=now;
  if(sound&&tone!=null)tone.startTone(kind==0?ToneGenerator.TONE_PROP_BEEP:kind==1?ToneGenerator.TONE_PROP_ACK:ToneGenerator.TONE_PROP_BEEP2,kind==0?45:140);
  if(haptic)view.performHapticFeedback(kind==0?HapticFeedbackConstants.CLOCK_TICK:HapticFeedbackConstants.LONG_PRESS);
 }
}
