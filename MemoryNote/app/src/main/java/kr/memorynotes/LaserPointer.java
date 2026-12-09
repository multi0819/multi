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
 static final long LIFE=2000; boolean active; long lastInput; final Runnable expire;
 static final class Point {float x,y,width;int color;boolean start;Point(float x,float y,boolean start,int color,float width){this.x=x;this.y=y;this.start=start;this.color=color;this.width=width;}}
 LaserPointer(View v){view=v;expire=()->{if(!active&&SystemClock.uptimeMillis()-lastInput>=LIFE){points.clear();view.invalidate();}};paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);}
 static int color(Context c){return c.getSharedPreferences("laser_pointer",0).getInt("color",0xffff384f);}
 static float width(Context c){android.content.SharedPreferences p=c.getSharedPreferences("laser_pointer",0);return p.getFloat("width_float",p.getInt("width",4));}
 static void setWidth(Context c,float w){c.getSharedPreferences("laser_pointer",0).edit().putFloat("width_float",w).apply();}
 static void setColor(Context c,int col){c.getSharedPreferences("laser_pointer",0).edit().putInt("color",col).apply();}
 static float dp(Context c,float v){return v*c.getResources().getDisplayMetrics().density;}
 void clear(){view.removeCallbacks(expire);points.clear();active=false;view.invalidate();}
 void point(float x,float y,boolean start){lastInput=SystemClock.uptimeMillis();points.add(new Point(x,y,start,color(view.getContext()),width(view.getContext())));view.invalidate();}
 boolean touch(MotionEvent e){int action=e.getActionMasked();if(action==MotionEvent.ACTION_DOWN){view.removeCallbacks(expire);if(!active&&SystemClock.uptimeMillis()-lastInput>=LIFE)points.clear();active=true;point(e.getX(),e.getY(),true);view.getParent().requestDisallowInterceptTouchEvent(true);return true;}if(!active)return false;if(action==MotionEvent.ACTION_CANCEL||e.getPointerCount()>1){active=false;lastInput=SystemClock.uptimeMillis();view.removeCallbacks(expire);view.postDelayed(expire,LIFE);view.getParent().requestDisallowInterceptTouchEvent(false);return true;}if(action==MotionEvent.ACTION_MOVE||action==MotionEvent.ACTION_UP){for(int i=0;i<e.getHistorySize();i++)point(e.getHistoricalX(i),e.getHistoricalY(i),false);point(e.getX(),e.getY(),false);}if(action==MotionEvent.ACTION_UP){active=false;view.removeCallbacks(expire);view.postDelayed(expire,LIFE);view.getParent().requestDisallowInterceptTouchEvent(false);}return true;}
 void draw(Canvas c){if(points.isEmpty())return;Point prev=null;paint.setStyle(Paint.Style.STROKE);for(Point p:points){paint.setColor(p.color);paint.setStrokeWidth(dp(view.getContext(),p.width));if(prev==null||p.start)c.drawPoint(p.x,p.y,paint);else c.drawLine(prev.x,prev.y,p.x,p.y,paint);prev=p;}}
 static void show(Activity a,View anchor,Runnable refresh){LinearLayout box=new LinearLayout(a);box.setOrientation(1);box.setPadding((int)dp(a,14),(int)dp(a,10),(int)dp(a,14),(int)dp(a,14));GradientDrawable bg=new GradientDrawable();bg.setColor(0xff292e36);bg.setCornerRadius(dp(a,18));box.setBackground(bg);PopupWindow popup=new PopupWindow(box,(int)dp(a,270),-2,true);popup.setBackgroundDrawable(bg);popup.setOutsideTouchable(true);popup.setElevation(dp(a,10));
 TextView title=new TextView(a);title.setText("레이저 포인터     ×");title.setTextColor(Color.WHITE);title.setTextSize(16);title.setPadding(0,0,0,(int)dp(a,10));title.setOnClickListener(v->popup.dismiss());box.addView(title);
 LinearLayout colors=new LinearLayout(a);colors.setGravity(Gravity.CENTER);box.addView(colors);int[] palette={0xffff384f,0xffffa126,0xfff4db40,0xff39e69a,0xff35b8ff,0xffc07aff};View preview=new View(a){final Paint p=new Paint(3);protected void onDraw(Canvas c){p.setStrokeCap(Paint.Cap.ROUND);p.setColor(color(a));p.setStrokeWidth(dp(a,width(a)));c.drawLine(getWidth()*.2f,getHeight()/2f,getWidth()*.8f,getHeight()/2f,p);}};for(int col:palette){TextView sw=new TextView(a);sw.setText("●");sw.setTextColor(col);sw.setTextSize(28);sw.setGravity(Gravity.CENTER);sw.setContentDescription("레이저 색상 "+Integer.toHexString(col));colors.addView(sw,new LinearLayout.LayoutParams(0,(int)dp(a,44),1));sw.setOnClickListener(v->{a.getSharedPreferences("laser_pointer",0).edit().putInt("color",col).apply();preview.invalidate();refresh.run();});}
 TextView custom=new TextView(a);custom.setText("사용자 지정 색상  ›");custom.setTextColor(Color.WHITE);custom.setPadding(0,(int)dp(a,8),0,(int)dp(a,8));box.addView(custom);custom.setOnClickListener(v->InkColorPanel.show(a,custom,color(a),col->{a.getSharedPreferences("laser_pointer",0).edit().putInt("color",col).apply();preview.invalidate();refresh.run();}));
 TextView label=new TextView(a);label.setTextColor(Color.WHITE);label.setText("두께 "+width(a));box.addView(label);SeekBar seek=new SeekBar(a);seek.setMax(59);seek.setProgress(WidthPolicy.progress(width(a)));box.addView(seek);box.addView(preview,new LinearLayout.LayoutParams(-1,(int)dp(a,52)));seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}public void onProgressChanged(SeekBar s,int n,boolean user){setWidth(a,WidthPolicy.width(n));label.setText("두께 "+width(a));preview.invalidate();refresh.run();}});popup.showAsDropDown(anchor,0,0);}
}
