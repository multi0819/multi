package kr.memorynotes;
import org.json.*;
import java.util.*;
import java.time.*;
/** Idempotent union of independently recorded learning events. */
final class StudyHistory {
 static String today(){return LocalDate.now().toString();}
 static JSONObject events(JSONObject owner){JSONObject e=owner.optJSONObject("studyEvents");return e==null?new JSONObject():e;}
 static void record(JSONObject owner,String kind,int value)throws JSONException{JSONObject e=events(owner);e.put(UUID.randomUUID().toString(),new JSONObject().put("kind",kind).put("value",value).put("day",today()).put("at",System.currentTimeMillis()));owner.put("studyEvents",e);}
 static JSONObject union(JSONObject left,JSONObject right)throws JSONException{JSONObject out=new JSONObject(left.toString());Iterator<String> keys=right.keys();while(keys.hasNext()){String id=keys.next();JSONObject e=right.optJSONObject(id);if(!out.has(id)&&e!=null&&id.matches("[0-9a-fA-F-]{36}")&&Arrays.asList("rating","quiz").contains(e.optString("kind"))&&e.optString("day").matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"))out.put(id,e);}return out;}
 static int count(JSONObject e,String kind,String day,int value){int n=0;Iterator<String> it=e.keys();while(it.hasNext()){JSONObject x=e.optJSONObject(it.next());if(x!=null&&kind.equals(x.optString("kind"))&&(day==null||day.equals(x.optString("day")))&&(value<0||value==x.optInt("value")))n++;}return n;}
 static void mergeReview(JSONObject next,JSONObject incoming)throws JSONException{
  JSONObject merged=union(events(next),events(incoming));if(merged.length()>0)next.put("studyEvents",merged);
  long rt=incoming.optLong("ratedAt"),lt=next.optLong("ratedAt");if(rt>lt||rt==lt&&incoming.optString("rating").compareTo(next.optString("rating"))>0){String rating=incoming.optString("rating");if(Arrays.asList("미복습","모름","헷갈림","외웠음").contains(rating)){next.put("rating",rating).put("ratedAt",rt).put("streak",incoming.optInt("streak",0));if(incoming.has("due"))next.put("due",incoming.optString("due"));else next.remove("due");}}
  long a=incoming.optLong("answerAt"),b=next.optLong("answerAt");boolean im=incoming.optBoolean("answerOcrManual"),lm=next.optBoolean("answerOcrManual");if(incoming.has("correctChoice")&&(!lm&&im||im==lm&&(a>b||!next.has("correctChoice")))){int choice=incoming.optInt("correctChoice");if(choice>=0&&choice<=5)next.put("correctChoice",choice).put("answerAt",a).put("answerOcrManual",im).put("answerOcrDetected",incoming.optBoolean("answerOcrDetected"));}
  if(incoming.optLong("lastQuizAt")>next.optLong("lastQuizAt"))next.put("lastQuizAt",incoming.optLong("lastQuizAt")).put("lastChoice",incoming.optInt("lastChoice"));
  JSONObject old=next.optJSONObject("quizDays"),remote=incoming.optJSONObject("quizDays");if(old==null)old=new JSONObject();if(remote!=null){Iterator<String> it=remote.keys();while(it.hasNext()){String day=it.next();JSONObject x=remote.optJSONObject(day),y=old.optJSONObject(day);if(x!=null&&(y==null||x.optInt("total")>y.optInt("total")))old.put(day,x);}}
  Set<String> days=new HashSet<>();Iterator<String> it=merged.keys();while(it.hasNext()){JSONObject x=merged.optJSONObject(it.next());if(x!=null&&"quiz".equals(x.optString("kind")))days.add(x.optString("day"));}
  for(String day:days){int total=count(merged,"quiz",day,-1),correct=count(merged,"quiz",day,1);JSONObject x=old.optJSONObject(day);if(x==null||total>x.optInt("total"))old.put(day,new JSONObject().put("total",total).put("correct",correct));}
  if(old.length()>0)next.put("quizDays",old);
  int total=0,correct=0;it=old.keys();while(it.hasNext()){JSONObject x=old.optJSONObject(it.next());if(x!=null){total+=x.optInt("total");correct+=x.optInt("correct");}}
  next.put("quizCount",Math.max(total,Math.max(next.optInt("quizCount"),incoming.optInt("quizCount")))).put("quizCorrect",Math.max(correct,Math.max(next.optInt("quizCorrect"),incoming.optInt("quizCorrect")))).put("times",Math.max(count(merged,"rating",null,-1),Math.max(next.optInt("times"),incoming.optInt("times"))));
 }
}
