package com.akiura.analyticstogelpro;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private static final int PICK_CSV = 41;
    private static final int BG = Color.rgb(12,12,14), PANEL = Color.rgb(28,27,25), GOLD = Color.rgb(225,180,75), WHITE = Color.rgb(245,241,231);
    private DB db; private LinearLayout root; private TextView countView, statsView, statusView; private EditText marketInput, dateInput, numberInput, urlInput;

    @Override public void onCreate(Bundle b) { super.onCreate(b); db = new DB(this); buildUi(); refresh(); }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this); scroll.setBackgroundColor(BG);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(20,22,20,28); scroll.addView(root);
        setContentView(scroll);
        TextView brand = text("ANALYTICS", 13, GOLD); brand.setLetterSpacing(.22f); root.addView(brand);
        TextView title = text("TOGEL PRO", 30, WHITE); title.setTypeface(null,1); root.addView(title);
        TextView sub = text("HISTORICAL DATA • OFFLINE ANALYTICS", 10, GOLD); sub.setPadding(0,2,0,20); root.addView(sub);
        LinearLayout stats = panel(); root.addView(stats);
        stats.addView(text("TOTAL DATA TERSIMPAN",11,GOLD)); countView=text("0",30,WHITE); countView.setTypeface(null,1); stats.addView(countView);
        root.addView(section("INPUT HASIL"));
        marketInput = field("Nama pasaran"); dateInput=field("Tanggal (YYYY-MM-DD)"); dateInput.setText(new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date())); numberInput=field("Angka keluaran (2D / 3D / 4D)");
        root.addView(marketInput); root.addView(dateInput); root.addView(numberInput);
        Button add=button("SIMPAN HASIL"); root.addView(add); add.setOnClickListener(v->save());
        root.addView(section("DATA & SINKRONISASI"));
        Button importBtn=button("IMPOR FILE CSV"); root.addView(importBtn); importBtn.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");startActivityForResult(i,PICK_CSV);});
        urlInput=field("URL CSV online (format: pasaran,tanggal,angka)"); root.addView(urlInput);
        Button sync=button("AMBIL DATA ONLINE"); root.addView(sync); sync.setOnClickListener(v->syncOnline());
        statusView=text("Offline siap • Data tersimpan di perangkat",12,GOLD); statusView.setPadding(0,10,0,8); root.addView(statusView);
        root.addView(section("ANALISIS FREKUENSI"));
        statsView=text("Belum ada data. Tambahkan hasil atau impor CSV.",14,WHITE); statsView.setPadding(14,14,14,14); statsView.setBackground(panelBg()); root.addView(statsView);
        TextView note=text("Catatan: statistik merangkum data lampau dan bukan prediksi atau jaminan hasil berikutnya.",11,Color.LTGRAY); note.setPadding(2,18,2,0); root.addView(note);
    }

    private TextView section(String s){TextView t=text(s,13,GOLD);t.setTypeface(null,1);t.setPadding(0,22,0,10);return t;}
    private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
    private LinearLayout panel(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(16,16,16,16);l.setBackground(panelBg());return l;}
    private android.graphics.drawable.GradientDrawable panelBg(){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(PANEL);d.setCornerRadius(18);d.setStroke(1,Color.rgb(95,75,38));return d;}
    private EditText field(String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setHintTextColor(Color.GRAY);e.setTextColor(WHITE);e.setTextSize(14);e.setPadding(14,8,14,8);e.setBackground(panelBg());LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=9;root.addView(e,p);return e;}
    private Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(Color.BLACK);b.setTextSize(13);b.setTypeface(null,1);b.setAllCaps(false);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(GOLD));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=9;root.addView(b,p);return b;}

    private void save(){String m=marketInput.getText().toString().trim(),d=dateInput.getText().toString().trim(),n=numberInput.getText().toString().trim();if(m.isEmpty()||d.isEmpty()||!n.matches("\\d{2,4}")){toast("Isi pasaran, tanggal, dan angka 2D/3D/4D.");return;}insert(m,d,n);numberInput.setText("");refresh();toast("Data tersimpan.");}
    private void insert(String market,String date,String number){SQLiteDatabase w=db.getWritableDatabase();ContentValues c=new ContentValues();c.put("market",market);c.put("draw_date",date);c.put("number",number);w.insertWithOnConflict("draws",null,c,SQLiteDatabase.CONFLICT_IGNORE);}

    private void refresh(){SQLiteDatabase r=db.getReadableDatabase();Cursor c=r.rawQuery("SELECT COUNT(*) FROM draws",null);int count=0;if(c.moveToFirst())count=c.getInt(0);c.close();countView.setText(String.valueOf(count)+" DATA");
        Cursor rows=r.rawQuery("SELECT number FROM draws",null);int[] freq=new int[10];int total=0;while(rows.moveToNext()){String n=rows.getString(0);if(n!=null&&n.length()>0){String last=n.substring(n.length()-1);int x=last.charAt(0)-'0';if(x>=0&&x<=9){freq[x]++;total++;}}}rows.close();
        StringBuilder s=new StringBuilder("FREKUENSI DIGIT TERAKHIR\n");for(int i=0;i<10;i++)s.append(i).append("  •  ").append(freq[i]).append(" kali\n");s.append("\nTotal digit dianalisis: ").append(total);statsView.setText(s.toString());
    }

    private void syncOnline(){String link=urlInput.getText().toString().trim();if(!link.startsWith("https://")){toast("Masukkan URL HTTPS file CSV yang tepercaya.");return;}statusView.setText("Mengambil data...");new Thread(()->{HttpURLConnection con=null;try{con=(HttpURLConnection)new URL(link).openConnection();con.setConnectTimeout(15000);con.setReadTimeout(20000);con.setRequestProperty("User-Agent","AnalyticsTogelPro/1.0");BufferedReader br=new BufferedReader(new InputStreamReader(con.getInputStream(),"UTF-8"));int added=readCsv(br);br.close();final int n=added;runOnUiThread(()->{statusView.setText("Sinkronisasi selesai • "+n+" baris baru");refresh();});}catch(Exception e){runOnUiThread(()->statusView.setText("Gagal mengambil CSV: periksa URL dan format sumber."));}finally{if(con!=null)con.disconnect();}}).start();}

    private int readCsv(BufferedReader br)throws Exception{String line;int added=0;boolean first=true;while((line=br.readLine())!=null){if(line.trim().isEmpty())continue;String[] a=line.split(",",-1);if(a.length<3)continue;String market=clean(a[0]),date=clean(a[1]),num=clean(a[2]);if(first&&market.toLowerCase(Locale.ROOT).contains("pasaran")){first=false;continue;}first=false;if(!market.isEmpty()&&!date.isEmpty()&&num.matches("\\d{2,4}")){long before=db.getReadableDatabase().compileStatement("SELECT COUNT(*) FROM draws").simpleQueryForLong();insert(market,date,num);long after=db.getReadableDatabase().compileStatement("SELECT COUNT(*) FROM draws").simpleQueryForLong();if(after>before)added++;}}return added;}
    private String clean(String s){s=s.trim();if(s.startsWith("\"")&&s.endsWith("\"")&&s.length()>1)s=s.substring(1,s.length()-1);return s;}
    @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(req==PICK_CSV&&res==RESULT_OK&&data!=null){Uri u=data.getData();try{InputStream in=getContentResolver().openInputStream(u);int n=readCsv(new BufferedReader(new InputStreamReader(in,"UTF-8")));in.close();refresh();toast(n+" data baru berhasil diimpor.");}catch(Exception e){toast("File CSV gagal dibaca.");}}}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}

    private static class DB extends SQLiteOpenHelper{
        DB(Activity a){super(a,"analytics_togel.db",null,1);}
        public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE draws (_id INTEGER PRIMARY KEY AUTOINCREMENT, market TEXT NOT NULL, draw_date TEXT NOT NULL, number TEXT NOT NULL, UNIQUE(market,draw_date,number))");}
        public void onUpgrade(SQLiteDatabase d,int oldV,int newV){}
    }
}
