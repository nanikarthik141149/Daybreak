package app.daybreak.study;
import android.content.*;
import android.content.pm.*;
import android.provider.Telephony;
import android.telecom.TelecomManager;
import android.app.AlertDialog;
import java.util.*;
final class Apps {
 final PackageManager pm;
 final Set<String> safe=new HashSet<>(Arrays.asList("android","com.android.systemui","com.android.settings","com.android.phone","com.android.contacts","com.android.dialer","com.google.android.dialer","com.google.android.apps.messaging","com.android.mms","com.android.emergency","com.android.incallui","com.google.android.permissioncontroller","com.android.permissioncontroller","com.android.packageinstaller","com.google.android.packageinstaller","com.android.vending","com.android.launcher","com.oppo.launcher","com.coloros.safecenter","com.google.android.gms"));
 final SharedPreferences p;
 Apps(Context c){
  pm=c.getPackageManager();p=c.getSharedPreferences("plan",0);safe.add(c.getPackageName());
  try{safe.add(Telephony.Sms.getDefaultSmsPackage(c));}catch(RuntimeException ignored){}
  try{safe.add(c.getSystemService(TelecomManager.class).getDefaultDialerPackage());}catch(RuntimeException ignored){}
  for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),0))safe.add(r.activityInfo.packageName);
 }
 boolean social(String id){
  if(Policy.known.contains(id))return true;
  try{return pm.getApplicationInfo(id,0).category==ApplicationInfo.CATEGORY_SOCIAL;}
  catch(PackageManager.NameNotFoundException e){return false;}
 }
 boolean block(String id){
  return Policy.block(id,social(id),safe.contains(id),p.getStringSet("allow",Collections.emptySet()),p.getStringSet("extra",Collections.emptySet()));
 }
 void choose(Main a){
  Map<String,String> labels=new HashMap<>();
  for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
   String id=r.activityInfo.packageName;
   if(!safe.contains(id))labels.put(id,r.loadLabel(pm).toString());
  }
  List<String> ids=new ArrayList<>(labels.keySet());
  Set<String> defaults=new HashSet<>();
  for(String id:ids)if(social(id))defaults.add(id);
  Collections.sort(ids,(x,y)->{
   int order=Boolean.compare(defaults.contains(y),defaults.contains(x));
   return order!=0?order:labels.get(x).compareToIgnoreCase(labels.get(y));
  });
  Set<String> allow=new HashSet<>(p.getStringSet("allow",Collections.emptySet()));
  Set<String> extra=new HashSet<>(p.getStringSet("extra",Collections.emptySet()));
  boolean[] checked=new boolean[ids.size()];String[] names=new String[ids.size()];
  for(int i=0;i<ids.size();i++){
   String id=ids.get(i);
   checked[i]=Policy.block(id,defaults.contains(id),false,allow,extra);
   names[i]=labels.get(id)+(defaults.contains(id)?"  ·  Social":"");
  }
  new AlertDialog.Builder(a).setTitle("Block during focus")
    .setMultiChoiceItems(names,checked,(dialog,i,on)->{
      String id=ids.get(i);
      if(on){allow.remove(id);if(!defaults.contains(id))extra.add(id);}
      else{extra.remove(id);if(defaults.contains(id))allow.add(id);}
    }).setNegativeButton("Cancel",null)
    .setNeutralButton("Reset to social",(dialog,i)->p.edit().remove("allow").remove("extra").apply())
    .setPositiveButton("Save",(dialog,i)->p.edit().putStringSet("allow",allow).putStringSet("extra",extra).apply()).show();
 }
}
