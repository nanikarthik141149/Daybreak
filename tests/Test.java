package app.daybreak.study;
import java.time.*;
public class Test {
 public static void main(String[] args){
  java.util.Set<String> none=java.util.Collections.emptySet();
  for(String app:new String[]{"com.instagram.android","com.whatsapp","com.snapchat.android","com.google.android.youtube","org.telegram.messenger","com.facebook.katana","com.twitter.android","com.reddit.frontpage","in.mohalla.sharechat"}){
   if(!Policy.block(app,false,false,none,none)||Policy.block(app,true,false,java.util.Collections.singleton(app),none))throw new Error(app);
  }
  for(String app:new String[]{"app.daybreak.study","com.android.settings","com.android.dialer","home"}){
   if(Policy.block(app,true,true,none,java.util.Collections.singleton(app)))throw new Error(app);
  }
  if(!Policy.block("new",true,false,none,none)||Policy.block("other",false,false,none,none)||!Policy.block("other",false,false,none,java.util.Collections.singleton("other")))throw new Error();
  System.out.println("Selection checks passed. Package list size "+Policy.known.size());
  LocalDateTime t=LocalDate.of(2026,12,14).atStartOfDay();
  for(int i=0;i<10080;i++){
   LocalDateTime n=t.plusMinutes(i);
   if(Plan.active(n,31,540,1020)!=(i<7200&&i%1440>=540&&i%1440<1020))throw new Error();
   if(Plan.active(n,64,1320,120)!=(i>=9960||i<120))throw new Error();
  }
  if(Plan.duration("","1")!=1||Plan.duration("24","0")!=1440||Plan.duration("24","1")!=0||
   Plan.duration("1","60")!=0||Plan.duration("1","15")!=75||Plan.duration("","")!=0||
   !Plan.clock(3600).equals("1:00:00")||!Plan.clock(3599).equals("59:59"))throw new Error();
  System.out.println("Duration and clock checks passed");
  System.out.println("20160 minute checks passed");
 }
}
