package com.prismled.control;
final class Engine {
 static final int WHITE=0xffffff, BLUE=0x0000ff, RED=0xff0000;
 static final int[] FLAG={WHITE,BLUE,RED};
 static final int[] RAINBOW={RED,0xff8000,0xffff00,0x00ff00,0x00ffff,BLUE,0xff00ff};
 static final String[] MODES={"Постоянный цвет","Радуга","RGB перелив","Закат","Океан","Аврора","Лава","Неон","Мята","Розовый рассвет","Свеча","Космос","Ледяной свет","Дыхание","Золотое сияние","Флаг России — плавно","Флаг России — по очереди","Смена цветов","Пастель","Лес","Сумерки","Музыка — громкость","Музыка — бас","Музыка — цветовой спектр","Музыка — ритм"};
 static byte[] frame(int variant,int... data){byte[] b=new byte[9];b[0]=0x7e;b[8]=(byte)0xef;for(int i=0;i<data.length&&i<6;i++)b[i+2]=(byte)data[i];b[1]=(byte)(variant==1?0:(data[0]==5?7:4));if(variant==0&&data[0]==5)b[7]=0x10;return b;}
 static byte[] color(int rgb,int variant){if(variant==3)return new byte[]{0x69,(byte)0x96,5,2,(byte)(rgb>>16),(byte)(rgb>>8),(byte)rgb};byte[] b=frame(variant,5,3,rgb>>16&255,rgb>>8&255,rgb&255);if(variant==2)b[7]=0x10;if(variant==4)b[7]=0x0a;return b;}
 static byte[] power(boolean on,int variant){if(variant==3)return new byte[]{0x69,(byte)0x96,2,1,(byte)(on?1:0)};return frame(variant,4,on?(variant==2?1:0xf0):0,0,on?1:0,255);}
 static byte[] brightness(int n,int variant){if(variant==3)return null;return variant==2?frame(variant,1,Math.max(0,Math.min(100,n)),3,255,255):frame(variant,1,Math.max(0,Math.min(100,n)));}
 static final String[] NATIVE={"Автоматический цикл","Симфония","Цветная энергия","Разноцветные скачки","RGB — скачки","Жёлтый / синий / фиолетовый — скачки","7 цветов — строб","RGB — строб","Жёлтый / фиолетовый / синий — строб","7 цветов — градиент","Красный / жёлтый — градиент","Красный / фиолетовый — градиент","Зелёный — градиент","Зелёный / жёлтый — градиент","Синий / фиолетовый — градиент","Красный — бегущий свет","Зелёный — бегущий свет","Синий — бегущий свет","Жёлтый — бегущий свет","Бирюзовый — бегущий свет","Фиолетовый — бегущий свет","Белый — бегущий свет","Разноцветная погоня","RGB — погоня","Жёлтый / бирюзовый / фиолетовый — погоня","Разноцветное колыхание","RGB — колыхание","Жёлтый / бирюзовый / фиолетовый — колыхание","Разноцветная заливка","RGB — заливка","Жёлтый / бирюзовый / фиолетовый — заливка","Разноцветная встречная заливка","RGB — встречная заливка","Жёлтый / бирюзовый / фиолетовый — встречная заливка","7 цветов — раскрытие","RGB — раскрытие","Жёлтый / бирюзовый / фиолетовый — раскрытие","Красный — раскрытие","Зелёный — раскрытие","Синий — раскрытие","Жёлтый — раскрытие","Бирюзовый — раскрытие","Фиолетовый — раскрытие","Белый — раскрытие","7 цветов — свет / тень","Синий / красный / зелёный — свет / тень","Фиолетовый / зелёный / жёлтый — свет / тень","6 цветов — свет / тень: Красный","6 цветов — свет / тень: Зелёный","6 цветов — свет / тень: Синий","6 цветов — свет / тень: Бирюзовый","6 цветов — свет / тень: Жёлтый","6 цветов — свет / тень: Фиолетовый","6 цветов — свет / тень: Белый","7 цветов — поток","Синий / зелёный / красный — поток","Фиолетовый / зелёный / жёлтый — поток","Красный / зелёный — поток","Зелёный / синий — поток","Жёлтый / синий — поток","Жёлтый / бирюзовый — поток","Синий / фиолетовый — поток","Чёрный / белый — поток","Белый / красный / белый — поток","Белый / зелёный / белый — поток","Белый / синий / белый — поток","Белый / жёлтый / белый — поток","Белый / зелёный (вариант) / белый — поток","Белый / фиолетовый / белый — поток","Красный / белый — поток","Зелёный / белый — поток","Синий / белый — поток","Жёлтый / белый — поток","Синий (вариант) / белый — поток","Фиолетовый / белый — поток","7 цветов — шлейф","Красный — шлейф","Зелёный — шлейф","Синий — шлейф","Жёлтый — шлейф","Бирюзовый — шлейф","Фиолетовый — шлейф","Белый — шлейф","Красный — бег","Зелёный — бег","Синий — бег","Жёлтый — бег","Бирюзовый — бег","Фиолетовый — бег","Белый — бег","7 цветов — бег","Синий / зелёный / красный — бег","Фиолетовый / бирюзовый / жёлтый — бег","Синий / фиолетовый / бирюзовый / жёлтый — бег","Синий / зелёный / бирюзовый / жёлтый — бег","Красная точка на белом","Зелёная точка на красном","Синяя точка на зелёном","Жёлтая точка на синем","Синяя точка на жёлтом","Фиолетовая точка на синем","Белая точка на фиолетовом","Белая точка на красном","7 цветов на красном фоне","7 цветов на зелёном фоне","7 цветов на синем фоне","7 цветов на жёлтом фоне","7 цветов на зелёном (вариант) фоне","7 цветов на фиолетовом фоне","7 цветов на белом фоне","Зелёная точка на синем","Зелёная точка на красном","Красная точка на синем","Синяя точка на жёлтом","Жёлтая точка на фиолетовом","Белая точка на жёлтом","Жёлтая точка на белом"};
 static final String[] ORDERS={"RGB","RBG","GRB","GBR","BRG","BGR"};
 static int reorder(int rgb,int order){String p=ORDERS[Math.max(0,Math.min(5,order))];int[] c={rgb>>16&255,rgb>>8&255,rgb&255};return c["RGB".indexOf(p.charAt(0))]<<16|c["RGB".indexOf(p.charAt(1))]<<8|c["RGB".indexOf(p.charAt(2))];}
 static int orderFromObservation(String observed){for(int i=0;i<ORDERS.length;i++)if(ORDERS[i].equals(observed))return i;return -1;}
 static byte[] mrPower(boolean on,boolean reversed){return new byte[]{(byte)0xbc,1,1,(byte)(on!=reversed?1:0),0x55};}
 static byte[] mrColor(int rgb,int order){int c=reorder(rgb,order);double r=(c>>16&255)/255.0,g=(c>>8&255)/255.0,b=(c&255)/255.0;double max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b)),delta=max-min,h=0;if(delta>0){if(max==r)h=60*((g-b)/delta);else if(max==g)h=60*(2+(b-r)/delta);else h=60*(4+(r-g)/delta);if(h<0)h+=360;}int hue=((int)Math.round(h))%360,sat=max==0?0:(int)Math.round(delta/max*1000);return new byte[]{(byte)0xbc,4,6,(byte)(hue>>8),(byte)hue,(byte)(sat>>8),(byte)sat,0,0,0x55};}
 static int mrLevel(int rgb){return (int)Math.round(1000*Math.max(rgb>>16&255,Math.max(rgb>>8&255,rgb&255))/255.0);}
 static byte[] mrBrightness(int n){n=Math.max(0,Math.min(1000,n));return new byte[]{(byte)0xbc,5,6,(byte)(n>>8),(byte)n,0,0,0,0,0x55};}
 static byte[] mrEffect(int n){if(n<1||n>117)throw new IllegalArgumentException("effect");return new byte[]{(byte)0xbc,6,2,(byte)(n/255),(byte)(n%255),0x55};}
 static byte[] mrSpeed(int n){return new byte[]{(byte)0xbc,8,1,(byte)Math.max(0,Math.min(100,n)),0x55};}
 static byte[] mrDirection(boolean forward){return new byte[]{(byte)0xbc,7,1,(byte)(forward?1:0),0x55};}
 static byte[] mrMic(boolean enable){return new byte[]{(byte)0xbc,15,1,(byte)(enable?1:0),0x55};}
 static byte[] mrMicMode(int n){return new byte[]{(byte)0xbc,17,1,(byte)Math.max(1,Math.min(4,n)),0x55};}
 static int normalizeLevel(int rgb){int max=Math.max(rgb>>16&255,Math.max(rgb>>8&255,rgb&255));if(max==0)return 0;return ((rgb>>16&255)*255/max)<<16|((rgb>>8&255)*255/max)<<8|(rgb&255)*255/max;}
 static int mix(int a,int b,double f){f=clamp(f);int c=0;for(int shift=0;shift<=16;shift+=8)c|=((int)Math.round(((a>>shift)&255)*(1-f)+((b>>shift)&255)*f))<<shift;return c;}
 static int scale(int a,double f){return mix(0,a,f);}
 static double clamp(double x){return Math.max(0,Math.min(1,x));}
 static int cycle(int[] p,double t,boolean smooth){double v=((t%p.length)+p.length)%p.length;int i=(int)v;return smooth?mix(p[i],p[(i+1)%p.length],v-i):p[i];}
 static int effect(int mode,int base,double t,double volume,double bass,double beat){switch(mode){
 case 0:return base;case 1:return normalizeLevel(cycle(RAINBOW,t,true));case 2:return normalizeLevel(cycle(new int[]{RED,0x00ff00,BLUE},t,true));
 case 3:return cycle(new int[]{0xff4500,0xffa000,0xff2366,0x6b20ae},t,true);
 case 4:return cycle(new int[]{0x0055ff,0x00ddcc,0x006699},t,true);
 case 5:return cycle(new int[]{0x00ff99,0x5522ff,0x00aaff},t,true);
 case 6:return cycle(new int[]{0x660000,0xff2200,0xffa000},t,true);
 case 7:return cycle(new int[]{0xff00ff,0x00ffff,0x4422ff},t,true);
 case 8:return cycle(new int[]{0x00ff88,0x88ffdd,0x008877},t,true);
 case 9:return cycle(new int[]{0xff4477,0xffaadd,0xffc080},t,true);
 case 10:return scale(0xffa030,0.78+0.13*Math.sin(t*5)+0.08*Math.sin(t*11));
 case 11:return cycle(new int[]{0x120060,0x5500aa,0x003399},t,true);
 case 12:return cycle(new int[]{0xaaddff,0x2277ff,WHITE},t,true);
 case 13:return scale(base,0.18+0.82*(1+Math.sin(t*Math.PI))/2);
 case 14:return cycle(new int[]{0xffa000,0xffdd55,0xff6600},t,true);
 case 15:return normalizeLevel(cycle(FLAG,t,true));case 16:return cycle(FLAG,t,false);case 17:return cycle(RAINBOW,t,false);
 case 18:return cycle(new int[]{0xffaacc,0xaaffdd,0xaaccff,0xffdd99},t,true);
 case 19:return cycle(new int[]{0x115522,0x00aa44,0x99bb22},t,true);
 case 20:return cycle(new int[]{0x332266,0x993366,0x114477},t,true);
 case 21:return scale(base,0.08+0.92*volume);case 22:return scale(base,0.08+0.92*bass);
 case 23:return scale(cycle(RAINBOW,volume*6,true),0.15+0.85*volume);
 case 24:return scale(cycle(RAINBOW,t,true),0.15+0.85*beat);default:return base;}}
}