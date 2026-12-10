package kr.memorynotes;
import org.junit.Test;
import static org.junit.Assert.*;
public class AnswerNumberTest {
 @Test public void selectedVariants(){for(String s:new String[]{"답 ③","⑶","❸","➌","３","(3)","정답: 3번","3"})assertEquals(s,3,AnswerNumber.parse(s,true));}
 @Test public void rejectsInvalid(){for(String s:new String[]{"⑤","5","답 ⑤","① ②","답 ①\n답 ②","답 13","3.5",""})assertEquals(s,0,AnswerNumber.parse(s,true));}
 @Test public void explanationNeedsMarker(){assertEquals(0,AnswerNumber.parse("③",false));assertEquals(4,AnswerNumber.parse("답 ④",false));}
}
