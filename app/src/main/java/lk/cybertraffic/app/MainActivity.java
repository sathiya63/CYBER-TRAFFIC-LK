package lk.cybertraffic.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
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
    private TextView label(String text, int size) {
        TextView v = new TextView(this); v.setText(text); v.setTextColor(Color.WHITE); v.setTextSize(size); return v;
    }
    private void card(LinearLayout root, String heading, TextView value) {
        LinearLayout box = new LinearLayout(this); box.setOrientation(1); box.setPadding(pad(16),pad(14),pad(16),pad(14));
        box.setBackgroundColor(Color.rgb(27,32,49));
        TextView h=label(heading,13); h.setTextColor(Color.LTGRAY); box.addView(h);
        value.setTextSize(25); value.setTypeface(Typeface.DEFAULT,Typeface.BOLD); value.setPadding(0,pad(7),0,0); box.addView(value);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,pad(8),0,pad(8)); root.addView(box,lp);
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state); getWindow().setStatusBarColor(Color.rgb(12,16,29)); getWindow().setNavigationBarColor(Color.rgb(12,16,29));
        ScrollView scroll=new ScrollView(this); scroll.setBackgroundColor(Color.rgb(12,16,29));
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(pad(20),pad(24),pad(20),pad(24)); scroll.addView(root); setContentView(scroll);
        TextView title=label("CYBER-TRAFFIC LK",25); title.setTypeface(null,Typeface.BOLD); title.setTextColor(Color.rgb(91,180,255)); root.addView(title);
        TextView sub=label("WEBSITE • NETWORK • LIVE STATUS",11); sub.setTextColor(Color.LTGRAY); sub.setPadding(0,pad(6),0,pad(18)); root.addView(sub);
        address=new EditText(this); address.setSingleLine(true); address.setHint("https://your-website.com"); address.setTextColor(Color.WHITE); address.setHintTextColor(Color.GRAY); address.setPadding(pad(12),0,pad(12),0); address.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(91,180,255))); root.addView(address,new LinearLayout.LayoutParams(-1,pad(52)));
        Button check=new Button(this); check.setText("CHECK WEBSITE"); root.addView(check,new LinearLayout.LayoutParams(-1,-2));
        status=label("Waiting for website",16); status.setTextColor(Color.YELLOW); status.setPadding(0,pad(14),0,pad(4)); root.addView(status);
        response=label("—",25); transfer=label("—",25); visitors=label("Not configured",25);
        card(root,"RESPONSE TIME",response); card(root,"PAGE TRANSFER RATE (ESTIMATE)",transfer); card(root,"ACTIVE VISITORS",visitors);
        note=label("Visitor count needs a tracking endpoint installed on your website. This app cannot discover all visitors by itself. Transfer rate measures bytes received from the selected website, not your full ISP speed.",12); note.setTextColor(Color.LTGRAY); note.setPadding(0,pad(12),0,pad(8)); root.addView(note);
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
        status.setText("Checking website…");
        worker.execute(() -> {
            try {
                String base=normalized(raw); long start=System.nanoTime(); byte[] body=get(base,12000); long elapsed=Math.max(1,(System.nanoTime()-start)/1_000_000);
                double kbps=(body.length*8.0)/(elapsed); // kilobits per second, based on response body transfer
                String speed=String.format(java.util.Locale.US,"%.1f Kbit/s",kbps);
                String active="Not configured";
                try { byte[] json=get(base.replaceAll("/$","")+"/cyber-traffic/active.json",5000); JSONObject obj=new JSONObject(new String(json,"UTF-8")); active=obj.optString("active","Not available")+" online"; } catch(Exception ignored) { }
                final String fSpeed=speed, fActive=active; final long fElapsed=elapsed;
                runOnUiThread(() -> { status.setText("Website reachable • HTTP check completed"); response.setText(fElapsed+" ms"); transfer.setText(fSpeed); visitors.setText(fActive); });
            } catch(Exception e) { runOnUiThread(() -> status.setText("Check failed: "+e.getMessage())); }
        });
    }
    @Override protected void onDestroy(){ super.onDestroy(); worker.shutdownNow(); }
}
