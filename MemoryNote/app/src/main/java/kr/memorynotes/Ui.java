package kr.memorynotes;
import android.app.*;import android.content.*;import android.graphics.Color;import android.graphics.Typeface;import android.graphics.drawable.GradientDrawable;import android.view.*;import android.widget.*;
public final class Ui {
 public org.json.JSONArray pictures=new org.json.JSONArray();
 public final Activity a;public final int bg,surface,ink,muted,green,line,answerColor,clozeColor,clozeTint;public final float scale;
 public Ui(Activity a){this.a=a;boolean dark=a.getPreferences(0).getBoolean("dark",false);bg=Color.parseColor(dark?"#111321":"#F7F7FC");surface=Color.parseColor(dark?"#1E2132":"#FFFFFF");ink=Color.parseColor(dark?"#ECEEF2":"#242437");muted=Color.parseColor(dark?"#A9ACC3":"#64667D");green=Color.parseColor(dark?"#BDABFF":"#6843D6");line=Color.parseColor(dark?"#363951":"#E1DFF0");answerColor=Color.parseColor(dark?"#8ABEFF":"#195CAC");clozeColor=Color.parseColor(dark?"#FFBF75":"#A64900");clozeTint=Color.parseColor(dark?"#49341E":"#FFF0DB");scale=a.getPreferences(0).getFloat("font",1f);}
 public int dp(float n){return (int)(n*a.getResources().getDisplayMetrics().density+.5f);}
 public LinearLayout col(){LinearLayout l=new LinearLayout(a);l.setOrientation(LinearLayout.VERTICAL);return l;}
 public LinearLayout row(){LinearLayout l=new LinearLayout(a);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 public GradientDrawable shape(int color,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;}
 public TextView text(String s,int size,int color){TextView t=new TextView(a);t.setText(s);t.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));t.setTextColor(color);t.setTextSize(size*scale);t.setLineSpacing(dp(3),1);return t;}
 public TextView study(String source,int size,boolean answer,boolean masked){return StudyTextRenderer.create(this,source,size,answer,masked);}
 public View studyContent(String source,int size,boolean answer,boolean masked){return StudyTextRenderer.content(this,source,size,answer,masked);}
 public View noteContent(Note n,String key,String source,int size,boolean answer,boolean masked){View view=StudyTextRenderer.content(this,source,size,answer,masked,ColorText.ranges(n,key));view.setTag("ink:"+key);return view;}
 public void studyEditor(EditText e,boolean answer){StudyTextRenderer.editor(this,e,answer);}
 public LinearLayout studyLegend(){LinearLayout legend=col();legend.addView(text("제목·문제",12,ink));legend.addView(text("답 전체  ·  파랑",12,answerColor));legend.addView(text("가림 문구  ·  주황",12,clozeColor));return legend;}
 public TextView title(String s){TextView t=text(s,27,ink);t.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));t.setPadding(0,dp(4),0,dp(4));return t;}
 public void gap(LinearLayout l,int h){View v=new View(a);l.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
 public LinearLayout card(LinearLayout parent){LinearLayout c=col();c.setPadding(dp(12),dp(10),dp(12),dp(10));c.setBackground(shape(surface,18));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(5),0,dp(7));parent.addView(c,p);return c;}
 public LinearLayout section(LinearLayout parent,String label,int kind){
  boolean dark=a.getPreferences(0).getBoolean("dark",false);
  String[] light={"#195CAC","#B12B35","#935000","#596775"};
  String[] night={"#8ABEFF","#FF9DA7","#FFBF75","#BDCBD8"};
  int accent=Color.parseColor((dark?night:light)[kind]);
  LinearLayout box=col();GradientDrawable border=shape(surface,14);border.setStroke(dp(2),accent);box.setBackground(border);
  LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);params.setMargins(0,dp(5),0,dp(12));parent.addView(box,params);
  LinearLayout header=col();header.setPadding(dp(16),dp(12),dp(16),dp(12));
  header.setBackgroundColor((accent&0x00FFFFFF)|(dark?0x24000000:0x10000000));
  TextView title=text(label,16,accent);title.setTypeface(null,Typeface.BOLD);header.addView(title);box.addView(header);
  View divider=new View(a);divider.setBackgroundColor(accent);box.addView(divider,new LinearLayout.LayoutParams(-1,dp(1)));
  LinearLayout body=col();body.setPadding(dp(16),dp(14),dp(16),dp(16));box.addView(body);return body;
 }
 private Button styledButton(String label,int foreground,int fill,int edge,Runnable action){
  Button b=new Button(a);b.setAllCaps(false);b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));b.setText(label);b.setTextSize(15*scale);b.setTextColor(foreground);b.setMinimumWidth(0);b.setMinWidth(0);b.setMinHeight(dp(44));b.setMinimumHeight(dp(44));b.setMaxLines(2);b.setEllipsize(android.text.TextUtils.TruncateAt.END);b.setPadding(dp(8),dp(6),dp(8),dp(6));
  android.graphics.drawable.StateListDrawable states=new android.graphics.drawable.StateListDrawable();
  GradientDrawable normal=shape(fill,12);normal.setStroke(dp(1),edge);
  GradientDrawable pressed=shape(edge,12);pressed.setStroke(dp(2),foreground);
  states.addState(new int[]{android.R.attr.state_pressed},pressed);states.addState(new int[]{},normal);b.setBackgroundTintList(null);b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x228B70FF),states,null));b.setStateListAnimator(null);b.setOnClickListener(v->action.run());
  LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);params.setMargins(0,dp(3),0,dp(3));b.setLayoutParams(params);return b;
 }
 public Button button(String s,Runnable f){boolean dark=a.getPreferences(0).getBoolean("dark",false);return styledButton(s,dark?Color.parseColor("#E3E7ED"):Color.parseColor("#45348C"),dark?Color.parseColor("#272A40"):Color.parseColor("#EEEBFC"),dark?Color.parseColor("#3D405B"):Color.parseColor("#DAD3F5"),f);}
 public Button primary(String s,Runnable f){boolean dark=a.getPreferences(0).getBoolean("dark",false);return styledButton(s,dark?Color.parseColor("#F4F7F8"):bg,dark?Color.parseColor("#7651DF"):green,dark?Color.parseColor("#A78AFF"):green,f);}
 public Button navigation(String label,boolean selected,Runnable action){if(!selected)return button(label,action);boolean dark=a.getPreferences(0).getBoolean("dark",false);Button b=styledButton(label,dark?Color.parseColor("#D5C9FF"):Color.parseColor("#493499"),dark?Color.parseColor("#393052"):Color.parseColor("#E4DCFF"),green,action);b.setTypeface(null,Typeface.BOLD);b.setSelected(true);b.setContentDescription(label+" · 선택됨");return b;}
 public Button answerButton(String s,Runnable f){boolean dark=a.getPreferences(0).getBoolean("dark",false);return styledButton(s,dark?Color.parseColor("#D5E8FF"):Color.parseColor("#154D8F"),dark?Color.parseColor("#293B50"):Color.parseColor("#E2EEFF"),answerColor,f);}
 public Button clozeButton(String s,Runnable f){boolean dark=a.getPreferences(0).getBoolean("dark",false);return styledButton(s,dark?Color.parseColor("#FFE3BC"):Color.parseColor("#853C00"),dark?Color.parseColor("#493D2C"):Color.parseColor("#FFF0D9"),clozeColor,f);}
 public void weighted(LinearLayout row,View v){if(v instanceof Button){Button b=(Button)v;b.setSingleLine(true);b.setEllipsize(android.text.TextUtils.TruncateAt.END);b.setTextSize(12*scale);b.setPadding(dp(3),dp(4),dp(3),dp(4));b.setTooltipText(b.getText());}row.addView(v,new LinearLayout.LayoutParams(0,-2,1));}
 public EditText edit(LinearLayout p,String label,String value,int lines){p.addView(text(label,13,muted));EditText e=new PictureEditText(a);e.setTextColor(ink);e.setHintTextColor(muted);e.setTextSize(16*scale);e.setText(value);e.setGravity(Gravity.TOP);e.setMinLines(lines);e.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);GradientDrawable field=shape(a.getPreferences(0).getBoolean("dark",false)?Color.parseColor("#171929"):Color.parseColor("#F8F7FF"),10);field.setStroke(dp(1),line);e.setBackground(field);e.setPadding(dp(12),dp(12),dp(12),dp(12));p.addView(e,new LinearLayout.LayoutParams(-1,-2));gap(p,10);return e;}
 public void setOptions(Spinner spinner,String[] values,int selected){
  ArrayAdapter<String> adapter=new ArrayAdapter<String>(a,android.R.layout.simple_spinner_item,values){
   private View item(String value,View recycled,boolean drop){
    TextView t=recycled instanceof TextView?(TextView)recycled:new TextView(a);
    t.setLayoutParams(new android.widget.AbsListView.LayoutParams(-1,-2));
    t.setText(value);t.setTextColor(ink);t.setTextSize((drop?15:13)*scale);
    t.setSingleLine(!drop);t.setMaxLines(drop?3:1);t.setEllipsize(android.text.TextUtils.TruncateAt.END);
    t.setIncludeFontPadding(true);t.setGravity(Gravity.CENTER_VERTICAL);
    t.setMinHeight(dp(drop?48:40));t.setPadding(dp(6),dp(5),dp(6),dp(5));
    t.setBackgroundColor(surface);return t;
   }
   public View getView(int pos,View old,ViewGroup parent){return item(getItem(pos),old,false);}
   public View getDropDownView(int pos,View old,ViewGroup parent){return item(getItem(pos),old,true);}
  };
  adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);spinner.setAdapter(adapter);spinner.setSelection(Math.max(0,selected));spinner.setPopupBackgroundDrawable(shape(surface,12));
  if(spinner.getBackground()!=null)spinner.getBackground().mutate().setTint(green);
 }
 public Spinner spinner(LinearLayout p,String label,String[] values,int selected){if(!label.isEmpty())p.addView(text(label,13,muted));Spinner spinner=new Spinner(a,Spinner.MODE_DROPDOWN);setOptions(spinner,values,selected);p.addView(spinner,new LinearLayout.LayoutParams(-1,-2));gap(p,10);return spinner;}
 public Spinner compactSpinner(LinearLayout parent,String label,String[] values,int selected){
  TextView caption=text(label,11,muted);caption.setIncludeFontPadding(false);parent.addView(caption);
  Spinner spinner=new Spinner(a,Spinner.MODE_DROPDOWN);
  ArrayAdapter<String> adapter=new ArrayAdapter<String>(a,android.R.layout.simple_spinner_item,values){
   private TextView item(int position,boolean drop){TextView t=new TextView(a);t.setText(getItem(position));t.setTextColor(ink);t.setTextSize((drop?14:12)*scale);t.setGravity(Gravity.CENTER_VERTICAL);t.setIncludeFontPadding(false);t.setPadding(dp(5),0,dp(5),0);t.setMinHeight(dp(drop?48:36));t.setBackgroundColor(surface);t.setSingleLine(!drop);if(!drop)t.setEllipsize(android.text.TextUtils.TruncateAt.END);return t;}
   public View getView(int position,View old,ViewGroup parent){return item(position,false);}
   public View getDropDownView(int position,View old,ViewGroup parent){return item(position,true);}
  };
  spinner.setAdapter(adapter);spinner.setSelection(Math.max(0,selected));spinner.setContentDescription(label);spinner.setPopupBackgroundDrawable(shape(surface,10));if(spinner.getBackground()!=null)spinner.getBackground().mutate().setTint(green);parent.addView(spinner,new LinearLayout.LayoutParams(-1,dp(40)));return spinner;
 }
 public EditText compactSearch(LinearLayout parent,String hint){EditText e=new EditText(a);e.setSingleLine(true);e.setHint(hint);e.setTextColor(ink);e.setHintTextColor(muted);e.setTextSize(13*scale);e.setPadding(dp(10),0,dp(10),0);GradientDrawable field=shape(bg,8);field.setStroke(dp(1),line);e.setBackground(field);parent.addView(e,new LinearLayout.LayoutParams(-1,dp(42)));return e;}
 public void confirm(String title,String message,Runnable yes){new AlertDialog.Builder(a).setTitle(title).setMessage(message).setNegativeButton("취소",null).setPositiveButton("확인",(d,w)->yes.run()).show();}
 public void message(String message){new AlertDialog.Builder(a).setMessage(message).setPositiveButton("확인",null).show();}
}
