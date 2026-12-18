package app.daybreak.study;
import android.accessibilityservice.*;
import android.view.accessibility.AccessibilityEvent;
import android.content.*;
import android.os.*;
import android.widget.Toast;
import java.time.*;
import android.view.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;
public class Guard extends AccessibilityService {
 static volatile boolean connected;
 static boolean scheduled(SharedPreferences p){
  return p.getBoolean("on",false)&&Plan.active(LocalDateTime.now(),p.getInt("days",31),p.getInt("from",540),p.getInt("to",1020));
 }
 final Handler h=new Handler(Looper.getMainLooper());
 boolean restricted; Apps apps;
 public void onServiceConnected(){apps=new Apps(this);connected=true;}
 public void onAccessibilityEvent(AccessibilityEvent e){
  if(e.getPackageName()==null)return;
  String name=e.getPackageName().toString();
  if(name.equals("com.android.systemui")||name.equals("android"))return;
  if(apps==null)apps=new Apps(this);restricted=apps.block(name);
  check();
 }
 void check(){
  h.removeCallbacksAndMessages(null);
  if(!restricted)return;
  SharedPreferences p=getSharedPreferences("plan",0);
  if((scheduled(p)||p.getLong("until",0)>System.currentTimeMillis())&&performGlobalAction(GLOBAL_ACTION_HOME)){
   restricted=false;
   thought(p);
  }else h.postDelayed(this::check,1000);
 }
 final Handler display=new Handler(Looper.getMainLooper());
 View card;
 static final String[] thoughts={
  "What would you love to finish before you scroll?",
  "One quiet page today can open a door tomorrow.",
  "Take a breath. Give your next idea a little room.",
  "The feed can wait. What were you curious about?",
  "One small step counts. Start with the next line.",
  "You just made time for yourself. How will you use it?"
 };
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 void clearCard(){
  display.removeCallbacksAndMessages(null);
  if(card!=null){
   View old=card;card=null;old.animate().cancel();
   try{getSystemService(WindowManager.class).removeViewImmediate(old);}catch(IllegalArgumentException ignored){}
  }
 }
 void thought(SharedPreferences p){
  clearCard();
  int index=p.getInt("thought",0)%thoughts.length;
  p.edit().putInt("thought",(index+1)%thoughts.length).apply();
  String message=thoughts[index];
  try{
   LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);
   panel.setPadding(dp(22),dp(18),dp(22),dp(20));
   GradientDrawable bg=new GradientDrawable();bg.setColor(0xff103e38);bg.setCornerRadius(dp(24));panel.setBackground(bg);
   TextView label=new TextView(this);label.setText("◒   DAYBREAK   ·   APP PAUSED");label.setTextSize(12);label.setLetterSpacing(.06f);label.setTextColor(0xffffb26e);panel.addView(label);
   TextView quote=new TextView(this);quote.setText(message);quote.setTextSize(22);quote.setTypeface(Typeface.SERIF);
   quote.setTextColor(0xfffaf6eb);quote.setPadding(0,dp(8),0,0);panel.addView(quote);
   WindowManager.LayoutParams lp=new WindowManager.LayoutParams(Math.min(dp(420),getResources().getDisplayMetrics().widthPixels-dp(32)),-2,
    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,PixelFormat.TRANSLUCENT);
   lp.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;lp.y=dp(44);
   getSystemService(WindowManager.class).addView(panel,lp);card=panel;
   display.postDelayed(()->{if(card==panel)panel.animate().alpha(0).setDuration(320).start();},4500);
   display.postDelayed(this::clearCard,4850);
  }catch(RuntimeException ex){clearCard();Toast.makeText(this,message,Toast.LENGTH_LONG).show();}
 }
 public void onInterrupt(){clearCard();}
 public boolean onUnbind(Intent i){connected=false;clearCard();h.removeCallbacksAndMessages(null);return super.onUnbind(i);}
 public void onDestroy(){connected=false;clearCard();h.removeCallbacksAndMessages(null);super.onDestroy();}
}
