package lk.cybertraffic.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.*;
import android.animation.ObjectAnimator;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private EditText address;
    private TextView status, response, transfer, visitors, note;
    private int pad(int n) { return (int)(n * getResources().getDisplayMetrics().density); }
    private GradientDrawable shape(int a, int b, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{a,b});
        d.setCornerRadius(pad(radius));
        if(stroke>0) d.setStroke(pad(1), Color.rgb(25,191,255));
        return d;
    }
    private TextView label(String text, int size) {
        TextView v = new TextView(this); v.setText(text); v.setTextColor(Color.WHITE); v.setTextSize(size); return v;
    }
    private void card(LinearLayout root, String heading, TextView value) {
        LinearLayout box = new LinearLayout(this); box.setOrientation(1); box.setPadding(pad(16),pad(14),pad(16),pad(14));
        box.setBackground(shape(Color.rgb(26,43,72),Color.rgb(13,20,38),18,1));
        TextView h=label(heading,12); h.setTextColor(Color.rgb(137,190,226)); h.setLetterSpacing(.08f); box.addView(h);
        value.setTextSize(25); value.setTypeface(Typeface.DEFAULT,Typeface.BOLD); value.setTextColor(Color.rgb(80,211,255)); value.setPadding(0,pad(7),0,0); box.addView(value);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,pad(7),0,pad(7)); root.addView(box,lp);
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(5,9,20)); getWindow().setNavigationBarColor(Color.rgb(5,9,20));
        ScrollView scroll=new ScrollView(this); scroll.setBackgroundColor(Color.rgb(5,9,20));
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setGravity(Gravity.CENTER_HORIZONTAL); root.setPadding(pad(20),pad(18),pad(20),pad(24)); scroll.addView(root); setContentView(scroll);

        ImageView logo=new ImageView(this); logo.setImageResource(lk.cybertraffic.app.R.drawable.cyber_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams logoLp=new LinearLayout.LayoutParams(pad(190),pad(190)); logoLp.gravity=Gravity.CENTER; root.addView(logo,logoLp);
        ObjectAnimator pulse=ObjectAnimator.ofFloat(logo,View.ALPHA,.72f,1f); pulse.setDuration(1500); pulse.setRepeatCount(ObjectAnimator.INFINITE); pulse.setRepeatMode(ObjectAnimator.REVERSE); pulse.setInterpolator(new AccelerateDecelerateInterpolator()); pulse.start();

        TextView title=label("CYBER-TRAFFIC LK",25); title.setTypeface(null,Typeface.BOLD); title.setTextColor(Color.rgb(91,200,255)); title.setGravity(Gravity.CENTER); root.addView(title);
        TextView sub=label("MONITOR  •  ALERT  •  STAY SAFE",10); sub.setTextColor(Color.rgb(185,147,255)); sub.setLetterSpacing(.12f); sub.setPadding(0,pad(5),0,pad(20)); root.addView(sub);
        address=new EditText(this); address.setSingleLine(true); address.setHint("https://your-website.com"); address.setTextColor(Color.WHITE); address.setHintTextColor(Color.GRAY); address.setPadding(pad(14),0,pad(14),0); address.setBackground(shape(Color.rgb(19,31,54),Color.rgb(12,18,34),14,1)); root.addView(address,new LinearLayout.LayoutParams(-1,pad(54)));
        Button check=new Button(this); check.setText("⚡  CHECK WEBSITE"); check.setTextColor(Color.WHITE); check.setAllCaps(false); check.setTextSize(15); check.setTypeface(null,Typeface.BOLD); check.setBackground(shape(Color.rgb(0,160,230),Color.rgb(111,55,210),16,0)); LinearLayout.LayoutParams checkLp=new LinearLayout.LayoutParams(-1,pad(54)); checkLp.setMargins(0,pad(12),0,pad(8)); root.addView(check,checkLp);
        status=label("●  Waiting for website",14); status.setTextColor(Color.rgb(255,205,93)); status.setPadding(0,pad(14),0,pad(4)); root.addView(status);
        response=label("—",25); transfer=label("—",25); visitors=label("Not configured",21);
        card(root,"RESPONSE TIME",response); card(root,"PAGE TRANSFER RATE (ESTIMATE)",transfer); card(root,"ACTIVE VISITORS",visitors);
        note=label("Visitor count needs a tracking endpoint installed on your website. This app cannot discover all visitors by itself. Transfer rate measures bytes received from the selected website, not your full ISP speed.",12); note.setTextColor(Color.rgb(156,170,193)); note.setPadding(pad(3),pad(12),pad(3),pad(8)); root.addView(note);
        check.setOnClickListener(v -> runCheck());
    }
    private String normalized(String raw) throws Exception {
        String s=raw.trim(); if(!s.startsWith("https://") && !s.startsWith("http://")) s="https://"+s;
        URL u=new URL(s); if(!u.getProtocol().equals("https")) throw new Exception("Use an HTTPS website address."); return s;
    }
    private byte[] get(String url, int timeout) throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection(); c.setConnectTimeout(timeout); c.setReadTimeout(timeout); c.setRequestMethod("GET"); c.setRequestProperty("User-Agent","CYBER-TRAFFIC-LK/1.0");
        try { InputStream in=c.getInputStream(); ByteArrayOutputStream out=new ByteArrayOutputStream(); byte[] b=new byte[8192]; int n; while((n=in.read(b))!=-1 && out.size()<2_000_000) out.write(b,0,n); in.close(); return out.toByteArray(); } finally { c.disconnect(); }
    }
    private void runCheck() {
        final String raw=address.getText().toString(); if(raw.trim().isEmpty()){status.setText("Enter a website address first.");return;}
        status.setText("◌  Checking website…");
        worker.execute(() -> {
            try {
                String base=normalized(raw); long start=System.nanoTime(); byte[] body=get(base,12000); long elapsed=Math.max(1,(System.nanoTime()-start)/1_000_000);
                double kbps=(body.length*8.0)/(elapsed);
                String speed=String.format(java.util.Locale.US,"%.1f Kbit/s",kbps);
                String active="Not configured";
                try { byte[] json=get(base.replaceAll("/$","")+"/cyber-traffic/active.json",5000); JSONObject obj=new JSONObject(new String(json,"UTF-8")); active=obj.optString("active","Not available")+" online"; } catch(Exception ignored) { }
                final String fSpeed=speed, fActive=active; final long fElapsed=elapsed;
                runOnUiThread(() -> { status.setText("●  Website reachable • HTTPS check completed"); status.setTextColor(Color.rgb(70,225,166)); response.setText(fElapsed+" ms"); transfer.setText(fSpeed); visitors.setText(fActive); });
            } catch(Exception e) { runOnUiThread(() -> { status.setText("●  Check failed: "+e.getMessage()); status.setTextColor(Color.rgb(255,110,130)); }); }
        });
    }
    @Override protected void onDestroy(){ super.onDestroy(); worker.shutdownNow(); }
}