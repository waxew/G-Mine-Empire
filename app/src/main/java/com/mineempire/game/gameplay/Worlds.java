package com.mineempire.game.gameplay;
/** فهرست جهان ها؛ دو جهان اولیه قابل بازی هستند. */
public final class Worlds {
 private Worlds(){}
 public static final String[] EN={"Mainland","Golden desert","Frozen frontier","Volcanic realm","Ocean depths","Beyond Earth"};
 public static final String[] FA={"سرزمین آغازین","صحرای طلایی","قاره یخبندان","قلمرو آتش","اعماق اقیانوس","فراتر از زمین"};
 public static final String[] RES_EN={"Copper, silver, gold, platinum, diamond","Ruby, topaz, emerald","Ice crystals","Obsidian, titanium","Ocean treasures","Asteroid minerals"};
 public static final String[] RES_FA={"مس، نقره، طلا، پلاتین، الماس","یاقوت، توپاز، زمرد","کریستال یخی","ابسیدین، تیتانیوم","گنجینه دریایی","مواد معدنی سیارکی"};
 public static boolean playable(int id){return id==0||id==1;}
}
