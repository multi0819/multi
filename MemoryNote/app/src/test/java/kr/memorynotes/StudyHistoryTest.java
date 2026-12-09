package kr.memorynotes;
import org.json.*;
import org.junit.Test;
import static org.junit.Assert.*;
public class StudyHistoryTest {
 @Test public void mergeKeepsLatestEvaluationAndIsIdempotent() throws Exception {
  JSONObject a=new JSONObject().put("rating","모름").put("ratedAt",10);
  JSONObject b=new JSONObject().put("rating","외웠음").put("ratedAt",20).put("streak",3).put("due","2027-01-08").put("correctChoice",4).put("answerAt",20);
  StudyHistory.record(a,"quiz",0);StudyHistory.record(b,"quiz",1);
  StudyHistory.mergeReview(a,b);StudyHistory.mergeReview(a,b);
  assertEquals("외웠음",a.getString("rating"));assertEquals(3,a.getInt("streak"));assertEquals("2027-01-08",a.getString("due"));assertEquals(4,a.getInt("correctChoice"));assertEquals(2,StudyHistory.count(StudyHistory.events(a),"quiz",null,-1));assertEquals(1,a.getInt("quizCorrect"));
 }
 @Test public void manualAnswerWinsOverOcr() throws Exception {
  JSONObject a=new JSONObject().put("correctChoice",3).put("answerOcrManual",true).put("answerAt",10);
  JSONObject b=new JSONObject().put("correctChoice",4).put("answerAt",20);
  StudyHistory.mergeReview(a,b);assertEquals(3,a.getInt("correctChoice"));
 }
 @Test public void independentEventsSurviveMerge() throws Exception {
  JSONObject a=new JSONObject(),b=new JSONObject();StudyHistory.record(a,"rating",0);StudyHistory.record(b,"rating",2);
  JSONObject merged=StudyHistory.union(StudyHistory.events(a),StudyHistory.events(b));
  assertEquals(2,StudyHistory.count(merged,"rating",null,-1));assertEquals(2,StudyHistory.union(merged,merged).length());
 }
}
