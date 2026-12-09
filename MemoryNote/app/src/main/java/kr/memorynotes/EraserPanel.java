package kr.memorynotes;
import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
final class EraserPanel {
 interface Apply{void set(boolean partial,int size);}
 static boolean partial(Context c){return c.getSharedPreferences("ink_eraser",0).getBoolean("partial",true);}
 static int size(Context c){return c.getSharedPreferences("ink_eraser",0).getInt("size",5);}
 static float radius(Context c,int size){return (3+size*5)*c.getResources().getDisplayMetrics().density;}
 static int dp(Context c,int v){return Math.round(v*c.getResources().getDisplayMetrics().density);}
 static TextView text(Context c,String s,int size){TextView t=new TextView(c);t.setText(s);t.setTextColor(Color.WHITE);t.setTextSize(size);t.setGravity(Gravity.CENTER_VERTICAL);return t;}
 static void show(Activity a,View anchor,Apply apply,Runnable clear){
  LinearLayout box=new LinearLayout(a);box.setOrientation(1);box.setPadding(dp(a,16),dp(a,12),dp(a,16),dp(a,12));GradientDrawable bg=new GradientDrawable();bg.setColor(0xff292a2d);bg.setCornerRadius(dp(a,18));box.setBackground(bg);
  PopupWindow popup=new PopupWindow(box,Math.min(dp(a,290),a.getResources().getDisplayMetrics().widthPixels-dp(a,16)),-2,true);popup.setBackgroundDrawable(bg);popup.setElevation(dp(a,8));popup.setOutsideTouchable(true);
  LinearLayout header=new LinearLayout(a);TextView title=text(a,"손글씨 지우개",17);header.addView(title,new LinearLayout.LayoutParams(0,dp(a,40),1));TextView close=text(a,"×",24);close.setGravity(Gravity.CENTER);header.addView(close,new LinearLayout.LayoutParams(dp(a,40),dp(a,40)));close.setOnClickListener(v->popup.dismiss());box.addView(header);
  RadioGroup group=new RadioGroup(a);group.setOrientation(1);RadioButton stroke=new RadioButton(a),area=new RadioButton(a);stroke.setId(View.generateViewId());area.setId(View.generateViewId());stroke.setText("획 지우개");area.setText("영역 지우개");for(RadioButton rb:new RadioButton[]{stroke,area}){rb.setTextColor(Color.WHITE);rb.setButtonTintList(android.content.res.ColorStateList.valueOf(0xff89b4ff));group.addView(rb,new RadioGroup.LayoutParams(-1,dp(a,44)));}box.addView(group);group.check(partial(a)?area.getId():stroke.getId());
  LinearLayout sizes=new LinearLayout(a);sizes.setGravity(Gravity.CENTER_VERTICAL);TextView minus=text(a,"−",22),plus=text(a,"+",22),value=text(a,String.valueOf(size(a)),14);minus.setGravity(Gravity.CENTER);plus.setGravity(Gravity.CENTER);value.setGravity(Gravity.CENTER);SeekBar seek=new SeekBar(a);seek.setMax(9);seek.setProgress(size(a)-1);sizes.addView(minus,new LinearLayout.LayoutParams(dp(a,32),dp(a,44)));sizes.addView(seek,new LinearLayout.LayoutParams(0,dp(a,44),1));sizes.addView(value,new LinearLayout.LayoutParams(dp(a,30),dp(a,44)));sizes.addView(plus,new LinearLayout.LayoutParams(dp(a,32),dp(a,44)));box.addView(sizes);
  View preview=new View(a){final android.graphics.Paint paint=new android.graphics.Paint(3);@Override protected void onDraw(android.graphics.Canvas canvas){float x=getWidth()/2f,y=getHeight()/2f;paint.setColor(0xff89b4ff);paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setStrokeWidth(dp(a,2));canvas.drawLine(dp(a,10),y,getWidth()-dp(a,10),y,paint);paint.setColor(0xff292a2d);paint.setStyle(android.graphics.Paint.Style.FILL);float radius=radius(a,seek.getProgress()+1);canvas.drawCircle(x,y,radius,paint);paint.setColor(Color.WHITE);paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setStrokeWidth(dp(a,1));canvas.drawCircle(x,y,radius,paint);}};box.addView(preview,new LinearLayout.LayoutParams(-1,dp(a,116)));
  Runnable save=()->{preview.invalidate();boolean p=group.getCheckedRadioButtonId()==area.getId();int s=seek.getProgress()+1;value.setText(String.valueOf(s));a.getSharedPreferences("ink_eraser",0).edit().putBoolean("partial",p).putInt("size",s).apply();apply.set(p,s);};
  group.setOnCheckedChangeListener((g,id)->save.run());seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}public void onProgressChanged(SeekBar s,int p,boolean user){save.run();}});minus.setOnClickListener(v->seek.setProgress(Math.max(0,seek.getProgress()-1)));plus.setOnClickListener(v->seek.setProgress(Math.min(9,seek.getProgress()+1)));
  TextView all=text(a,"손글씨 모두 지우기",17);all.setGravity(Gravity.CENTER);box.addView(all,new LinearLayout.LayoutParams(-1,dp(a,52)));all.setOnClickListener(v->{popup.dismiss();new AlertDialog.Builder(a).setTitle("손글씨 모두 지우기").setMessage("현재 화면의 필기만 삭제합니다. 원본 글자와 사진은 유지됩니다.").setNegativeButton("취소",null).setPositiveButton("지우기",(d,n)->clear.run()).show();});popup.showAsDropDown(anchor,0,0);
 }
}
