package kr.memorynotes;
import java.time.LocalDate;
import android.content.Context;
public final class ReviewScheduler {
 static final int[] DEFAULT={1,3,7,14,30};
 static final String[] LABELS={"모름","헷갈림","첫 암기 성공","두 번째 연속 성공","세 번째 이상 연속 성공"};
 public static int slot(int rating,int streak){if(rating<0||rating>2)throw new IllegalArgumentException("rating");return rating<2?rating:streak<=0?2:streak==1?3:4;}
 public static int days(Context c,int rating,int streak){int i=slot(rating,streak);return Math.max(1,Math.min(365,c.getSharedPreferences("review_schedule",0).getInt("days"+i,DEFAULT[i])));}
 public static LocalDate next(LocalDate today,int rating,int streak){return today.plusDays(DEFAULT[slot(rating,streak)]);}
 public static LocalDate next(Context c,LocalDate today,int rating,int streak){return today.plusDays(days(c,rating,streak));}
 public static int streak(int rating,int previous){return rating==2?previous+1:0;}
 static void panel(MainActivity a,android.widget.LinearLayout parent){android.widget.LinearLayout card=a.u.card(parent);card.addView(a.u.text("자동 복습 주기",19,a.u.ink));StringBuilder summary=new StringBuilder();for(int i=0;i<5;i++)summary.append(LABELS[i]).append(" · ").append(days(a,i<2?i:2,Math.max(0,i-2))).append("일 후\n");card.addView(a.u.text(summary.toString().trim(),14,a.u.muted));card.addView(a.u.button("복습 주기 변경",()->{android.widget.LinearLayout form=a.u.col();android.widget.EditText[] fields=new android.widget.EditText[5];for(int i=0;i<5;i++){fields[i]=a.u.edit(form,LABELS[i],""+days(a,i<2?i:2,Math.max(0,i-2)),1);fields[i].setInputType(android.text.InputType.TYPE_CLASS_NUMBER);}android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(a).setTitle("복습 간격 (일)").setView(form).setNegativeButton("취소",null).setNeutralButton("기본값",(d,n)->{a.getSharedPreferences("review_schedule",0).edit().clear().apply();a.show("설정");}).setPositiveButton("저장",null).create();dialog.setOnShowListener(d->dialog.getButton(-1).setOnClickListener(v->{int[] values=new int[5];try{for(int i=0;i<5;i++){values[i]=Integer.parseInt(fields[i].getText().toString());if(values[i]<1||values[i]>365)throw new IllegalArgumentException();}}catch(Exception ex){a.u.message("1~365일 사이로 입력하세요.");return;}android.content.SharedPreferences.Editor e=a.getSharedPreferences("review_schedule",0).edit();for(int i=0;i<5;i++)e.putInt("days"+i,values[i]);e.apply();dialog.dismiss();a.show("설정");}));dialog.show();}));card.addView(a.u.text("변경된 간격은 이후 평가부터 적용됩니다.",12,a.u.muted));}
}
