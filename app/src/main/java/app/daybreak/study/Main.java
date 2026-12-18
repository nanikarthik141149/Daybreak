package app.daybreak.study;
import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.provider.Settings;
import java.util.Locale;

public class Main extends Activity {
 static final int INK=0xff103e38,PAPER=0xfffaf6eb,SUN=0xffffb26e,MINT=0xffdfece4;
 SharedPreferences p;
 LinearLayout page,quick;
 TextView title,sub,access,from,to,stop,note,custom;
 Switch toggle;
 Handler h=new Handler(Looper.getMainLooper());
 int d(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 GradientDrawable bg(int color,int r){
  GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(d(r));return g;
 }
 TextView text(LinearLayout parent,String s,int size,boolean bold){
  TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(INK);
  v.setTypeface(Typeface.create(bold?"sans-serif-medium":"sans-serif",0));
  v.setPadding(0,d(5),0,d(5));parent.addView(v);return v;
 }
 LinearLayout row(LinearLayout parent){
  LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);
  parent.addView(r,-1,-2);return r;
 }
 void stretch(View v){
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(d(2),d(4),d(2),d(4));v.setLayoutParams(lp);
 }
 TextView btn(LinearLayout parent,String s,View.OnClickListener listener){
  TextView v=text(parent,s,15,true);v.setMinHeight(d(50));v.setGravity(Gravity.CENTER);
  v.setBackground(bg(MINT,14));v.setOnClickListener(listener);v.setFocusable(true);
  if(parent.getOrientation()==0)stretch(v);else v.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));
  return v;
 }
 String time(int min){return String.format(Locale.US,"%02d:%02d",min/60,min%60);}
 void pick(String key,int value){
  new TimePickerDialog(this,(v,a,b)->{
    int m=a*60+b;
    if(m==p.getInt(key.equals("from")?"to":"from",key.equals("from")?1020:540)){
      Toast.makeText(this,"Choose different start and end times",0).show();return;
    }
    p.edit().putInt(key,m).apply();update();
  },value/60,value%60,true).show();
 }
 void duration(){
  if(!Guard.connected){setup();return;}
  long remaining=p.getLong("until",0)-System.currentTimeMillis();
  int min=remaining>0?(int)Math.min(1440,(remaining+59999)/60000):p.getInt("duration",45);
  LinearLayout group=new LinearLayout(this);group.setOrientation(1);group.setPadding(d(24),d(12),d(24),0);
  LinearLayout labels=row(group);
  stretch(text(labels,"Hours",15,true));stretch(text(labels,"Minutes",15,true));
  LinearLayout inputs=row(group);
  EditText hours=new EditText(this),minutes=new EditText(this);
  for(EditText field:new EditText[]{hours,minutes}){
   field.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
   field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(2)});
   field.setSelectAllOnFocus(true);field.setTextColor(INK);field.setTextSize(26);
   inputs.addView(field);stretch(field);
  }
  hours.setContentDescription("Hours");minutes.setContentDescription("Minutes");
  hours.setText(""+min/60);minutes.setText(""+min%60);
  TextView help=text(group,"Choose 1 minute to 24 hours. The timer starts from now.",14,false);
  AlertDialog box=new AlertDialog.Builder(this).setTitle(remaining>0?"Set remaining time":"Custom focus")
    .setView(group).setNegativeButton("Cancel",null).setPositiveButton(remaining>0?"Update timer":"Start focus",null).create();
  box.show();
  box.getButton(-1).setOnClickListener(v->{
   int total=Plan.duration(hours.getText().toString(),minutes.getText().toString());
   if(total<1){help.setText("Enter 0–24 hours and 0–59 minutes. Total must be 1 minute to 24 hours.");help.setTextColor(0xff9d3516);return;}
   if(!Guard.connected){box.dismiss();setup();return;}
   p.edit().putInt("duration",total).putLong("until",System.currentTimeMillis()+total*60000L).apply();
   box.dismiss();update();
  });
 }
 void setup(){
  new AlertDialog.Builder(this).setTitle("Connect Daybreak")
   .setMessage("Daybreak uses Accessibility to check which app opens and send you Home when a blocked app opens during focus hours. It does not retrieve screen contents, save app history or send data online.\n\nIn Accessibility, find Daybreak under Installed apps or Downloaded apps and turn it on. You can turn it off there anytime.")
   .setNegativeButton("Cancel",null).setPositiveButton("Open settings",(a,b)->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))).show();
 }
 public void onCreate(Bundle state){
  super.onCreate(state);p=getSharedPreferences("plan",0);
  ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(PAPER);
  scroll.setOnApplyWindowInsetsListener((v,i)->{
   v.setPadding(0,i.getSystemWindowInsetTop(),0,i.getSystemWindowInsetBottom());return i;
  });
  getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
  page=new LinearLayout(this);page.setOrientation(1);
  int x=Math.max(d(16),(getResources().getDisplayMetrics().widthPixels-d(540))/2);
  page.setPadding(x,d(12),x,d(36));scroll.addView(page);setContentView(scroll);
  TextView brand=text(page,"◒  Daybreak",27,true);brand.setTypeface(Typeface.SERIF,1);brand.setPadding(0,d(8),0,d(16));
  LinearLayout hero=new LinearLayout(this);hero.setOrientation(1);hero.setPadding(d(18),d(18),d(18),d(20));
  hero.setBackground(bg(INK,24));hero.setClipToOutline(true);hero.setWillNotDraw(false);
  hero.setForeground(new Drawable(){
   public void draw(Canvas c){
    Paint brush=new Paint(1);brush.setColor(SUN);int w=getBounds().width();
    c.drawCircle(w-d(42),d(5),d(34),brush);
    brush.setColor(INK);for(int y=17;y<42;y+=6)c.drawRect(w-d(82),d(y),w,d(y+2),brush);
   }
   public int getOpacity(){return PixelFormat.TRANSLUCENT;}
   public void setAlpha(int a){} public void setColorFilter(ColorFilter f){}
  });
  page.addView(hero,-1,-2);
  TextView label=text(hero,"SOCIAL APPS",12,true);label.setLetterSpacing(.16f);label.setTextColor(SUN);
  title=text(hero,"",30,false);title.setTypeface(Typeface.SERIF);title.setTextColor(PAPER);
  sub=text(hero,"",15,false);sub.setTextColor(MINT);
  access=btn(page,"",v->setup());access.setBackground(bg(PAPER,0));
  btn(page,"Choose blocked apps",v->new Apps(this).choose(this));
  text(page,"Social apps are selected automatically, including YouTube and messaging apps. Uncheck any you need, then tap Save.",14,false);
  text(page,"Quick focus",20,true);
  quick=row(page);
  for(int min:new int[]{25,50,90})btn(quick,min+" min",v->{
    if(!Guard.connected){setup();return;}
    p.edit().putLong("until",System.currentTimeMillis()+min*60000L).apply();update();
  });
  custom=btn(page,"Custom duration",v->duration());
  custom.setBackground(bg(INK,14));custom.setTextColor(PAPER);
  ((LinearLayout.LayoutParams)custom.getLayoutParams()).setMargins(0,d(6),0,d(6));
  stop=btn(page,"End quick focus",v->{
   p.edit().remove("until").apply();update();
  });
  LinearLayout head=row(page);head.setPadding(0,d(16),0,d(6));
  stretch(text(head,"Weekly schedule",20,true));
  toggle=new Switch(this);toggle.setContentDescription("Enable weekly schedule");toggle.setMinHeight(d(48));
  toggle.setChecked(p.getBoolean("on",false));head.addView(toggle);
  toggle.setOnCheckedChangeListener((v,on)->{p.edit().putBoolean("on",on).apply();update();if(on&&!Guard.connected)setup();});
  LinearLayout days=row(page);
  String[] names={"Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"};
  for(int i=0;i<7;i++){
   int bit=1<<i;
   TextView day=btn(days,names[i].substring(0,2),v->{
    int mask=p.getInt("days",31)^bit;
    if(mask==0){Toast.makeText(this,"Keep at least one day selected",0).show();return;}
    p.edit().putInt("days",mask).apply();paintDay((TextView)v,bit);update();
   });
   day.setContentDescription(names[i]);paintDay(day,bit);
  }
  LinearLayout range=row(page);
  from=btn(range,"",v->pick("from",p.getInt("from",540)));
  to=btn(range,"",v->pick("to",p.getInt("to",1020)));
  note=text(page,"",14,false);
  TextView help=text(page,"How blocking works",16,true);help.setPadding(0,d(18),0,0);
  text(page,"Opening a blocked app during focus time takes you Home with a short thought. Tap From or Until to edit your weekly hours. Quick focus and the weekly schedule work independently. Your settings stay on this device.",14,false);
  update();
 }
 void paintDay(TextView v,int bit){
  boolean on=(p.getInt("days",31)&bit)!=0;
  v.setSelected(on);v.setBackground(bg(on?INK:MINT,12));v.setTextColor(on?PAPER:INK);
 }
 void update(){
  int a=p.getInt("from",540),b=p.getInt("to",1020);
  from.setText("From   "+time(a));to.setText("Until   "+time(b));
  note.setText((b<a?"Ends the following day":"Local time")+"  ·  Changes saved automatically");
  boolean ready=Guard.connected,weekly=Guard.scheduled(p);
  long left=(p.getLong("until",0)-System.currentTimeMillis()+999)/1000;
  boolean running=left>0;custom.setText(running?"Change remaining time":"Custom duration");
  quick.setVisibility(running?8:0);stop.setVisibility(running?0:8);
  title.setText(!ready?"Connect to start":running?Plan.clock(left):weekly?"Time to focus":"Focus is off");
  sub.setText(!ready?"Blocking is off. Enable Accessibility below.":weekly?"Weekly block until "+time(b)+(b<a&&java.time.LocalTime.now().toSecondOfDay()/60>=a?" tomorrow":""):running?"Quick focus · App limits active":toggle.isChecked()?"Weekly schedule is on":"Choose a session or set your hours.");
  access.setText(ready?"✓  Connected   ·   Manage access":"Enable protection   →");
 }
 void tick(){update();h.postDelayed(this::tick,1000);}
 protected void onResume(){super.onResume();tick();}
 protected void onPause(){h.removeCallbacksAndMessages(null);super.onPause();}
}
