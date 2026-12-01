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
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
 static final int BG=0xff12151e,PANEL=0xff252b3a,ACCENT=0xffa4c7ff,MUTED=0xffb7c0d0;
 static final String[] PROFILES={"ELK / Lotus · 04 F0","ELK · 00 F0","Lotus · 04 01 FF","LEDBLE · 00 01","ELK-BLEDOB · 07 FF","BJ_LED · 69 96","BJ_LED · 06 ON","Lotus · 04 F0 FF","Magic / HappyLighting · CC","Triones · CC"};
 static final String[][] POWER={
 {"7E 04 04 F0 00 01 FF 00 EF","7E 04 04 00 00 00 FF 00 EF"},
 {"7E 00 04 F0 00 01 FF 00 EF","7E 00 04 00 00 00 FF 00 EF"},
 {"7E 04 04 01 FF FF FF 00 EF","7E 04 04 00 00 00 FF 00 EF"},
 {"7E 00 04 01 00 00 00 00 EF","7E 00 04 00 00 00 FF 00 EF"},
 {"7E 07 04 FF 00 01 02 01 EF","7E 07 04 00 00 00 02 01 EF"},
 {"69 96 02 01 01","69 96 02 01 00"},
 {"69 96 06 01 01","69 96 02 01 00"},
 {"7E 04 04 F0 00 FF FF 00 EF","7E 04 04 00 00 FF FF 00 EF"},
 {"CC 23 33","CC 24 33"},
 {"CC 23 33","CC 24 33"}};
 final Handler h=new Handler(Looper.getMainLooper());
 BluetoothAdapter adapter; BluetoothLeScanner scanner; BluetoothGatt gatt;
 BluetoothGattCharacteristic channel; BluetoothDevice selected;
 final Map<String,Seen> hits=new LinkedHashMap<>(),baseline=new LinkedHashMap<>(),powered=new LinkedHashMap<>();
 final ArrayList<BluetoothGattCharacteristic> writable=new ArrayList<>();
 final StringBuilder journal=new StringBuilder();
 LinearLayout root,devices; TextView status,logView,selection,channelView; Spinner profile,writeMode;
 Button onButton,offButton; int phase=-1,pendingPhase=-1; boolean scanning,classic,ready,busy,receiverRegistered,destroyed,baselineTaken; long seq=0;
 static class Seen {BluetoothDevice d;String name,adv;int rssi,type;boolean ble; Seen(BluetoothDevice d,String name,int rssi,int type,boolean ble,String adv){this.d=d;this.name=name;this.rssi=rssi;this.type=type;this.ble=ble;this.adv=adv;}}
 int dp(float v){return (int)(getResources().getDisplayMetrics().density*v+.5f);}
 GradientDrawable bg(int color){GradientDrawable a=new GradientDrawable();a.setColor(color);a.setCornerRadius(dp(10));return a;}
 TextView t(String s,int size,int color){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);return v;}
 LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 void add(LinearLayout l,View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(8);l.addView(v,p);}
 Button b(String s,Runnable fn){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackground(bg(PANEL));b.setMinHeight(dp(48));b.setOnClickListener(v->fn.run());return b;}
 void pair(Button a,Button b){LinearLayout l=new LinearLayout(this);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(54),1);p.rightMargin=dp(6);l.addView(a,p);l.addView(b,new LinearLayout.LayoutParams(0,dp(54),1));add(root,l);}
 void section(String s){TextView v=t(s,19,Color.WHITE);v.setTypeface(null,Typeface.BOLD);v.setPadding(0,dp(14),0,dp(4));add(root,v);}
 void state(String s){status.setText(s);log(s);}
 void log(String s){if(journal.length()>60000)journal.delete(0,Math.min(15000,journal.length()));journal.append(new java.text.SimpleDateFormat("HH:mm:ss",Locale.ROOT).format(new Date())).append("  ").append(s).append('\n');if(logView!=null)logView.setText(journal.toString());}
 @Override public void onCreate(Bundle saved){super.onCreate(saved);BluetoothManager m=(BluetoothManager)getSystemService(BLUETOOTH_SERVICE);adapter=m==null?null:m.getAdapter();getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
 ScrollView sv=new ScrollView(this);sv.setBackgroundColor(BG);root=col();root.setPadding(dp(16),dp(16),dp(16),dp(24));sv.addView(root);setContentView(sv);
 TextView title=t("PRISM / BLE TEST",28,Color.WHITE);title.setTypeface(null,Typeface.BOLD);add(root,title);
 add(root,t("Диагностика контроллера подсветки · v1.1",14,MUTED));
 status=t("Не подключено",15,ACCENT);add(root,status);
 section("1. Найти именно свою ленту");
 add(root,t("Закрой Lotus Lantern. Полностью отключи питание ленты (не кнопкой в приложении), затем нажми A. После окончания поиска подай питание, подожди 3 секунды и нажми B.",14,MUTED));
 add(root,b("A · Лента без питания: сканировать",()->request(0)));add(root,b("B · Лента с питанием: сканировать",()->request(1)));
 pair(b("Обычный BLE-поиск",()->request(2)),b("Classic Bluetooth",()->request(3)));add(root,b("Настройки геолокации (для старых Android)",()->startActivity(new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS))));
 add(root,b("Остановить поиск",()->finishScan(true)));
 devices=col();add(root,devices);
 section("2. Подключить найденный модуль");selection=t("Выбери устройство из списка выше. Подключай только свою подсветку.",14,MUTED);add(root,selection);
 pair(b("Подключить BLE",this::connect),b("Отключить",()->{closeGatt();state("Отключено");}));
 channelView=t("Канал записи не выбран",14,MUTED);add(root,channelView);add(root,b("Выбрать GATT-канал записи",this::pickChannel));
 profile=new Spinner(this);profile.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,PROFILES));add(root,profile);
 writeMode=new Spinner(this);writeMode.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Запись: авто","Запись: с ответом","Запись: без ответа"}));add(root,writeMode);
 section("3. Проверка питания");
 add(root,t("Выбери протокол, нажми выключить или включить. Проверь свет глазами: успешная запись BLE не гарантирует реакцию ленты.",14,MUTED));
 onButton=b("ВКЛЮЧИТЬ",()->send(true));offButton=b("ВЫКЛЮЧИТЬ",()->send(false));pair(onButton,offButton);buttons();
 pair(b("Лента отреагировала",()->log("ПОЛЬЗОВАТЕЛЬ: лента отреагировала; профиль="+PROFILES[profile.getSelectedItemPosition()])),b("Нет реакции",()->log("ПОЛЬЗОВАТЕЛЬ: нет реакции; профиль="+PROFILES[profile.getSelectedItemPosition()])));
 section("4. Диагностика");
 pair(b("Копировать журнал",this::copy),b("Очистить журнал",()->{journal.setLength(0);log("Журнал очищен");}));
 logView=t("",12,MUTED);logView.setTextIsSelectable(true);add(root,logView);log("Android "+Build.VERSION.RELEASE+" / SDK "+Build.VERSION.SDK_INT+"; Bluetooth diagnostics; данные локальные.");
 IntentFilter f=new IntentFilter();f.addAction(BluetoothDevice.ACTION_FOUND);f.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);if(Build.VERSION.SDK_INT>=33)registerReceiver(classicReceiver,f,Context.RECEIVER_EXPORTED);else registerReceiver(classicReceiver,f);receiverRegistered=true;
 }
 String[] perms(){return Build.VERSION.SDK_INT>=31?new String[]{Manifest.permission.BLUETOOTH_SCAN,Manifest.permission.BLUETOOTH_CONNECT}:new String[]{Manifest.permission.ACCESS_FINE_LOCATION};}
 boolean allowed(){for(String p:perms())if(checkSelfPermission(p)!=PackageManager.PERMISSION_GRANTED)return false;return true;}
 void request(int n){if(n==1&&!baselineTaken){log("Снимок A пуст или не создан: сравнение может быть неточным.");}pendingPhase=n;if(!allowed()){requestPermissions(perms(),10);return;}if(adapter==null){state("Bluetooth недоступен");return;}if(!adapter.isEnabled()){try{startActivityForResult(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE),11);}catch(Exception e){state("Включи Bluetooth в настройках");}return;}logEnvironment();startScan(n);}
 void logEnvironment(){try{android.location.LocationManager lm=(android.location.LocationManager)getSystemService(LOCATION_SERVICE);boolean loc=lm!=null&&(Build.VERSION.SDK_INT>=28?lm.isLocationEnabled():lm.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER)||lm.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER));log("Bluetooth="+adapter.isEnabled()+" permissions="+allowed()+" locationEnabled="+loc+" BLE="+getPackageManager().hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE));if(Build.VERSION.SDK_INT<31&&!loc)Toast.makeText(this,"Для BLE на Android 6–11 включи геолокацию",Toast.LENGTH_LONG).show();}catch(Exception e){log("Environment check: "+e);}}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] v){super.onRequestPermissionsResult(r,p,v);if(r==10&&allowed()&&pendingPhase>=0)request(pendingPhase);else if(r==10)state("Разрешение Bluetooth не выдано");}
 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==11&&c==RESULT_OK&&pendingPhase>=0)request(pendingPhase);}
 void startScan(int n){finishScan(false);closeGatt();phase=n;pendingPhase=-1;hits.clear();devices.removeAllViews();scanning=true;classic=n==3;state("Сканирование "+(classic?"Classic":n==0?"A / без питания":n==1?"B / с питанием":"BLE")+"…");try{if(classic){if(!adapter.startDiscovery())throw new IllegalStateException("startDiscovery=false");}else{scanner=adapter.getBluetoothLeScanner();if(scanner==null)throw new IllegalStateException("BLE scanner=null");scanner.startScan(Collections.emptyList(),new ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).setReportDelay(0).build(),scanCb);log("BLE scan started; unfiltered, low latency");}h.postDelayed(timeout,22000);}catch(Exception e){state("Ошибка поиска: "+e);finishScan(false);}}
 final Runnable timeout=()->finishScan(true);
 final ScanCallback scanCb=new ScanCallback(){@Override public void onScanResult(int type,ScanResult r){h.post(()->{if(!scanning||classic)return;ScanRecord rec=r.getScanRecord();String name=rec==null?null:rec.getDeviceName();String adv=rec==null?"":hex(rec.getBytes());record(r.getDevice(),name,r.getRssi(),true,adv);});} @Override public void onBatchScanResults(java.util.List<ScanResult> results){for(ScanResult r:results)onScanResult(0,r);}@Override public void onScanFailed(int code){h.post(()->{state("BLE ошибка "+code+(code==6?" · слишком частые запросы, повтори позже":""));finishScan(false);});}};
 final BroadcastReceiver classicReceiver=new BroadcastReceiver(){@Override public void onReceive(Context c,Intent i){if(!scanning||!classic)return;if(BluetoothDevice.ACTION_FOUND.equals(i.getAction())){BluetoothDevice d=i.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);if(d!=null)record(d,i.getStringExtra(BluetoothDevice.EXTRA_NAME),i.getShortExtra(BluetoothDevice.EXTRA_RSSI,Short.MIN_VALUE),false,"");}else if(BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(i.getAction()))finishScan(true);}};
 void record(BluetoothDevice d,String name,int rssi,boolean ble,String adv){try{if(name==null)name=d.getName();String addr=d.getAddress();Seen prior=hits.get(addr);if(name==null)name=prior==null?"Без имени":prior.name;hits.put(addr,new Seen(d,name,rssi,d.getType(),ble,adv));status.setText("Найдено "+hits.size()+" устройств • "+(classic?"Classic":"BLE"));}catch(Exception e){log("Ошибка записи объявления "+e);}}
 void finishScan(boolean keep){if(!scanning)return;scanning=false;h.removeCallbacks(timeout);try{if(classic)adapter.cancelDiscovery();else if(scanner!=null)scanner.stopScan(scanCb);}catch(Exception e){log("Ошибка остановки "+e);}if(!keep)return;if(phase==0){baseline.clear();baseline.putAll(hits);baselineTaken=true;}else if(phase==1){powered.clear();powered.putAll(hits);}state("Поиск завершён: "+hits.size()+" устройств. "+(phase==0?"Подай питание и запусти B.":"Выбери свою ленту."));render();}
 String typeName(Seen s){return s.type==BluetoothDevice.DEVICE_TYPE_DUAL?"Dual":s.type==BluetoothDevice.DEVICE_TYPE_CLASSIC?"Classic":s.type==BluetoothDevice.DEVICE_TYPE_LE?"BLE":s.ble?"BLE (обнаружен)":"Classic (обнаружен)";}
 void render(){devices.removeAllViews();ArrayList<Seen> sorted=new ArrayList<>(hits.values());sorted.sort((a,b)->{if(phase==1){int x=Boolean.compare(baseline.containsKey(a.d.getAddress()),baseline.containsKey(b.d.getAddress()));if(x!=0)return x;}return Integer.compare(b.rssi,a.rssi);});int idx=0;for(Seen s:sorted){String addr=s.d.getAddress();boolean candidate=phase==1&&!baseline.containsKey(addr);String label=(candidate?"★ НОВОЕ · ":"")+s.name+" · "+s.rssi+" dBm\n"+addr+" · "+typeName(s);Button v=b(label,()->{selected=s.d;selection.setText("Выбрано: "+label);log("Выбран "+label.replace('\n',' ')+" adv="+s.adv);});add(devices,v);log("SCAN "+(++idx)+" "+label.replace('\n',' ')+" adv="+s.adv);}if(sorted.isEmpty()){add(devices,t("Ничего не найдено. Убедись, что Bluetooth включён, Lotus Lantern остановлен, лента под питанием. На Android 6–11 включи геолокацию. Попробуй обычный BLE-поиск после выключения и включения Bluetooth.",14,MUTED));log("SCAN EMPTY: no callbacks received.");}}
 void buttons(){if(onButton!=null){onButton.setEnabled(ready&&!busy);offButton.setEnabled(ready&&!busy);}}
 void closeGatt(){seq++;ready=false;busy=false;channel=null;writable.clear();BluetoothGatt old=gatt;gatt=null;if(old!=null)try{old.disconnect();old.close();}catch(Exception ignored){}if(channelView!=null)channelView.setText("Канал записи не выбран");buttons();}
 void connect(){if(!allowed()||selected==null){state("Сначала выбери свою ленту из списка");return;}finishScan(false);closeGatt();try{state("Соединение с "+selected.getAddress());gatt=selected.connectGatt(this,false,cb,BluetoothDevice.TRANSPORT_LE);if(gatt==null){state("connectGatt вернул null");return;}BluetoothGatt current=gatt;h.postDelayed(()->{if(gatt==current&&!ready&&writable.isEmpty()){state("Тайм-аут BLE / нет каналов записи");closeGatt();}},18000);}catch(Exception e){state("Ошибка соединения "+e);}}
 final BluetoothGattCallback cb=new BluetoothGattCallback(){
 @Override public void onConnectionStateChange(BluetoothGatt g,int code,int st){h.post(()->{if(g!=gatt)return;log("GATT status="+code+" state="+st);if(code==0&&st==BluetoothProfile.STATE_CONNECTED){state("BLE соединение установлено; поиск сервисов");h.postDelayed(()->{if(g==gatt)try{if(!g.discoverServices())state("discoverServices=false");}catch(Exception e){state("Ошибка GATT "+e);}},750);}else if(st==BluetoothProfile.STATE_DISCONNECTED||code!=0){closeGatt();state("BLE отключено; код "+code);}});}
 @Override public void onServicesDiscovered(BluetoothGatt g,int code){h.post(()->{if(g!=gatt)return;log("Discover status="+code);if(code!=0){state("Ошибка GATT "+code);return;}writable.clear();for(BluetoothGattService s:g.getServices()){log("SERVICE "+s.getUuid());for(BluetoothGattCharacteristic c:s.getCharacteristics()){int p=c.getProperties();log("  CHAR "+c.getUuid()+" props=0x"+Integer.toHexString(p)+((p&8)!=0?" WRITE":"")+((p&4)!=0?" WRITE_NO_RESPONSE":"")+((p&16)!=0?" NOTIFY":""));if((p&12)!=0)writable.add(c);}}state("GATT: "+g.getServices().size()+" сервисов, "+writable.size()+" каналов записи");for(String id:new String[]{"fff3","ffe9","ffe1","ee01","fff4"}){for(BluetoothGattCharacteristic c:writable)if(c.getUuid().toString().startsWith("0000"+id)){setChannel(c);return;}}if(!writable.isEmpty())channelView.setText("Выбери канал вручную");});}
 @Override public void onCharacteristicWrite(BluetoothGatt g,BluetoothGattCharacteristic c,int code){h.post(()->{if(g!=gatt)return;log("WRITE CALLBACK "+c.getUuid()+" status="+code+" (не подтверждает реакцию света)");});}};
 void setChannel(BluetoothGattCharacteristic c){if(busy)return;channel=c;ready=true;channelView.setText("Канал: "+c.getUuid()+"\nСервис: "+c.getService().getUuid());log("Выбран канал "+c.getUuid());buttons();}
 void pickChannel(){if(busy||writable.isEmpty()){state("Нет доступных каналов или отправка ещё идёт");return;}String[] labels=new String[writable.size()];for(int i=0;i<labels.length;i++)labels[i]=writable.get(i).getUuid()+" / "+Integer.toHexString(writable.get(i).getProperties());new AlertDialog.Builder(this).setTitle("Канал записи").setItems(labels,(d,i)->setChannel(writable.get(i))).setNegativeButton("Отмена",null).show();}
 static byte[] parse(String s){String[] a=s.split(" ");byte[] b=new byte[a.length];for(int i=0;i<a.length;i++)b[i]=(byte)Integer.parseInt(a[i],16);return b;}
 static String hex(byte[] b){if(b==null)return "";StringBuilder s=new StringBuilder();for(byte v:b)s.append(String.format(Locale.ROOT,"%02X ",v&255));return s.toString().trim();}
 @SuppressWarnings("deprecation") void send(boolean on){if(!ready||busy||gatt==null||channel==null)return;int n=profile.getSelectedItemPosition(),pref=writeMode.getSelectedItemPosition(),p=channel.getProperties();boolean ack=(p&8)!=0,noack=(p&4)!=0;int mode=pref==1?BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT:pref==2?BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE:noack?BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE:BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT;if((mode==2&&!ack)||(mode==1&&!noack)){state("Выбранный способ записи не поддерживается каналом");return;}byte[] b=parse(POWER[n][on?0:1]);busy=true;buttons();long ticket=++seq;try{log("TX "+(on?"ON":"OFF")+" profile="+PROFILES[n]+" mode="+mode+" "+hex(b));int code;if(Build.VERSION.SDK_INT>=33)code=gatt.writeCharacteristic(channel,b,mode);else{channel.setWriteType(mode);channel.setValue(b);code=gatt.writeCharacteristic(channel)?0:-1;}log("Android write result="+code+" (0 = принято стеком)");}catch(Exception e){log("TX ERROR "+e);}h.postDelayed(()->{if(ticket==seq){busy=false;buttons();}},1200);}
 void copy(){String s=journal.toString();android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(cm!=null){cm.setPrimaryClip(ClipData.newPlainText("Prism BLE Test",s));Toast.makeText(this,"Журнал скопирован. Проверь имена/адреса перед отправкой.",Toast.LENGTH_LONG).show();}}
 @Override protected void onDestroy(){destroyed=true;finishScan(false);closeGatt();h.removeCallbacksAndMessages(null);if(receiverRegistered)try{unregisterReceiver(classicReceiver);}catch(Exception ignored){}super.onDestroy();}
}