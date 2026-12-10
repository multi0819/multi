package kr.memorynotes;
import android.graphics.RectF;
import android.graphics.pdf.PdfRenderer;
import java.util.*;
/** Read only a tight answer selection. Native PDF text APIs are optional on older Android. */
final class AnswerRegionText {
 static int read(PdfRenderer.Page page,RectF area){
  if(!PdfTextSelection.supported())return 0;
  Set<Integer> found=new HashSet<>();
  for(float inset:new float[]{0f,.08f,.18f})try{
   float x1=area.left+area.width()*inset,x2=area.right-area.width()*inset;
   float y=area.centerY();
   PdfTextSelection.Result result=PdfTextSelection.read(page,x1,y,x2,y);
   int n=AnswerOcr.parseSelected(result.text);if(n==0||result.bounds.isEmpty())continue;
   boolean contained=true;RectF expanded=new RectF(area);expanded.inset(-area.width()*.12f,-area.height()*.15f);
   for(RectF bound:result.bounds)if(!expanded.contains(bound)){contained=false;break;}
   if(contained)found.add(n);
  }catch(Exception ignored){}
  return found.size()==1?found.iterator().next():0;
 }
}
