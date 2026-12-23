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
 private int cachedZone=-1,cachedFloors=-1,cachedLifts=-1,cachedRightFloors=-1;
 private float scroll=0,downY=0,lastY=0;private boolean dragged;
 private int worldHeight(){return 440+94*Math.min(9,mine.extraFloorCount()+1);}
 private float viewScale(){return getWidth()/360f;}
 @Override public boolean onTouchEvent(android.view.MotionEvent e){
  float scale=viewScale();if(scale<=0)return false;
  switch(e.getActionMasked()){
   case android.view.MotionEvent.ACTION_DOWN:downY=lastY=e.getY();dragged=false;return true;
   case android.view.MotionEvent.ACTION_MOVE:if(Math.abs(e.getY()-downY)>8)dragged=true;if(dragged){scroll=Math.max(0,Math.min(Math.max(0,worldHeight()-getHeight()/scale),scroll+(lastY-e.getY())/scale));invalidate();}lastY=e.getY();return true;
   case android.view.MotionEvent.ACTION_UP:if(!dragged){performClick();if(listener!=null)listener.accept(touchRegion(e.getX(),e.getY()));}return true;
   case android.view.MotionEvent.ACTION_CANCEL:return true;
  }return true;
 }
 interface RegionListener {void accept(int region);}
 private RegionListener listener;
 void onRegion(RegionListener l){listener=l;}
 @Override public boolean performClick(){super.performClick();return true;}
 private long hitAt=-1000;
 private static final int[] ORE={0xffdb8950,0xffc9e0ee,0xffffce4d,0xffc3a9ed,0xff58e4ed};
 private static final int[] GROUND={0xff64884b,0xff7897a4,0xffb49a54,0xff786b9c,0xff438b91};
 private static final int[] SKIN={0xffe6b38a,0xff9d694b,0xfff0c8a4,0xffc58b65};
 private static final int[] HAIR={0xff51352a,0xff292d38,0xffb65a32,0xffd5d9df};
 private static final int[] SHIRT={0xffd99b37,0xff428f9d,0xffa45b49,0xff7763a9};
 MineView(Context context,Mine mine){super(context);this.mine=mine;p.setAntiAlias(true);}
 void hit(){hitAt=SystemClock.uptimeMillis();invalidate();}
 @Override public void onWindowFocusChanged(boolean focused){super.onWindowFocusChanged(focused);if(focused)invalidate();}
 /** تشخیص ناحیه لمس با همان تبدیل مختصات رسم. */
 int touchRegion(float px,float py){float scale=viewScale();if(scale<=0)return -1;float x=px/scale,y=py/scale+scroll;if(y>=440){int i=(int)((y-440)/94);if(x<8||x>352||i>mine.extraFloorCount()||i>=9)return -1;if(i==mine.extraFloorCount())return 10+i;return x>=195? (y-(440+i*94)<52?30+i:50+i):10+i;}if(y>=153){if(x>=188&&x<=308)return 2;if(x>=51&&x<=171)return 1;}return 0;}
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
  Canvas c=new Canvas(backdrop);int z=mine.zone;cachedZone=z;cachedFloors=mine.floors();cachedLifts=mine.elevators;cachedRightFloors=Math.min(3,1+mine.rightWorkers/3);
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
  for(int side=0;side<2;side++){
   boolean active=side==0||mine.rightUnlocked();
   int x=side==0?8:310;
   rect(c,x,105,42,303,0xff17232d);
   rect(c,x+3,105,3,303,0xff71818a);rect(c,x+36,105,3,303,0xff71818a);
   block(c,x,66,36,39,4,active?0xff647d88:0xff41434b);
   for(int floor=0;floor<3;floor++){
    int y=218+floor*94, start=side==0?51:188;
    int floors=side==0?mine.floors():Math.min(3,1+mine.rightWorkers/3);
    boolean open=active&&floor<floors;
    rect(c,start,y-57,120,57,open?0xff20232c:0xff44353a);
    block(c,start,y,116,14,4,0xff96734c);
    if(open){
     rect(c,start,y-6,120,3,0xffaeb9bf);
     for(int j=0;j<4;j++)rect(c,start+8+j*30,y-4,5,9,0xffb99562);
     int face=side==0?154:190;
     for(int j=0;j<(side==0?3:6);j++)block(c,face+(j%2)*6,y-49+(j/2)*13,6,9,2,side==0?ORE[z]:0xff73e0df);
    }
    p.setColor(0xffe6d6bc);p.setTextSize(10);c.drawText((side==0?"L":"R")+(floor+1),start+5,y-43,p);
   }
  }
  block(c,143,62,69,46,5,0xffb88a51);block(c,138,55,79,10,5,0xffa54d36);
  rect(c,164,78,27,25,0xff49382d);p.setColor(0xffffdf91);p.setTextSize(10);c.drawText("MARKET",155,72,p);
  rect(c,48,109,264,3,0xffaeb9bf);
 }
 private void cart(Canvas c,float x,float y,boolean loaded){
  block(c,x,y-18,30,15,7,0xffc58a40);
  if(loaded)for(int i=0;i<3;i++)block(c,x+3+i*8,y-25,7,8,3,ORE[mine.zone]);
  rect(c,x+3,y-3,6,6,0xff141e27);rect(c,x+22,y-3,6,6,0xff141e27);
 }
 private void character(Canvas c,float x,float y,int id,float phase){character(c,x,y,id,phase,true);}
 private void character(Canvas c,float x,float y,int id,float phase,boolean mining){
  int i=id%4;float swing=(float)Math.sin(phase)*3;
  block(c,x-9,y-36,18,17,5,SKIN[i]);
  rect(c,x-9,y-36,18,4,HAIR[i]);
  rect(c,x-6,y-29,3,3,0xff20232a);rect(c,x+3,y-29,3,3,0xff20232a);
  rect(c,x-3,y-23,6,2,HAIR[i]);
  block(c,x-11,y-40,22,5,5,SHIRT[i]);
  block(c,x-8,y-18,16,13,5,SHIRT[i]);
  block(c,x-8,y-5,6,7,3,0xff334452);block(c,x+2,y-5,6,7,3,0xff334452);
  block(c,x+10,y-18+swing,5,12,3,SKIN[i]);
  if(mining){block(c,x+15,y-24+swing,3,19,2,0xffa67b4c);block(c,x+10,y-25+swing,16,4,3,0xffb7c8ce);}
 }
 @Override protected void onDraw(Canvas c){
  super.onDraw(c);long now=SystemClock.uptimeMillis();float t=(now%60000)/1000f;
  if(backdrop==null||cachedZone!=mine.zone||cachedFloors!=mine.floors()||cachedLifts!=mine.elevators||cachedRightFloors!=Math.min(3,1+mine.rightWorkers/3))buildBackdrop();
  c.save();float scale=viewScale();if(scale<=0){c.restore();return;}
  c.scale(scale,scale);c.translate(0,-scroll);
  c.drawBitmap(backdrop,0,0,null);
  for(int side=0;side<2;side++){
   if(side==1&&!mine.rightUnlocked())continue;
   int floors=side==0?mine.floors():Math.min(3,1+mine.rightWorkers/3);
   int workers=side==0?mine.workers:mine.rightWorkers;
   long ore=side==0?mine.ore:mine.rightOre, shaft=side==0?mine.shaft:mine.rightShaft;
   for(int i=0;i<floors;i++){
    float y=215+i*94, origin=side==0?136:224, end=side==0?55:305;
    c.save();if(side==1)c.scale(-1,1,origin,y);
    if(workers>0||now-hitAt<550)character(c,origin,y,(mine.character+i+side)%4,t*5+i);c.restore();
    if(ore>0||shaft>0){
     float phase=(t+i*2.7f+side*2)%10f;
     float f=phase<5?phase/5f:(10-phase)/5f;
     float x=origin+(end-origin)*f;
     c.save();c.translate(x,y);if(side==1)c.scale(-1,1);
     c.scale(.72f,.72f);cart(c,-15,-3,phase<5&&ore>0);character(c,20,-3,(mine.character+i+1)%4,t*6,false);c.restore();
    }
   }
   float cycle=(t+side*6)%12f,bottom=215+(floors-1)*94;
   if(shaft==0)cycle=6;
   float liftY=cycle<6?bottom+(108-bottom)*cycle/6f:108+(bottom-108)*(cycle-6)/6f;
   float lx=side==0?10:312;
   block(c,lx,liftY,34,6,3,0xff8a969d);
   c.save();c.translate(lx+17,liftY);c.scale(.7f,.7f);character(c,0,0,(mine.character+side+1)%4,0,false);c.restore();
   if(cycle<6&&shaft>0)block(c,lx,liftY-13,10,10,3,ORE[mine.zone]);
   float delivery=(mine.transit>0||mine.processed>0)?(t+6+side*3)%12f:0, progress=delivery<6?delivery/6f:(12-delivery)/6f;
   float surfaceX=side==0?48+progress*85:312-progress*85;
   c.save();c.translate(surfaceX,106);if(side==1)c.scale(-1,1);c.scale(.7f,.7f);
   cart(c,-12,0,delivery<6&&(mine.transit>0||mine.processed>0));character(c,-20,0,(mine.character+2)%4,t*6,false);c.restore();
  }
  if(!mine.rightUnlocked()){
   rect(c,190,166,116,40,0xdd24232d);p.setColor(0xffffd477);p.setTextSize(10);c.drawText(mine.fa?"جناح راست":"RIGHT WING",198,180,p);c.drawText("6250",198,196,p);
  }
  if(now-hitAt<550){float f=(now-hitAt)/550f;for(int i=0;i<8;i++){double a=i*Math.PI/4;rect(c,154+(float)Math.cos(a)*f*35,180+(float)Math.sin(a)*f*30,5*(1-f),5*(1-f),ORE[mine.zone]);}}
  for(int i=0;i<Math.min(9,mine.extraFloorCount()+1);i++){
   int y=440+i*94;rect(c,0,y,360,94,0xff302a30);rect(c,8,y+5,344,84,0xff202f35);
   com.mineempire.game.gameplay.MiningFloor f=mine.extraFloor(i);
   p.setColor(0xffffd477);p.setTextSize(15);
   if(f==null){c.drawText((mine.fa?"آزادسازی طبقه ":"Unlock floor ")+(i+2)+" | "+mine.floorUnlockCost(),22,y+48,p);continue;}
   c.drawText("L"+(i+2)+"   Lv "+f.level()+"   x"+f.workers(),20,y+23,p);
   character(c,145,y+77,i%4,(f.elapsed()+(SystemClock.uptimeMillis()%1000))*6.283185f/f.cycleMillis());
   rect(c,20,y+68,90,7,0xff48555a);rect(c,20,y+68,90f*f.elapsed()/f.cycleMillis(),7,0xffe6b94f);
   p.setColor(0xffe6d6bc);p.setTextSize(12);c.drawText("Stock "+f.stock(),20,y+44,p);rect(c,195,y+8,150,40,0xff435345);rect(c,195,y+53,150,30,0xff435345);p.setColor(0xffffdf91);c.drawText((mine.fa?"ارتقا ":"Upgrade ")+f.upgradeCost(),202,y+32,p);c.drawText((mine.fa?"استخدام ":"Hire ")+f.hireCost(),202,y+73,p);
  }
  c.restore();
  if(isShown()&&getWindowVisibility()==VISIBLE)postInvalidateOnAnimation();
 }
}
