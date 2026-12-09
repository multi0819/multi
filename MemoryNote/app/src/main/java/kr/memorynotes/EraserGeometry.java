package kr.memorynotes;
import java.util.*;
final class EraserGeometry {
 static ArrayList<float[]> cut(float[] p,float x,float y,float radius){
  ArrayList<float[]> out=new ArrayList<>();if(p.length<2)return null;
  if(p.length==2)return Math.hypot(p[0]-x,p[1]-y)<=radius?out:null;
  ArrayList<Float> run=new ArrayList<>();boolean changed=false;
  for(int i=2;i<p.length;i+=2){
   double ax=p[i-2],ay=p[i-1],dx=p[i]-ax,dy=p[i+1]-ay;
   double A=dx*dx+dy*dy,B=2*((ax-x)*dx+(ay-y)*dy),C=(ax-x)*(ax-x)+(ay-y)*(ay-y)-radius*radius;
   double lo=2,hi=-1;
   if(A==0){if(C<=0){lo=0;hi=1;}}
   else {double disc=B*B-4*A*C;if(disc>=0){double root=Math.sqrt(disc);lo=Math.max(0,(-B-root)/(2*A));hi=Math.min(1,(-B+root)/(2*A));}}
   if(lo>hi||hi<0||lo>1){add(run,(float)ax,(float)ay);add(run,p[i],p[i+1]);continue;}
   changed=true;
   if(lo>0){add(run,(float)ax,(float)ay);add(run,(float)(ax+lo*dx),(float)(ay+lo*dy));}
   flush(run,out);
   if(hi<1){add(run,(float)(ax+hi*dx),(float)(ay+hi*dy));add(run,p[i],p[i+1]);}
  }
  flush(run,out);return changed?out:null;
 }
 static void add(ArrayList<Float> a,float x,float y){int n=a.size();if(n>=2&&a.get(n-2)==x&&a.get(n-1)==y)return;a.add(x);a.add(y);}
 static void flush(ArrayList<Float> a,ArrayList<float[]> out){if(a.size()>=2){float[] p=new float[a.size()];for(int i=0;i<p.length;i++)p[i]=a.get(i);out.add(p);}a.clear();}
}
