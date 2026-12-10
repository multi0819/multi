package kr.memorynotes;
import android.graphics.Bitmap;
import com.google.android.gms.tasks.Tasks;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.*;
/** Local OCR of registered explanation regions only. Never infer an answer from question options. */
final class AnswerOcr {
 private static final Pattern MARK=Pattern.compile("(?:^|[\\s\\[（(])(?:정\\s*답|답)\\s*[\\]）):：.·]?\\s*(?:([①②③④⑤❶❷❸❹❺])|([1-5])(?:\\s*번)?)(?![0-9.%])\\s*[\\]）)]?\\s*$");
 static int parse(String text){Set<Integer> found=new HashSet<>();for(String line:text.split("\\r?\\n")){Matcher m=MARK.matcher(line.trim());if(m.find()){String circ=m.group(1);int n=circ==null?Integer.parseInt(m.group(2)):Math.max("①②③④⑤".indexOf(circ),"❶❷❸❹❺".indexOf(circ))+1;found.add(n);}}return found.size()==1?found.iterator().next():0;}
 static int parseSelected(String text){int marked=parse(text);if(marked>0)return marked;String s=text.replaceAll("\\s+","").trim();if(s.matches("[1-5]"))return Integer.parseInt(s);if(s.matches("[①②③④⑤❶❷❸❹❺]"))return Math.max("①②③④⑤".indexOf(s),"❶❷❸❹❺".indexOf(s))+1;if(s.matches("[（(][1-5][）)]"))return Integer.parseInt(s.substring(1,2));return 0;}
 static int recognizeSelected(Bitmap image){TextRecognizer reader=null;try{reader=TextRecognition.getClient(new KoreanTextRecognizerOptions.Builder().build());return parseSelected(Tasks.await(reader.process(InputImage.fromBitmap(image,0)),30,TimeUnit.SECONDS).getText());}catch(Exception ex){return -1;}finally{if(reader!=null)reader.close();}}
 static int recognize(List<Bitmap> images,List<Boolean> roles){TextRecognizer reader=null;try{reader=TextRecognition.getClient(new KoreanTextRecognizerOptions.Builder().build());Set<Integer> found=new HashSet<>();StringBuilder all=new StringBuilder();for(int i=0;i<images.size();i++){if(!roles.get(i))continue;String result=Tasks.await(reader.process(InputImage.fromBitmap(images.get(i),0)),30,TimeUnit.SECONDS).getText();all.append(result).append('\n');}return parse(all.toString());}catch(Exception ex){return -1;}finally{if(reader!=null)reader.close();}}
}
