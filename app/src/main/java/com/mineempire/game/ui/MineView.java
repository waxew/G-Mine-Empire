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
 private int cachedZone=-1,cachedFloors=-1,cachedLifts=-1;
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
  Canvas c=new Canvas(backdrop);int z=mine.zone;cachedZone=z;cachedFloors=mine.floors();cachedLifts=mine.elevators;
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
   rect(c,100,y-57,242,57,level<cachedFloors?0xff20232c:0xff44353a);
   block(c,100,y,242,14,8,0xff96734c);
   for(int i=0;i<7;i++)rect(c,105+i*33,y-4,5,9,0xffb99562);
   rect(c,100,y-6,240,3,0xffaeb9bf);
   block(c,105,y-54,9,54,4,0xffa67d4e);
   block(c,306,y-54,9,54,4,0xffa67d4e);
   block(c,120,y-47,10,12,4,0xffffbf58);
   if(level<cachedFloors){block(c,110,y-20,24,16,5,0xffb48a51);for(int j=0;j<4;j++)block(c,320+(j%2)*10,y-40+(j/2)*15,9,10,3,ORE[z]);}
   p.setColor(0xffe6d6bc);p.setTextSize(11);c.drawText(Integer.toString(level+1),143,y-43,p);
  }
  for(int i=0;i<2;i++){int x=8+i*46;rect(c,x,105,42,303,0xff17232d);rect(c,x+3,105,3,303,0xff71818a);rect(c,x+36,105,3,303,0xff71818a);block(c,x,66,40,39,4,0xff647d88);if(i>=cachedLifts){rect(c,x+7,120,28,25,0xff3d4650);p.setColor(0xffd5bd85);p.setTextSize(18);c.drawText("+",x+15,139,p);}}
  block(c,278,62,64,46,9,0xffb88a51);block(c,273,55,74,10,9,0xffa54d36);
  rect(c,289,78,40,25,0xff49382d);p.setColor(0xffffdf91);p.setTextSize(10);c.drawText("MARKET",286,72,p);
  rect(c,96,109,234,3,0xffaeb9bf);
 }
 private void cart(Canvas c,float x,float y,boolean loaded){
  block(c,x,y-18,30,15,7,0xffc58a40);
  if(loaded)for(int i=0;i<3;i++)block(c,x+3+i*8,y-25,7,8,3,ORE[mine.zone]);
  rect(c,x+3,y-3,6,6,0xff141e27);rect(c,x+22,y-3,6,6,0xff141e27);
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
  if(backdrop==null||cachedZone!=mine.zone||cachedFloors!=mine.floors()||cachedLifts!=mine.elevators)buildBackdrop();
  c.save();float scale=Math.min(getWidth()/360f,getHeight()/440f);
  c.translate((getWidth()-360*scale)/2,(getHeight()-440*scale)/2);c.scale(scale,scale);
  c.drawBitmap(backdrop,0,0,p);
  int crews=mine.floors();

  for(int i=0;i<crews;i++){
   float y=215+i*94;
   float origin=290;
   character(c,origin,y,(mine.character+i)%4,t*5+i);
   // ارابه پر از محل استخراج به شفت می رود و خالی برمی گردد.
   float phase=(t+i*2.7f)%10f;
   float f=phase<5?phase/5f:(10-phase)/5f;
   float x=origin+(118-origin)*f-15;
   cart(c,x,y-3,phase<5&&mine.ore>0);character(c,x+39,y-3,(mine.character+i+1)%4,t*6);
  }
  if(crews>0){
   // کارگر مستقل بالابر، بار را از شفت به سطح منتقل می کند.
   float cycle=t%12f;
   float bottom=215+(crews-1)*94;
   float liftY=cycle<6?bottom+(108-bottom)*cycle/6f:108+(bottom-108)*(cycle-6)/6f;
   block(c,10,liftY,36,6,4,0xff8a969d);
   character(c,27,liftY, (mine.character+1)%4,t*3);
   if(cycle<6&&mine.shaft>0)block(c,10,liftY-13,12,10,4,ORE[mine.zone]);
   if(mine.elevators==2){float second=bottom+108-liftY;block(c,56,second,36,6,4,0xff8a969d);character(c,73,second,(mine.character+3)%4,t*3);if(cycle>=6&&mine.shaft>0)block(c,56,second-13,10,10,4,ORE[mine.zone]);}
   // انتقال دهنده سطحی: مسیر یک طرفه بار تا بازار و بازگشت خالی.
   float delivery=(t+6)%12f;
   float progress=delivery<6?delivery/6f:(12-delivery)/6f;
   float surfaceX=105+progress*197;
   cart(c,surfaceX-12,106,delivery<6&&(mine.transit>0||mine.processed>0));
   character(c,surfaceX-20,106,(mine.character+2)%4,t*6);
  }
  if(now-hitAt<550){float f=(now-hitAt)/550f;for(int i=0;i<8;i++){double a=i*Math.PI/4;rect(c,310+(float)Math.cos(a)*f*35,180+(float)Math.sin(a)*f*30,5*(1-f),5*(1-f),ORE[mine.zone]);}}
  c.restore();
  if(isShown()&&hasWindowFocus()&&(mine.workers>0||mine.ore>0||mine.shaft>0||mine.transit>0||mine.processed>0||now-hitAt<550))postInvalidateDelayed(50);
 }
}
