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
 // Find a round glyph at the right edge of the explicitly selected answer area.
 static Bitmap innerDigit(Bitmap source){
  Bitmap small=Bitmap.createScaledBitmap(source,Math.max(1,Math.round(source.getWidth()*Math.min(1f,256f/source.getHeight()))),Math.max(1,Math.min(256,source.getHeight())),true);
  int w=small.getWidth(),h=small.getHeight();if(w<8||h<8||w>2048){if(small!=source)small.recycle();return null;}
  int[] px=new int[w*h];small.getPixels(px,0,w,0,0,w,h);if(small!=source)small.recycle();
  boolean[] ink=new boolean[px.length],seen=new boolean[px.length];for(int k=0;k<px.length;k++)ink[k]=(Color.red(px[k])*299+Color.green(px[k])*587+Color.blue(px[k])*114)/1000<145;
  int[] queue=new int[px.length];int bestX=-1,bestY=0,bestW=0,bestH=0;
  for(int k=0;k<ink.length;k++){if(!ink[k]||seen[k])continue;int start=0,end=0;queue[end++]=k;seen[k]=true;int l=k%w,r=l,t=k/w,b=t;while(start<end){int n=queue[start++],x=n%w,y=n/w;l=Math.min(l,x);r=Math.max(r,x);t=Math.min(t,y);b=Math.max(b,y);for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){int xx=x+dx,yy=y+dy;if(xx<0||xx>=w||yy<0||yy>=h)continue;int m=yy*w+xx;if(ink[m]&&!seen[m]){seen[m]=true;queue[end++]=m;}}}
   int bw=r-l+1,bh=b-t+1;if(bw<10||bh<10||bw/(float)bh<.75f||bw/(float)bh>1.3f||bh<h*.30f)continue;
   int top=0,bottom=0,left=0,right=0;for(int n=0;n<end;n++){int x=queue[n]%w-l,y=queue[n]/w-t;if(y<bh*.2&&x>bw*.3&&x<bw*.7)top++;if(y>bh*.8&&x>bw*.3&&x<bw*.7)bottom++;if(x<bw*.2&&y>bh*.3&&y<bh*.7)left++;if(x>bw*.8&&y>bh*.3&&y<bh*.7)right++;}
   if(top==0||bottom==0||left==0||right==0)continue;if(l>bestX){bestX=l;bestY=t;bestW=bw;bestH=bh;}
  }
  if(bestX<0)return null;int ix=bestX+Math.round(bestW*.23f),iy=bestY+Math.round(bestH*.18f),iw=Math.max(1,Math.round(bestW*.54f)),ih=Math.max(1,Math.round(bestH*.64f));Bitmap digit=Bitmap.createBitmap(iw,ih,Bitmap.Config.ARGB_8888);for(int y=0;y<ih;y++)for(int x=0;x<iw;x++)digit.setPixel(x,y,ink[(iy+y)*w+ix+x]?Color.BLACK:Color.WHITE);Bitmap result=prepare(digit,false);digit.recycle();return result;
 }
 static int recognizeSelected(Bitmap image){TextRecognizer reader=null;try{reader=TextRecognition.getClient(new KoreanTextRecognizerOptions.Builder().build());Set<Integer> votes=new HashSet<>();for(int pass=0;pass<3;pass++){Bitmap b=pass==0?image:prepare(image,pass==2);try{int n=parseSelected(Tasks.await(reader.process(InputImage.fromBitmap(b,0)),12,TimeUnit.SECONDS).getText());if(n>0)votes.add(n);}catch(Exception ignored){}finally{if(b!=image)b.recycle();}if(votes.size()>1)return 0;}if(votes.size()==1)return votes.iterator().next();Bitmap digit=innerDigit(image);if(digit!=null)try{int n=parseSelected(Tasks.await(reader.process(InputImage.fromBitmap(digit,0)),12,TimeUnit.SECONDS).getText());return n>0?n:AnswerGlyph.match(digit);}finally{digit.recycle();}return 0;}catch(Exception ex){return -1;}finally{if(reader!=null)reader.close();}}
 static int recognize(List<Bitmap> images,List<Boolean> roles){TextRecognizer reader=null;try{reader=TextRecognition.getClient(new KoreanTextRecognizerOptions.Builder().build());StringBuilder all=new StringBuilder();for(int i=0;i<images.size();i++){if(!roles.get(i))continue;all.append(Tasks.await(reader.process(InputImage.fromBitmap(images.get(i),0)),30,TimeUnit.SECONDS).getText()).append('\n');}return parse(all.toString());}catch(Exception ex){return -1;}finally{if(reader!=null)reader.close();}}
}
