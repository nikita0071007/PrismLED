package com.prismled.control;
import android.Manifest;
import android.app.*;
import android.bluetooth.*;
import android.bluetooth.le.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private final Handler h=new Handler(Looper.getMainLooper());
    private BluetoothAdapter adapter; private BluetoothGatt gatt; private BluetoothGattCharacteristic out;
    private BluetoothLeScanner scanner; private boolean scanning, busy, on=true, foreground; private int writeType, writePreference=0, sent=0; private Spinner orderSpinner; private int order=0; private boolean reversed=false,calibrating=false; private byte[] lastColor,latestBrightness; private int lastLevel=-1; private TextView diagnostic; private String deviceName="", lastPacket="", details=""; private final ArrayList<BluetoothGattCharacteristic> writable=new ArrayList<>();
    private final LinkedHashMap<String,BluetoothDevice> found=new LinkedHashMap<>();
    private final ArrayDeque<byte[]> commands=new ArrayDeque<>(); private byte[] latest; private int last=-1;
    private SeekBar hueBar,satBar; private TextView status, preview, modeText, audioText; private LinearLayout root, devices; private Button power;
    private int hue=265,saturation=100,brightness=75,speed=45,sensitivity=65,mode=0,variant=0,nativeEffect=0,nativeMic=0; private boolean forward=true,preferBrightness=false; private int sentNativeLevel=-1;
    private long start=0; private volatile int audioGeneration; private volatile double volume,bass,beat; private AudioRecord recorder;
    private static final int BG=0xff10121a, PANEL=0xff212535, MUTED=0xffb0b9ce, ACCENT=0xffa99aff;
    private int dp(float n){return (int)(getResources().getDisplayMetrics().density*n+.5f);}
    private GradientDrawable bg(int c,int radius){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(radius));return d;}
    private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
    private LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private void section(String s){TextView t=text(s,19,Color.WHITE);t.setTypeface(null,Typeface.BOLD);t.setPadding(0,dp(20),0,dp(8));root.addView(t);}
    private Button button(String s,Runnable action){Button b=new Button(this);b.setAllCaps(false);b.setText(s);b.setTextColor(Color.WHITE);b.setTextSize(15);b.setBackground(bg(PANEL,12));b.setOnClickListener(v->action.run());return b;}
    private void add(LinearLayout l,View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(8);l.addView(v,p);}
    private void pair(LinearLayout l,Button a,Button b){LinearLayout r=row();LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(50),1);p.rightMargin=dp(5);r.addView(a,p);r.addView(b,new LinearLayout.LayoutParams(0,dp(50),1));add(l,r);}
    interface Change{void set(int n);}
    private SeekBar slider(String name,int max,int value,Change f){TextView label=text(name+"  ·  "+value,14,MUTED);add(root,label);SeekBar s=new SeekBar(this);s.setMax(max);s.setProgress(value);s.setProgressTintList(android.content.res.ColorStateList.valueOf(ACCENT));s.setThumbTintList(android.content.res.ColorStateList.valueOf(ACCENT));s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int n,boolean user){label.setText(name+"  ·  "+n);if(user)f.set(n);} public void onStartTrackingTouch(SeekBar b){} public void onStopTrackingTouch(SeekBar b){}});add(root,s);return s;}
    @Override public void onCreate(Bundle saved){super.onCreate(saved);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);BluetoothManager m=(BluetoothManager)getSystemService(BLUETOOTH_SERVICE);adapter=m==null?null:m.getAdapter();
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);root=col();root.setPadding(dp(20),dp(20),dp(20),dp(28));scroll.addView(root);setContentView(scroll);
        if(Build.VERSION.SDK_INT>=35)root.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets a=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(dp(20)+a.left,dp(20)+a.top,dp(20)+a.right,dp(28)+a.bottom);return i;});
        TextView title=text("PRISM / LED",32,Color.WHITE);title.setTypeface(null,Typeface.BOLD);add(root,title);add(root,text("MR Star / GATT--DEMO  •  v0.5",14,MUTED));
        status=text("Не подключено · доступно демо",15,ACCENT);add(root,status);pair(root,button("Найти подсветку",this::requestScan),button("Отключить",()->{stopScan();disconnect("Отключено");}));devices=col();add(root,devices);
        add(root,text("Протокол MR Star · BC / 55 · FFF0 / FFF3",13,MUTED));
        order=getPreferences(MODE_PRIVATE).getInt("colorOrder",0);if(order<0||order>=Engine.ORDERS.length)order=0;
        reversed=getPreferences(MODE_PRIVATE).getBoolean("reversePower",false);
        orderSpinner=new Spinner(this);orderSpinner.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,Engine.ORDERS));orderSpinner.setSelection(order);
        add(root,text("Порядок цветовых каналов (сохраняется на телефоне)",13,MUTED));add(root,orderSpinner);
        orderSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> a){}public void onItemSelected(AdapterView<?> a,View v,int p,long id){order=p;getPreferences(MODE_PRIVATE).edit().putInt("colorOrder",p).apply();resetFrames();refreshDiagnostic();}});
        add(root,button("Калибровка цветов · 3 шага",this::beginCalibration));
        CheckBox rev=new CheckBox(this);rev.setText("Инвертировать включение / выключение");rev.setChecked(reversed);rev.setOnCheckedChangeListener((v,checked)->{reversed=checked;getPreferences(MODE_PRIVATE).edit().putBoolean("reversePower",checked).apply();});add(root,rev);
        Spinner writes=new Spinner(this);writes.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Запись BLE: авто","Запись BLE: с ответом","Запись BLE: без ответа"}));writes.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> a){}public void onItemSelected(AdapterView<?> a,View v,int p,long id){writePreference=p;if(out!=null&&!busy){chooseWriteType();last=-1;}refreshDiagnostic();}});add(root,writes);
        pair(root,button("Тест: красный",()->testColor(0xff0000)),button("Тест: синий",()->testColor(0x0000ff)));
        diagnostic=text("Диагностика: нет соединения",12,MUTED);diagnostic.setTextIsSelectable(true);add(root,diagnostic);
        add(root,button("Копировать диагностику",()->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(cm!=null)cm.setPrimaryClip(ClipData.newPlainText("Prism LED",diagnostic.getText()));Toast.makeText(this,"Диагностика скопирована",Toast.LENGTH_SHORT).show();}));
        preview=text("  PREVIEW",14,Color.WHITE);preview.setGravity(Gravity.CENTER);preview.setHeight(dp(105));add(root,preview);power=button("Выключить",()->{on=!on;power.setText(on?"Выключить":"Включить");latest=null;latestBrightness=null;commands.clear();enqueue(Engine.mrPower(on,reversed));resetFrames();if(on)restoreNative();});add(root,power);
        section("Цвет и яркость");hueBar=slider("Оттенок",360,hue,n->{hue=n;select(0);});satBar=slider("Насыщенность",100,saturation,n->{saturation=n;select(0);});slider("Яркость, %",100,brightness,n->{brightness=n;last=-1;if(on&&(nativeEffect>0||nativeMic>0)){latestBrightness=Engine.mrBrightness(brightness*10);pump();}});
        LinearLayout sw=row();for(int c:new int[]{Color.RED,0xffff7d00,Color.YELLOW,Color.GREEN,Color.CYAN,Color.BLUE,0xffff00ff,Color.WHITE}){View v=new View(this);v.setContentDescription(String.format("Цвет #%06X",c&0xffffff));v.setBackground(bg(c,10));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(38),1);lp.rightMargin=dp(4);sw.addView(v,lp);v.setOnClickListener(w->{float[] hsv=new float[3];Color.colorToHSV(c,hsv);hue=(int)hsv[0];saturation=(int)(hsv[1]*100);hueBar.setProgress(hue);satBar.setProgress(saturation);select(0);});}add(root,sw);add(root,button("Палитра MR Star · 140 оттенков",this::showPalette));
        section("Эффекты");modeText=text(Engine.MODES[0],16,ACCENT);add(root,modeText);slider("Скорость, %",100,speed,n->{speed=n;start=SystemClock.elapsedRealtime();if(on&&nativeEffect>0){commands.removeIf(b->b.length>2&&b[1]==8);enqueue(Engine.mrSpeed(n));}});
        add(root,text("Штатные эффекты MR Star: выполняются контроллером, без постоянной отправки цветов. Доступность зависит от прошивки.",14,MUTED));
        pair(root,button("Родная радуга",()->selectNative(10)),button("Родной поток",()->selectNative(55)));
        pair(root,button("Симфония",()->selectNative(2)),button("Автоматический цикл",()->selectNative(1)));
        add(root,button("Все 117 режимов MR Star",()->{String[] items=new String[Engine.NATIVE.length];for(int i=0;i<items.length;i++)items[i]=(i+1)+" · "+Engine.NATIVE[i];new AlertDialog.Builder(this).setTitle("Эффекты MR Star").setItems(items,(d,i)->selectNative(i+1)).setNegativeButton("Отмена",null).show();}));
        CheckBox direction=new CheckBox(this);direction.setText("Прямое направление эффекта");direction.setChecked(true);direction.setOnCheckedChangeListener((v,checked)->{forward=checked;if(on&&nativeEffect>0)enqueue(Engine.mrDirection(forward));});add(root,direction);
        section("Собственные эффекты Prism");
        pair(root,button("🇷🇺 Флаг · плавно",()->select(15)),button("🇷🇺 Флаг · по очереди",()->select(16)));
        for(int i=0;i<21;i+=2){final int a=i,b2=i+1;Button x=button(Engine.MODES[a],()->select(a));if(b2<21)pair(root,x,button(Engine.MODES[b2],()->select(b2)));else add(root,x);}
        // Кнопка редактора своего режима
        add(root,button("⚙️ Настроить свой режим",this::openCustomEditor));
        section("Музыка");add(root,text("Родные режимы микрофона контроллера (если поддерживаются)",14,MUTED));pair(root,button("MR Star 1",()->selectNativeMic(1)),button("MR Star 2",()->selectNativeMic(2)));pair(root,button("MR Star 3",()->selectNativeMic(3)),button("MR Star 4",()->selectNativeMic(4)));add(root,text("Реакция на звук через микрофон. Аудио не сохраняется и не отправляется.",14,MUTED));audioText=text("Микрофон выключен",14,MUTED);add(root,audioText);slider("Чувствительность, %",100,sensitivity,n->{sensitivity=n;if(nativeMic>0&&on){commands.removeIf(b->b.length>2&&b[1]==18);enqueue(Engine.mrMicSensitivity(n));}});
        pair(root,button("Громкость",()->select(21)),button("Бас",()->select(22)));pair(root,button("Спектр цвета",()->select(23)),button("Ритм",()->select(24)));add(root,button("Остановить музыку",()->select(0)));add(root,text("Родные эффекты работают внутри контроллера. Собственные эффекты и музыка телефона работают при открытом приложении. Флаг — чередование всей ленты.",13,MUTED));
        start=SystemClock.elapsedRealtime(); }

    // Редактор пользовательского режима
    private void openCustomEditor() {
        ScrollView sc = new ScrollView(this);
        LinearLayout layout = col();
        layout.setPadding(dp(16), dp(16), dp(16), dp(16));

        for (int i = 0; i < Engine.CUSTOM_COLORS.length; i++) {
            final int idx = i;
            View colorBox = new View(this);
            colorBox.setBackground(bg(0xff000000 | Engine.CUSTOM_COLORS[i], 8));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(60));
            lp.bottomMargin = dp(12);
            layout.addView(colorBox, lp);
            colorBox.setOnClickListener(v -> showPaletteForCustom(idx, this::openCustomEditor));
            TextView label = text("Цвет " + (i + 1), 14, MUTED);
            layout.addView(label);
        }
        add(layout, button("Сохранить и применить", () -> {
            select(25);
            Toast.makeText(this, "Режим применён", Toast.LENGTH_SHORT).show();
        }));

        sc.addView(layout);
        new AlertDialog.Builder(this).setTitle("Редактор своего режима").setView(sc).setNegativeButton("Закрыть", null).show();
    }

    private void showPaletteForCustom(int index, Runnable onDone)
