package app.daybreak.study;
import java.time.*;
class Plan {
 static int duration(String hours,String minutes){
  try{
   int h=hours.isEmpty()?0:Integer.parseInt(hours),m=minutes.isEmpty()?0:Integer.parseInt(minutes);
   return h<0||h>24||m<0||m>59||h*60+m>1440?0:h*60+m;
  }catch(NumberFormatException e){return 0;}
 }
 static String clock(long seconds){
  return seconds>=3600?String.format(java.util.Locale.US,"%d:%02d:%02d",seconds/3600,seconds/60%60,seconds%60):
   String.format(java.util.Locale.US,"%02d:%02d",seconds/60,seconds%60);
 }
 static boolean active(LocalDateTime now,int mask,int start,int end){
  int day=now.getDayOfWeek().getValue()-1;
  int m=now.getHour()*60+now.getMinute();
  if(start>end && m<end) day=(day+6)%7;
  return (mask&(1<<day))!=0 && (start<end ? m>=start&&m<end : start>end&&(m>=start||m<end));
 }
}
