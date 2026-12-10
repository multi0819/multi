package kr.memorynotes;
import android.graphics.Bitmap;
import android.graphics.Color;
import com.google.android.gms.tasks.Tasks;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions;
import java.util.*;
import java.util.concurrent.TimeUnit;
final class AnswerOcr {
 static int parse(String text){return AnswerNumber.parse(text,false);}
 static int parseSelected(String text){return AnswerNumber.parse(text,true);}
 static Bitmap prepare(Bitmap src,boolean binary){
  int w=src.getWidth(),h=src.getHeight();int[] pixels=new int[w*h];src.getPixels(pixels,0,w,0,0,w,h);
  int[] hist=new int[256];for(int i=0;i<pixels.length;i++){int c=pixels[i];int y=(Color.red(c)*299+Color.green(c)*587+Color.blue(c)*114)/1000;pixels[i]=y;hist[y]++;}
  int lo=0,hi=255,sum=0,limit=Math.max(1,pixels.length/100);while(lo<255&&(sum+=hist[lo])<limit)lo++;sum=0;while(hi>0&&(sum+=hist[hi])<limit)hi--;
  for(int i=0;i<pixels.length;i++){int y=Math.max(0,Math.min(255,(pixels[i]-lo)*255/Math.max(1,hi-lo)));if(binary)y=y<150?0:255;pixels[i]=Color.rgb(y,y,y);}
  Bitmap gray=Bitmap.createBitmap(pixels,w,h,Bitmap.Config.ARGB_8888);
  float scale=Math.max(1f,Math.min(4f,Math.min(1400f/w,240f/h)));Bitmap enlarged=Bitmap.createScaledBitmap(gray,Math.max(1,Math.round(w*scale)),Math.max(1,Math.round(h*scale)),true);
  if(enlarged!=gray)gray.recycle();
  Bitmap padded=Bitmap.createBitmap(enlarged.getWidth()+48,enlarged.getHeight()+48,Bitmap.Config.ARGB_8888);padded.eraseColor(Color.WHITE);new android.graphics.Canvas(padded).drawBitmap(enlarged,24,24,null);enlarged.recycle();return padded;
 }
 static int recognizeSelected(Bitmap image){TextRecognizer reader=null;try{reader=TextRecognition.getClient(new KoreanTextRecognizerOptions.Builder().build());Set<Integer> votes=new HashSet<>();for(int pass=0;pass<3;pass++){Bitmap b=pass==0?image:prepare(image,pass==2);try{int n=parseSelected(Tasks.await(reader.process(InputImage.fromBitmap(b,0)),12,TimeUnit.SECONDS).getText());if(n>0)votes.add(n);}catch(Exception ignored){}finally{if(b!=image)b.recycle();}if(votes.size()>1)return 0;}return votes.size()==1?votes.iterator().next():0;}catch(Exception ex){return -1;}finally{if(reader!=null)reader.close();}}
 static int recognize(List<Bitmap> images,List<Boolean> roles){TextRecognizer reader=null;try{reader=TextRecognition.getClient(new KoreanTextRecognizerOptions.Builder().build());StringBuilder all=new StringBuilder();for(int i=0;i<images.size();i++){if(!roles.get(i))continue;all.append(Tasks.await(reader.process(InputImage.fromBitmap(images.get(i),0)),30,TimeUnit.SECONDS).getText()).append('\n');}return parse(all.toString());}catch(Exception ex){return -1;}finally{if(reader!=null)reader.close();}}
}
