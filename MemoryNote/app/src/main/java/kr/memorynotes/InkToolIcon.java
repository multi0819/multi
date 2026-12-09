package kr.memorynotes;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.widget.Button;
import android.view.Gravity;
final class InkToolIcon extends Drawable{
 final int kind,color;final Paint p=new Paint(3);
 InkToolIcon(int kind,int color){this.kind=kind;this.color=color;}
 public void draw(Canvas c){c.save();c.translate(getBounds().left,getBounds().top);c.scale(getBounds().width()/24f,getBounds().height()/24f);p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.8f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
 Path q=new Path();switch(kind){case 0:c.drawLine(12,3,12,21,p);c.drawLine(3,12,21,12,p);for(int i=0;i<4;i++){c.save();c.rotate(i*90,12,12);c.drawLine(12,3,9,6,p);c.drawLine(12,3,15,6,p);c.restore();}break;
 case 1:p.setPathEffect(new DashPathEffect(new float[]{3,3},0));c.drawRoundRect(3,3,21,21,4,4,p);p.setPathEffect(null);break;
 case 2:q.moveTo(4,20);q.lineTo(6,13);q.lineTo(17,2);q.lineTo(22,7);q.lineTo(11,18);q.close();c.drawPath(q,p);c.drawLine(14,5,19,10,p);break;
 case 3:q.moveTo(3,15);q.lineTo(13,4);q.quadTo(15,2,17,4);q.lineTo(22,9);q.lineTo(12,20);q.lineTo(8,20);q.close();c.drawPath(q,p);c.drawLine(7,11,16,19,p);break;
 case 4:c.drawLine(5,5,19,5,p);c.drawLine(12,5,12,19,p);c.drawLine(8,19,16,19,p);c.drawLine(5,5,5,8,p);c.drawLine(19,5,19,8,p);break;
 case 5:c.drawLine(4,20,14,10,p);c.drawLine(6,22,16,12,p);c.drawLine(17,2,17,7,p);c.drawLine(14,5,20,5,p);c.drawLine(22,10,19,10,p);c.drawCircle(16,10,2,p);break;
 case 6:c.drawLine(4,12,20,12,p);c.drawLine(4,12,9,7,p);c.drawLine(4,12,9,17,p);break;
 case 7:p.setStyle(Paint.Style.FILL);c.drawCircle(12,12,8,p);break;
 case 9:for(int j=0;j<6;j++){p.setColor(Color.HSVToColor(new float[]{j*60f,.7f,1f}));p.setStrokeWidth(3);c.drawArc(4,4,20,20,j*60,60,false,p);}p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawCircle(12,12,4,p);break;
 case 10:c.drawRoundRect(5,10,19,21,2,2,p);c.drawArc(8,2,16,15,180,180,false,p);break;
 default:c.drawRoundRect(5,10,19,21,2,2,p);c.drawArc(8,2,16,15,180,180,false,p);break;}c.restore();}
 public void setAlpha(int a){p.setAlpha(a);}public void setColorFilter(ColorFilter f){p.setColorFilter(f);}public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 static void apply(Button b,int kind,int color){InkToolIcon d=new InkToolIcon(kind,color);int px=Math.round(23*b.getResources().getDisplayMetrics().density);d.setBounds(0,0,px,px);b.setText("");b.setPadding(0,Math.round(9*b.getResources().getDisplayMetrics().density),0,0);b.setGravity(Gravity.CENTER);b.setCompoundDrawables(null,d,null,null);b.setCompoundDrawablePadding(0);b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(0);b.setMinimumHeight(0);}
}
