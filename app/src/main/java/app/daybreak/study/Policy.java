package app.daybreak.study;
import java.util.*;
final class Policy {
 static final Set<String> known=new HashSet<>(Arrays.asList((
 "com.instagram.android com.instagram.lite com.instagram.barcelona com.facebook.katana com.facebook.lite com.facebook.orca com.facebook.mlite "+
 "com.whatsapp com.whatsapp.w4b org.telegram.messenger org.telegram.messenger.web org.thunderdog.challegram org.thoughtcrime.securesms "+
 "com.snapchat.android com.twitter.android com.twitter.android.lite com.linkedin.android com.linkedin.android.lite com.pinterest com.pinterest.twa com.reddit.frontpage com.discord "+
 "com.google.android.youtube com.google.android.apps.youtube.mango com.zhiliaoapp.musically com.zhiliaoapp.musically.go com.ss.android.ugc.trill com.ss.android.ugc.aweme "+
 "in.mohalla.sharechat in.mohalla.video com.next.innovation.takatak com.bsb.hike com.myzootapp com.roposo.android com.vokal.india com.bolo.boloindya "+
 "com.tumblr tv.twitch.android.app xyz.blueskyweb.app org.joinmastodon.android com.bereal.ft com.quora.android com.clubhouse.app com.vkontakte.android "+
 "com.tencent.mm com.viber.voip jp.naver.line.android com.kakao.talk com.imo.android.imoim com.bigo.live video.like com.weico.international com.sina.weibo "+
 "com.zhihu.android com.xingin.xhs com.meetup com.nextdoor com.patreon.android com.kwai.video com.smule.singandroid "+
 "com.deviantart.android com.flickr.android").split(" ")));
 static boolean block(String name,boolean social,boolean safe,Set<String> allow,Set<String> extra){
  return !safe&&!allow.contains(name)&&(known.contains(name)||social||extra.contains(name));
 }
}
