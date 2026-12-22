package com.mineempire.game.ui;
import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;
import com.mineempire.game.gameplay.Mine;
/** نمونه اولیه محیط مکعبی؛ بدون موتور سه بعدی و با پس زمینه کش شده. */
final class MineView extends View {
 private final Mine mine;
 private final Paint p=new Paint();
 private final Path path=new Path();
 private Bitmap backdrop;
 private int cachedZone=-1;
 private long hitAt=-1000;
 private static final int[] ORE={0xffdb8950,0xffc9e0ee,0xffffce4d,0xffc3a9ed,0xff58e4ed};
 private static final int[] GROUND={0xff64884b,0xff7897a4,0xffb49a54,0xff786b9c,0xff438b91};
 private static final int[] SKIN={0xffe6b38a,0xff9d694b,0xfff0c8a4,0xffc58b65};
 private static final int[] HAIR={0xff51352a,0xff292d38,0xffb65a32,0xffd5d9df};
 private static final int[] SHIRT={0xffd99b37,0xff428f9d,0xffa45b49,0xff7763a9};
 MineView(Context context,Mine mine){super(context);this.mine=mine;setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
 void hit(){hitAt=SystemClock.uptimeMillis();invalidate();}
 @Override public void onWindowFocusChanged(boolean focused){super.onWindowFocusChanged(focused);if(focused)invalidate();}
 private void rect(Canvas c,float x,float y,float w,float h,int color){p.setColor(color);c.drawRect(x,y,x+w,y+h,p);}
 private void poly(Canvas c,int color,float... xy){path.reset();path.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)path.lineTo(xy[i],xy[i+1]);path.close();p.setColor(color);c.drawPath(path,p);}
 private int shade(int color,float f){return Color.rgb((int)(Color.red(color)*f),(int)(Color.green(color)*f),(int)(Color.blue(color)*f));}
 private void block(Canvas c,float x,float y,float w,float h,float d,int color){
  rect(c,x,y,w,h,shade(color,.82f));
  poly(c,color,x,y,x+d,y-d/2,x+w+d,y-d/2,x+w,y);
  poly(c,shade(color,.59f),x+w,y,x+w+d,y-d/2,x+w+d,y+h-d/2,x+w,y+h);
 }
 private void buildBackdrop(){
  if(backdrop==null)backdrop=Bitmap.createBitmap(360,440,Bitmap.Config.ARGB_8888);
  Canvas c=new Canvas(backdrop);int z=mine.zone;cachedZone=z;
  c.drawColor(0xff172c3c);
  rect(c,0,0,360,104,0xff35576b);
  rect(c,275,19,30,30,0xfff7d58c);
  for(int i=0;i<9;i++){int h=20+(i*37)%70;block(c,i*43-12,106-h,42,h,12,0xff476776);}
  for(int row=0;row<3;row++)for(int col=0;col<8;col++)block(c,col*48-15,100+row*18,48,20,12,GROUND[z]);
  rect(c,0,153,360,287,0xff302a30);
  for(int row=0;row<9;row++)for(int col=0;col<10;col++){
   int x=col*38-(row%2)*18,y=154+row*34;
   int tone=66+(row*13+col*17)%30;
   block(c,x,y,36,32,5,Color.rgb(tone,tone-12,tone-16));
   if((row*7+col*3)%11==0)rect(c,x+10,y+9,9,8,ORE[z]);
  }
  for(int level=0;level<3;level++){
   int y=218+level*94;
   rect(c,26,y-57,308,57,0xff20232c);
   block(c,18,y,315,14,12,0xff96734c);
   for(int i=0;i<9;i++)rect(c,30+i*34,y-4,5,9,0xffb99562);
   rect(c,24,y-6,304,3,0xffaeb9bf);
   block(c,34,y-54,9,54,4,0xffa67d4e);
   block(c,306,y-54,9,54,4,0xffa67d4e);
   block(c,55,y-47,10,12,4,0xffffbf58);
  }
  block(c,164,151,28,257,8,0xff4c5961);
  for(int y=163;y<409;y+=15)rect(c,168,y,19,3,0xffa3aeb1);
 }
 private void character(Canvas c,float x,float y,int id,float phase){
  int i=id%4;float swing=(float)Math.sin(phase)*3;
  block(c,x-9,y-36,18,17,5,SKIN[i]);
  rect(c,x-9,y-36,18,4,HAIR[i]);
  rect(c,x-6,y-29,3,3,0xff20232a);rect(c,x+3,y-29,3,3,0xff20232a);
  rect(c,x-3,y-23,6,2,HAIR[i]);
  block(c,x-11,y-40,22,5,5,SHIRT[i]);
  block(c,x-8,y-18,16,13,5,SHIRT[i]);
  block(c,x-8,y-5,6,7,3,0xff334452);block(c,x+2,y-5,6,7,3,0xff334452);
  block(c,x+10,y-18+swing,5,12,3,SKIN[i]);
  block(c,x+15,y-24+swing,3,19,2,0xffa67b4c);
  block(c,x+10,y-25+swing,16,4,3,0xffb7c8ce);
 }
 @Override protected void onDraw(Canvas c){
  super.onDraw(c);long now=SystemClock.uptimeMillis();float t=(now%60000)/1000f;
  if(backdrop==null||cachedZone!=mine.zone)buildBackdrop();
  c.save();float scale=Math.min(getWidth()/360f,getHeight()/440f);
  c.translate((getWidth()-360*scale)/2,(getHeight()-440*scale)/2);c.scale(scale,scale);
  c.drawBitmap(backdrop,0,0,p);
  for(int i=0;i<Math.min(4,Math.max(1,mine.workers));i++)character(c,85+(i%2)*145,215+(i/2)*94,i==0?mine.character:(mine.character+i)%4,t*5+i);
  float cart=65+(mine.workers>0?Math.abs((t%8)-4)*48:0);
  block(c,cart,379,34,18,8,0xffc58a40);
  for(int i=0;i<3;i++)block(c,cart+3+i*9,372,8,8,4,ORE[mine.zone]);
  rect(c,cart+4,397,7,7,0xff141e27);rect(c,cart+24,397,7,7,0xff141e27);
  if(now-hitAt<550){float f=(now-hitAt)/550f;for(int i=0;i<8;i++){double a=i*Math.PI/4;rect(c,85+(float)Math.cos(a)*f*35,180+(float)Math.sin(a)*f*30,5*(1-f),5*(1-f),ORE[mine.zone]);}}
  c.restore();
  if(isShown()&&hasWindowFocus()&&(mine.workers>0||now-hitAt<550))postInvalidateDelayed(50);
 }
}
