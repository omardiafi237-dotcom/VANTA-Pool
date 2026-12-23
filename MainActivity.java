package com.vanta.pool.main;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import java.io.InputStream;
import android.graphics.BitmapFactory;
import com.vanta.pool.vision.BallDetector;

import com.vanta.pool.physics.TrajectoryCalculator;
import com.vanta.pool.overlay.AimAssistOverlayService;

public class MainActivity extends Activity {
    private EditText power, angle, spin;
    private EditText startX, startY, tableW, tableH;
    private TextView analysis;
    private static final int PICK_IMAGE = 4102;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        buildUi();
    }
    private EditText field(LinearLayout root,String hint,String value) {
        EditText e=new EditText(this); e.setSingleLine(true); e.setHint(hint);
        e.setText(value); e.setTextColor(0xffffffff); e.setHintTextColor(0xffaaaaaa);
        root.addView(e,new LinearLayout.LayoutParams(-1,-2)); return e;
    }
    private void buildUi() {
        LinearLayout root=new LinearLayout(this); root.setOrientation(1);
        root.setPadding(28,24,28,24); root.setBackgroundColor(0xff101018);
        TextView title=new TextView(this); title.setText("VANTA  /  POOL TRAJECTORY");
        title.setTextColor(0xff55eaff); title.setTextSize(22);
        root.addView(title);
        power=field(root,"Power 0–100","70");
        angle=field(root,"Angle degrees","25");
        spin=field(root,"Spin -1 to 1","0");
        startX=field(root,"Cue ball X (table units)","50");
        startY=field(root,"Cue ball Y (table units)","50");
        tableW=field(root,"Table width","100");
        tableH=field(root,"Table height","50");
        Button pick=new Button(this); pick.setText("ANALYZE GAME SCREENSHOT");
        root.addView(pick);
        pick.setOnClickListener(v -> { Intent i=new Intent(Intent.ACTION_GET_CONTENT); i.setType("image/*"); startActivityForResult(Intent.createChooser(i,"Choose 8 Ball Pool screenshot"),PICK_IMAGE); });
        analysis=new TextView(this); analysis.setTextColor(0xffb8f5ff); root.addView(analysis);
        Button calc=new Button(this); calc.setText("CALCULATE & UPDATE OVERLAY");
        root.addView(calc);
        calc.setOnClickListener(v -> calculate());
        Button start=new Button(this); start.setText("SHOW OVERLAY ON GAME");
        root.addView(start);
        start.setOnClickListener(v -> startOverlay());
        Button stop=new Button(this); stop.setText("STOP OVERLAY");
        root.addView(stop);
        stop.setOnClickListener(v -> stopService(new Intent(this,AimAssistOverlayService.class)));
        TextView note=new TextView(this);
        note.setText("Screenshot analysis is experimental. Review detected positions; it does not read game memory or control the game.");
        note.setTextColor(0xffcccccc); root.addView(note);
        setContentView(root);
    }
    private float val(EditText e,float fallback) {
        try { return Float.parseFloat(e.getText().toString()); }
        catch(Exception ex) { return fallback; }
    }
    private void calculate() {
        float w=val(tableW,100), h=val(tableH,50);
        float p=val(power,70), a=val(angle,25), s=val(spin,0);
        float[] path=TrajectoryCalculator.predictTrajectory(
                val(startX,w/2),val(startY,h/2),p,a,s,w,h,160);
        AimAssistOverlayService.latestPath=path;
        AimAssistOverlayService.latestPower=p;
        AimAssistOverlayService.latestAngle=a;
        AimAssistOverlayService.latestTableWidth=w;
        AimAssistOverlayService.latestTableHeight=h;
        Toast.makeText(this,"Trajectory calculated",Toast.LENGTH_SHORT).show();
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode!=PICK_IMAGE || resultCode!=RESULT_OK || data==null || data.getData()==null) return;
        try {
            Bitmap bitmap;
            if(Build.VERSION.SDK_INT>=28) bitmap=ImageDecoder.decodeBitmap(ImageDecoder.createSource(getContentResolver(),data.getData()));
            else { InputStream in=getContentResolver().openInputStream(data.getData()); bitmap=BitmapFactory.decodeStream(in); if(in!=null) in.close(); }
            if(bitmap==null) throw new IllegalArgumentException("Image could not be opened");
            BallDetector.Result result=BallDetector.detect(bitmap);
            if(result==null || result.balls.isEmpty()) { analysis.setText("No confident balls detected. Try a clear screenshot with the full table visible."); return; }
            float tw=100f, th=50f;
            tableW.setText("100"); tableH.setText("50");
            if(result.cueBall!=null) {
                float cx=(result.cueBall.x-result.left)/(float)(result.right-result.left)*tw;
                float cy=(result.cueBall.y-result.top)/(float)(result.bottom-result.top)*th;
                startX.setText(String.format(java.util.Locale.US,"%.1f",cx));
                startY.setText(String.format(java.util.Locale.US,"%.1f",cy));
                // Aim toward the nearest detected object ball as a first-pass guide.
                BallDetector.Ball target=null; double best=Double.MAX_VALUE;
                for(BallDetector.Ball ball:result.balls) { if(ball==result.cueBall) continue; double d=Math.hypot(ball.x-result.cueBall.x,ball.y-result.cueBall.y); if(d<best){best=d;target=ball;} }
                if(target!=null) {
                    double dx=target.x-result.cueBall.x, dy=target.y-result.cueBall.y;
                    angle.setText(String.format(java.util.Locale.US,"%.1f",Math.toDegrees(Math.atan2(dy,dx))));
                }
            }
            StringBuilder report=new StringBuilder("Detected ").append(result.balls.size()).append(" possible balls\n");
            report.append("Table bounds: ").append(result.right-result.left).append(" x ").append(result.bottom-result.top).append(" px\n");
            int n=0; for(BallDetector.Ball ball:result.balls) { report.append(++n).append(": (").append(ball.x).append(", ").append(ball.y).append(")\n"); if(n>=16) break; }
            report.append("Centers are approximate; check the screenshot before using the guide.");
            analysis.setText(report.toString());
            calculate();
            bitmap.recycle();
        } catch(Exception ex) { analysis.setText("Image analysis failed: "+ex.getMessage()); }
    }
    private void startOverlay() {
        if(Build.VERSION.SDK_INT>=23 && !Settings.canDrawOverlays(this)) {
            Intent i=new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:"+getPackageName()));
            startActivity(i); return;
        }
        startService(new Intent(this,AimAssistOverlayService.class));
    }
}
