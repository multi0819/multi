package kr.memorynotes;
import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.view.*;
import android.widget.*;
import java.util.*;
final class LaserPointer {
 final View view; final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG); final ArrayList<Point> points=new ArrayList<>();
 static final long LIFE=1800; boolean active;
 static final class Point {float x,y;long t;boolean start;Point(float x,float y,boolean start){this.x=x;this.y=y;this.start=start;t=SystemClock.uptimeMillis();}}
 LaserPointer(View v){view=v;paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);}
 static int color(Context c){return c.getSharedPreferences("laser_pointer",0).getInt("color",0xffff384f);}
 static int width(Context c){return c.getSharedPreferences("laser_pointer",0).getInt("width",4);}
 static float dp(Context c,float v){return v*c.getResources().getDisplayMetrics().density;}
 void clear(){points.clear();active=false;view.invalidate();}
 void point(float x,float y,boolean start){long now=SystemClock.uptimeMillis();prune(now);if(points.size()>=3000)points.remove(0);points.add(new Point(x,y,start));view.invalidate();}
 void prune(long now){while(!points.isEmpty()&&now-points.get(0).t>LIFE)points.remove(0);}
 boolean touch(MotionEvent e){int action=e.getActionMasked();if(action==MotionEvent.ACTION_DOWN){active=true;point(e.getX(),e.getY(),true);view.getParent().requestDisallowInterceptTouchEvent(true);return true;}if(!active)return false;if(action==MotionEvent.ACTION_CANCEL||e.getPointerCount()>1){clear();view.getParent().requestDisallowInterceptTouchEvent(false);return true;}if(action==MotionEvent.ACTION_MOVE||action==MotionEvent.ACTION_UP){for(int i=0;i<e.getHistorySize();i++)point(e.getHistoricalX(i),e.getHistoricalY(i),false);point(e.getX(),e.getY(),false);}if(action==MotionEvent.ACTION_UP){active=false;view.getParent().requestDisallowInterceptTouchEvent(false);}return true;}
 void draw(Canvas c){long now=SystemClock.uptimeMillis();prune(now);if(points.isEmpty())return;int color=color(view.getContext());float width=dp(view.getContext(),width(view.getContext()));Point prev=null;for(Point p:points){float fade=Math.max(0,Math.min(1,(LIFE-(now-p.t))/650f));paint.setStyle(Paint.Style.STROKE);for(int layer=0;layer<2;layer++){paint.setColor(layer==0?color:0xfffafafa);paint.setAlpha((int)((layer==0?135:245)*fade));paint.setStrokeWidth(layer==0?width*2.5f:width*.75f);if(prev==null||p.start)c.drawPoint(p.x,p.y,paint);else c.drawLine(prev.x,prev.y,p.x,p.y,paint);}prev=p;}view.postInvalidateDelayed(32);}
 static void show(Activity a,View anchor,Runnable refresh){LinearLayout box=new LinearLayout(a);box.setOrientation(1);box.setPadding((int)dp(a,14),(int)dp(a,10),(int)dp(a,14),(int)dp(a,14));GradientDrawable bg=new GradientDrawable();bg.setColor(0xff292e36);bg.setCornerRadius(dp(a,18));box.setBackground(bg);PopupWindow popup=new PopupWindow(box,(int)dp(a,270),-2,true);popup.setBackgroundDrawable(bg);popup.setOutsideTouchable(true);popup.setElevation(dp(a,10));
 TextView title=new TextView(a);title.setText("레이저 포인터     ×");title.setTextColor(Color.WHITE);title.setTextSize(16);title.setPadding(0,0,0,(int)dp(a,10));title.setOnClickListener(v->popup.dismiss());box.addView(title);
 LinearLayout colors=new LinearLayout(a);colors.setGravity(Gravity.CENTER);box.addView(colors);int[] palette={0xffff384f,0xffffa126,0xfff4db40,0xff39e69a,0xff35b8ff,0xffc07aff};View preview=new View(a){final Paint p=new Paint(3);protected void onDraw(Canvas c){p.setStrokeCap(Paint.Cap.ROUND);p.setColor(color(a));p.setAlpha(135);p.setStrokeWidth(dp(a,width(a)*2.5f));c.drawLine(getWidth()*.2f,getHeight()/2f,getWidth()*.8f,getHeight()/2f,p);p.setColor(Color.WHITE);p.setStrokeWidth(dp(a,width(a)*.75f));c.drawLine(getWidth()*.2f,getHeight()/2f,getWidth()*.8f,getHeight()/2f,p);}};for(int col:palette){TextView sw=new TextView(a);sw.setText("●");sw.setTextColor(col);sw.setTextSize(28);sw.setGravity(Gravity.CENTER);sw.setContentDescription("레이저 색상 "+Integer.toHexString(col));colors.addView(sw,new LinearLayout.LayoutParams(0,(int)dp(a,44),1));sw.setOnClickListener(v->{a.getSharedPreferences("laser_pointer",0).edit().putInt("color",col).apply();preview.invalidate();refresh.run();});}
 TextView custom=new TextView(a);custom.setText("사용자 지정 색상  ›");custom.setTextColor(Color.WHITE);custom.setPadding(0,(int)dp(a,8),0,(int)dp(a,8));box.addView(custom);custom.setOnClickListener(v->InkColorPanel.show(a,custom,color(a),col->{a.getSharedPreferences("laser_pointer",0).edit().putInt("color",col).apply();preview.invalidate();refresh.run();}));
 TextView label=new TextView(a);label.setTextColor(Color.WHITE);label.setText("두께 "+width(a));box.addView(label);SeekBar seek=new SeekBar(a);seek.setMax(11);seek.setProgress(width(a)-1);box.addView(seek);box.addView(preview,new LinearLayout.LayoutParams(-1,(int)dp(a,52)));seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}public void onProgressChanged(SeekBar s,int n,boolean user){a.getSharedPreferences("laser_pointer",0).edit().putInt("width",n+1).apply();label.setText("두께 "+(n+1));preview.invalidate();refresh.run();}});popup.showAsDropDown(anchor,0,0);}
}
