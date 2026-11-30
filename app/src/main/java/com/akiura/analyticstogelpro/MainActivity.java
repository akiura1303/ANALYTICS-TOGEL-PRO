package com.akiura.analyticstogelpro;

import android.app.*;
import android.content.*;
import android.database.*;
import android.database.sqlite.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.text.*;
import java.util.*;

public class MainActivity extends Activity {
    static final int PICK_CSV=41, CREATE_CSV=42;
    static final int BG=Color.rgb(12,12,14), PANEL=Color.rgb(27,26,24), GOLD=Color.rgb(226,183,91), WHITE=Color.rgb(245,241,232), MUTED=Color.rgb(166,160,148);
    DB db; LinearLayout root, content; TextView countView, statusView; EditText marketField,dateField,numberField,urlField,filterField,fromDateField,toDateField,candidateLimitField; String activeMarket="Semua pasaran",filterFrom="",filterTo=""; int candidateLimit=10;
    android.content.SharedPreferences prefs;

    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);db=new DB(this);prefs=getSharedPreferences("settings",0);seedNovemberData();showHome();}
    TextView tv(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
    GradientDrawable shape(int color,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(18);d.setStroke(1,stroke);return d;}
    LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    void base(String eyebrow,String heading,String sub){
        ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(BG);
        root=column();root.setPadding(18,20,18,28);sc.addView(root);setContentView(sc);
        TextView e=tv(eyebrow,11,GOLD);e.setLetterSpacing(.2f);root.addView(e);
        TextView h=tv(heading,28,WHITE);h.setTypeface(Typeface.DEFAULT,Typeface.BOLD);root.addView(h);
        TextView s=tv(sub,11,MUTED);s.setPadding(0,4,0,18);root.addView(s);
        LinearLayout nav=row();nav.setPadding(0,4,0,16);root.addView(nav);
        String[][] items={{"BERANDA","home"},{"RIWAYAT","history"},{"ANALISIS","analysis"},{"SIMULASI","sim"},{"PENGATURAN","settings"}};
        for(String[] it:items){TextView b=tv(it[0],9,GOLD);b.setGravity(Gravity.CENTER);b.setPadding(7,11,7,11);b.setBackground(shape(PANEL,Color.rgb(85,67,37)));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(2,0,2,0);nav.addView(b,p);b.setOnClickListener(v->{if(it[1].equals("home"))showHome();else if(it[1].equals("history"))showHistory();else if(it[1].equals("analysis"))showAnalysis();else if(it[1].equals("sim"))showSimulation();else showSettings();});}
        content=column();root.addView(content);
    }
    void heading(String s){TextView t=tv(s,14,GOLD);t.setTypeface(null,Typeface.BOLD);t.setPadding(0,20,0,10);content.addView(t);}
    TextView label(String s){TextView t=tv(s,12,MUTED);t.setPadding(0,5,0,5);return t;}
    EditText marketEdit(String hint,String val){
        AutoCompleteTextView e=new AutoCompleteTextView(this);
        e.setSingleLine(true);e.setTextColor(WHITE);e.setHintTextColor(MUTED);e.setHint(hint);e.setTextSize(14);e.setPadding(14,10,14,10);e.setBackground(shape(PANEL,Color.rgb(87,69,39)));
        if(val!=null)e.setText(val);
        e.setThreshold(0);
        ArrayList<String> options=new ArrayList<>();options.add("Semua pasaran");options.addAll(Arrays.asList(MarketCatalog.NAMES));e.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_dropdown_item_1line,options));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=9;content.addView(e,p);
        e.setOnClickListener(v->e.showDropDown());
        return e;
    }
    EditText edit(String hint,String val){EditText e=new EditText(this);e.setSingleLine(true);e.setTextColor(WHITE);e.setHintTextColor(MUTED);e.setHint(hint);e.setTextSize(14);e.setPadding(14,10,14,10);e.setBackground(shape(PANEL,Color.rgb(87,69,39)));if(val!=null)e.setText(val);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=9;content.addView(e,p);return e;}
    Button btn(String text,Runnable action){Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setTextColor(Color.BLACK);b.setTextSize(13);b.setTypeface(null,Typeface.BOLD);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(GOLD));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=8;content.addView(b,p);b.setOnClickListener(v->action.run());return b;}
    void card(String text){TextView t=tv(text,13,WHITE);t.setPadding(15,14,15,14);t.setBackground(shape(PANEL,Color.rgb(83,66,38)));content.addView(t);}
    void hideKeyboard(){try{((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(root.getWindowToken(),0);}catch(Exception ignored){}}

    void showHome(){
        base("ANALYTICS / PERSONAL DATA LAB","TOGEL PRO","BLACK GOLD EDITION  •  OFFLINE FIRST");
        int count=scalar("SELECT COUNT(*) FROM draws");int markets=scalar("SELECT COUNT(DISTINCT market) FROM draws");
        LinearLayout hero=column();hero.setPadding(17,18,17,18);hero.setBackground(shape(PANEL,Color.rgb(121,91,43)));content.addView(hero);
        hero.addView(tv("TOTAL ARSIP TERSIMPAN",10,GOLD));TextView big=tv(String.valueOf(count),36,WHITE);big.setTypeface(null,Typeface.BOLD);hero.addView(big);hero.addView(tv(markets+" pasaran tercatat di perangkat",12,MUTED));
        heading("INPUT HASIL KELUARAN");
        marketField=marketEdit("Pilih / ketik nama pasaran",null);
        dateField=edit("Tanggal YYYY-MM-DD",new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date()));
        numberField=edit("Angka 2D / 3D / 4D (nol di depan boleh)",null);numberField.setInputType(2);
        btn("SIMPAN HASIL",()->saveDraw());
        heading("AKSES CEPAT");
        btn("IMPOR CSV DARI HP",()->pickCsv());
        btn("BUKA RIWAYAT DATA",()->showHistory());
        btn("LIHAT ANALISIS STATISTIK",()->showAnalysis());
        statusView=tv("Penyimpanan lokal aktif. Data tetap tersedia tanpa internet.",11,GOLD);statusView.setPadding(2,10,2,0);content.addView(statusView);
    }
    void saveDraw(){String m=marketField.getText().toString().trim(),d=dateField.getText().toString().trim(),n=numberField.getText().toString().trim();if(m.isEmpty()||!validDate(d)||!n.matches("\\d{2,4}")){toast("Periksa nama pasaran, tanggal, dan angka 2–4 digit.");return;}long id=insert(m,d,n);hideKeyboard();if(id==-1)toast("Data yang sama sudah tersimpan.");else toast("Hasil berhasil disimpan.");showHome();}
    boolean validDate(String d){try{SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd",Locale.US);f.setLenient(false);f.parse(d);return d.length()==10;}catch(Exception e){return false;}}
    long insert(String m,String d,String n){ContentValues c=new ContentValues();c.put("market",m);c.put("draw_date",d);c.put("number",n);return db.getWritableDatabase().insertWithOnConflict("draws",null,c,SQLiteDatabase.CONFLICT_IGNORE);}
    int scalar(String q){Cursor c=db.getReadableDatabase().rawQuery(q,null);int x=0;if(c.moveToFirst())x=c.getInt(0);c.close();return x;}

    void datePicker(EditText field){
        Calendar cal=Calendar.getInstance();
        try{String v=field.getText().toString().trim();if(validDate(v)){cal.setTime(new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(v));}}catch(Exception ignored){}
        new DatePickerDialog(this,(view,y,m,d)->field.setText(String.format(Locale.US,"%04d-%02d-%02d",y,m+1,d)),cal.get(Calendar.YEAR),cal.get(Calendar.MONTH),cal.get(Calendar.DAY_OF_MONTH)).show();
    }
    void addDateFilters(){
        heading("FILTER RENTANG TANGGAL");
        fromDateField=edit("Dari tanggal (YYYY-MM-DD)",filterFrom);
        toDateField=edit("Sampai tanggal (YYYY-MM-DD)",filterTo);
        fromDateField.setFocusable(false);toDateField.setFocusable(false);
        fromDateField.setOnClickListener(v->datePicker(fromDateField));toDateField.setOnClickListener(v->datePicker(toDateField));
        LinearLayout quick=row();quick.setPadding(0,0,0,8);content.addView(quick);
        String[] labels={"7 HARI","30 HARI","BULAN INI","3 BULAN","1 TAHUN","SEMUA"};
        for(String label:labels){TextView b=tv(label,9,GOLD);b.setGravity(Gravity.CENTER);b.setPadding(7,10,7,10);b.setBackground(shape(PANEL,Color.rgb(87,69,39)));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(2,0,2,0);quick.addView(b,p);b.setOnClickListener(v->applyDatePreset(label));}
    }
    void applyDatePreset(String preset){
        if(preset.equals("SEMUA")){filterFrom="";filterTo="";}
        else{
            Calendar end=Calendar.getInstance(),start=Calendar.getInstance();
            if(preset.equals("7 HARI"))start.add(Calendar.DAY_OF_YEAR,-6);
            else if(preset.equals("30 HARI"))start.add(Calendar.DAY_OF_YEAR,-29);
            else if(preset.equals("BULAN INI"))start.set(Calendar.DAY_OF_MONTH,1);
            else if(preset.equals("3 BULAN"))start.add(Calendar.MONTH,-3);
            else if(preset.equals("1 TAHUN"))start.add(Calendar.YEAR,-1);
            filterFrom=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(start.getTime());
            filterTo=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(end.getTime());
        }
        if(fromDateField!=null)fromDateField.setText(filterFrom);if(toDateField!=null)toDateField.setText(filterTo);
    }
    boolean readDateFilters(){
        String a=fromDateField==null?"":fromDateField.getText().toString().trim();
        String b=toDateField==null?"":toDateField.getText().toString().trim();
        if((!a.isEmpty()&&!validDate(a))||(!b.isEmpty()&&!validDate(b))||(!a.isEmpty()&&!b.isEmpty()&&a.compareTo(b)>0)){toast("Periksa rentang tanggal. Format harus YYYY-MM-DD.");return false;}
        filterFrom=a;filterTo=b;return true;
    }
    String filterSql(boolean includeMarket){
        StringBuilder w=new StringBuilder(" WHERE 1=1");
        if(includeMarket&&!activeMarket.equals("Semua pasaran"))w.append(" AND market=?");
        if(!filterFrom.isEmpty())w.append(" AND draw_date>=?");
        if(!filterTo.isEmpty())w.append(" AND draw_date<=?");
        return w.toString();
    }
    String[] filterArgs(boolean includeMarket){
        ArrayList<String>a=new ArrayList<>();if(includeMarket&&!activeMarket.equals("Semua pasaran"))a.add(activeMarket);
        if(!filterFrom.isEmpty())a.add(filterFrom);if(!filterTo.isEmpty())a.add(filterTo);
        return a.isEmpty()?null:a.toArray(new String[0]);
    }

    void showHistory(){
        base("ARSIP LOKAL","RIWAYAT DATA","Riwayat terpisah berdasarkan pasaran dan rentang tanggal.");
        EditText market=marketEdit("Pilih pasaran (Semua pasaran)",activeMarket);
        addDateFilters();
        btn("TERAPKAN FILTER",()->{activeMarket=market.getText().toString().trim().isEmpty()?"Semua pasaran":market.getText().toString().trim();if(readDateFilters())showHistory();});
        btn("EKSPOR SEMUA DATA KE CSV",()->exportCsv());
        Cursor c=db.getReadableDatabase().rawQuery("SELECT _id,market,draw_date,number FROM draws"+filterSql(true)+" ORDER BY draw_date DESC,_id DESC LIMIT 500",filterArgs(true));
        heading("HASIL TERSIMPAN (maks. 500 terbaru)");
        if(c.getCount()==0)card("Belum ada data untuk pasaran dan rentang tanggal ini.");
        while(c.moveToNext()){final long id=c.getLong(0);String m=c.getString(1),d=c.getString(2),n=c.getString(3);LinearLayout item=column();item.setPadding(13,12,13,12);item.setBackground(shape(PANEL,Color.rgb(78,63,38)));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=7;content.addView(item,p);item.addView(tv(m+"   •   "+d,11,GOLD));TextView val=tv(n,24,WHITE);val.setTypeface(null,Typeface.BOLD);item.addView(val);TextView del=tv("HAPUS CATATAN",10,MUTED);del.setPadding(0,6,0,0);item.addView(del);del.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("Hapus catatan "+m+" / "+d+" / "+n+"?").setNegativeButton("Batal",null).setPositiveButton("Hapus",(a,b)->{db.getWritableDatabase().delete("draws","_id=?",new String[]{String.valueOf(id)});showHistory();}).show());}
        c.close();
    }

    void showAnalysis(){
        base("STATISTIK DESKRIPTIF","ANALISIS DATA","Analisis arsip berdasarkan pasaran dan tanggal yang dipilih; bukan prediksi.");
        EditText market=marketEdit("Pilih pasaran (Semua pasaran)",activeMarket);
        addDateFilters();
        heading("JUMLAH KANDIDAT");
        candidateLimitField=edit("Jumlah kandidat per jenis (1–1000)",String.valueOf(candidateLimit));candidateLimitField.setInputType(2);
        btn("HITUNG ULANG",()->{
            activeMarket=market.getText().toString().trim().isEmpty()?"Semua pasaran":market.getText().toString().trim();
            if(!readDateFilters())return;
            String v=candidateLimitField.getText().toString().trim();
            if(!v.matches("\\d{1,4}")||Integer.parseInt(v)<1||Integer.parseInt(v)>1000){toast("Jumlah kandidat harus 1 sampai 1000.");return;}
            candidateLimit=Integer.parseInt(v);showAnalysis();
        });
        String where=filterSql(true);String[] args=filterArgs(true);
        Cursor c=db.getReadableDatabase().rawQuery("SELECT number FROM draws"+where,args);int total=c.getCount();int[][] freq=new int[4][10];int[] positionTotals=new int[4];int len2=0,len3=0,len4=0;
        while(c.moveToNext()){String n=c.getString(0);if(n.length()==2)len2++;if(n.length()==3)len3++;if(n.length()==4)len4++;for(int pos=0;pos<n.length();pos++){int bucket=4-n.length()+pos;int digit=n.charAt(pos)-'0';if(bucket>=0&&bucket<4&&digit>=0&&digit<=9){freq[bucket][digit]++;positionTotals[bucket]++;}}}c.close();
        card("PASARAN: "+activeMarket+"\nPERIODE: "+(filterFrom.isEmpty()?"awal arsip":filterFrom)+" s/d "+(filterTo.isEmpty()?"hari ini":filterTo)+"\nTOTAL DATA: "+total+"\n2D: "+len2+"   •   3D: "+len3+"   •   4D: "+len4);
        heading("FREKUENSI PER POSISI ANGKA");
        for(int b=0;b<4;b++){if(positionTotals[b]==0)continue;String title=b==0?"Posisi ribuan (4D)":b==1?"Posisi ratusan (3D/4D)":b==2?"Posisi puluhan (2D/3D/4D)":"Posisi satuan";StringBuilder x=new StringBuilder(title+"\n");for(int d=0;d<=9;d++)x.append(d).append(": ").append(freq[b][d]).append("   ");card(x.toString());}
        heading("DIGIT PALING SERING (GABUNGAN POSISI)");int[] all=new int[10];for(int b=0;b<4;b++)for(int d=0;d<10;d++)all[d]+=freq[b][d];StringBuilder ranking=new StringBuilder();for(int k=0;k<10;k++){int best=-1,bi=-1;for(int d=0;d<10;d++)if(all[d]>best){best=all[d];bi=d;}if(bi<0)break;ranking.append(k+1).append(". Digit ").append(bi).append(" — ").append(best).append(" kali\n");all[bi]=-1;}card(ranking.length()==0?"Belum ada data.":ranking.toString());
        heading("DAFTAR KANDIDAT EKSPERIMENTAL");
        card("Jumlah ditampilkan: "+candidateLimit+" kandidat untuk setiap jenis 2D, 3D, dan 4D. Urutan dihitung dari frekuensi historis tertimbang, bukan peluang menang dan tidak menjamin hasil.");
        if(total==0)card("Belum ada riwayat untuk filter ini. Impor atau masukkan hasil terlebih dahulu.");
        else for(int len:new int[]{2,3,4}){heading("DAFTAR "+len+"D");card(buildCandidates(activeMarket,len,candidateLimit,filterFrom,filterTo));}
    }

    String buildCandidates(String market,int len,int limit,String from,String to){
        StringBuilder sql=new StringBuilder("SELECT number FROM draws WHERE 1=1");ArrayList<String> args=new ArrayList<>();
        if(!market.equals("Semua pasaran")){sql.append(" AND market=?");args.add(market);}
        if(from!=null&&!from.isEmpty()){sql.append(" AND draw_date>=?");args.add(from);}
        if(to!=null&&!to.isEmpty()){sql.append(" AND draw_date<=?");args.add(to);}
        sql.append(" ORDER BY draw_date DESC,_id DESC LIMIT 10000");
        Cursor c=db.getReadableDatabase().rawQuery(sql.toString(),args.isEmpty()?null:args.toArray(new String[0]));
        double[][] weights=new double[4][10];int rows=0;
        while(c.moveToNext()){String n=c.getString(0);if(n==null||n.length()<2||n.length()>4)continue;double w=Math.pow(0.985,rows++);for(int p=0;p<n.length();p++){int bucket=4-n.length()+p;int digit=n.charAt(p)-'0';if(bucket>=0&&bucket<4&&digit>=0&&digit<=9)weights[bucket][digit]+=w;}}
        c.close();if(rows==0)return "Belum ada data.";
        double[][] prob=new double[len][10];
        for(int p=0;p<len;p++){int bucket=4-len+p;double sum=0;for(int d=0;d<10;d++)sum+=weights[bucket][d]+0.25;for(int d=0;d<10;d++)prob[p][d]=(weights[bucket][d]+0.25)/sum;}
        ArrayList<String> candidates=new ArrayList<>();ArrayList<Double> scores=new ArrayList<>();int max=(int)Math.pow(10,len);
        for(int value=0;value<max;value++){String number=String.format(Locale.US,"%0"+len+"d",value);double score=0;for(int p=0;p<len;p++)score+=Math.log(prob[p][number.charAt(p)-'0']);int at=0;while(at<scores.size()&&scores.get(at)>=score)at++;if(at<limit){scores.add(at,score);candidates.add(at,number);if(candidates.size()>limit){candidates.remove(limit);scores.remove(limit);}}}
        StringBuilder out=new StringBuilder("Dihitung dari "+rows+" catatan yang lolos filter.\n");for(int i=0;i<candidates.size();i++)out.append(i+1).append(".  ").append(candidates.get(i)).append("\n");return out.toString();
    }

    void showSimulation(){
        base("SIMULASI KOMBINASI","SIMULASI ANGKA","Acak murni untuk eksplorasi; tidak meningkatkan peluang menang.");
        EditText digits=edit("Panjang angka: 2, 3, atau 4","4");digits.setInputType(2);
        EditText amount=edit("Jumlah kombinasi (1–50)","10");amount.setInputType(2);
        btn("BUAT SIMULASI",()->{String ds=digits.getText().toString(),as=amount.getText().toString();if(!ds.matches("[234]")||!as.matches("\\d{1,2}")||Integer.parseInt(as)<1||Integer.parseInt(as)>50){toast("Pilih 2/3/4 digit dan jumlah 1 sampai 50.");return;}StringBuilder out=new StringBuilder("HASIL ACAK\n");Random r=new Random();int len=Integer.parseInt(ds),num=Integer.parseInt(as);for(int i=0;i<num;i++){StringBuilder x=new StringBuilder();for(int j=0;j<len;j++)x.append(r.nextInt(10));out.append(String.format(Locale.US,"%02d",i+1)).append("   ").append(x).append("\n");}new AlertDialog.Builder(this).setTitle("Simulasi selesai").setMessage(out.toString()).setPositiveButton("Tutup",null).setNeutralButton("Salin",(a,b)->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);cm.setPrimaryClip(ClipData.newPlainText("Simulasi",out.toString()));toast("Hasil disalin.");}).show();});
        heading("PENJELASAN");card("Simulasi menghasilkan kombinasi acak. Frekuensi masa lalu tidak membuat suatu angka lebih mungkin keluar pada pengundian berikutnya. Tidak ada jaminan hasil.");
    }

    void showSettings(){
        base("PREFERENSI APLIKASI","PENGATURAN","Kelola feed online dan cadangan arsip.");
        heading("SUMBER DATA ONLINE (CSV HTTPS)");
        urlField=edit("URL file CSV publik",prefs.getString("feed_url",""));
        card("Format CSV: pasaran,tanggal,angka\nContoh: Singapore,2026-11-30,0427\nSumber harus menyediakan CSV yang bisa diakses tanpa login. Aplikasi tidak mengambil data dari situs yang tidak menyediakan format terstruktur.");
        btn("SIMPAN URL SUMBER",()->{prefs.edit().putString("feed_url",urlField.getText().toString().trim()).apply();toast("URL sumber disimpan.");});
        btn("AMBIL DATA SEKARANG",()->syncOnline());
        btn("IMPOR CSV DARI HP",()->pickCsv());
        btn("EKSPOR CADANGAN CSV",()->exportCsv());
        btn("HAPUS SELURUH DATA",()->new AlertDialog.Builder(this).setMessage("Semua riwayat lokal akan dihapus permanen. Lanjutkan?").setNegativeButton("Batal",null).setPositiveButton("Hapus",(a,b)->{db.getWritableDatabase().delete("draws",null,null);showSettings();}).show());
        heading("TENTANG");card("ANALYTICS TOGEL PRO\nBlack Gold Edition\nVersi 1.0.0\nData tersimpan lokal pada perangkat. Statistik hanya bersifat deskriptif.");
    }

    void seedNovemberData(){
        if(prefs.getBoolean("november_2026_seeded",false))return;
        try{
            InputStream in=getAssets().open("november_2026_history.csv");
            BufferedReader reader=new BufferedReader(new InputStreamReader(in,"UTF-8"));
            int added=importCsv(reader);reader.close();in.close();
            prefs.edit().putBoolean("november_2026_seeded",true).apply();
            android.util.Log.i("AnalyticsTogelPro","Seeded November 2026 history: "+added);
        }catch(Exception e){android.util.Log.e("AnalyticsTogelPro","History seed failed",e);}
    }

    void pickCsv(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");startActivityForResult(i,PICK_CSV);}
    void exportCsv(){Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("text/csv");i.putExtra(Intent.EXTRA_TITLE,"analytics-togel-backup.csv");startActivityForResult(i,CREATE_CSV);}
    void writeCsv(Uri uri)throws Exception{OutputStream o=getContentResolver().openOutputStream(uri);BufferedWriter w=new BufferedWriter(new OutputStreamWriter(o,"UTF-8"));w.write("pasaran,tanggal,angka\n");Cursor c=db.getReadableDatabase().rawQuery("SELECT market,draw_date,number FROM draws ORDER BY draw_date",null);while(c.moveToNext())w.write(csv(c.getString(0))+","+csv(c.getString(1))+","+csv(c.getString(2))+"\n");c.close();w.flush();w.close();}
    String csv(String s){return "\"" + s.replace("\"","\"\"") + "\"";}
    @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(res!=RESULT_OK||data==null)return;Uri uri=data.getData();try{if(req==PICK_CSV){InputStream in=getContentResolver().openInputStream(uri);int n=importCsv(new BufferedReader(new InputStreamReader(in,"UTF-8")));in.close();toast(n+" baris baru berhasil diimpor.");showHistory();}else if(req==CREATE_CSV){writeCsv(uri);toast("Cadangan CSV berhasil dibuat.");}}catch(Exception e){toast("Gagal memproses file: "+e.getMessage());}}
    int importCsv(BufferedReader r)throws Exception{String line;int added=0;boolean first=true;SQLiteDatabase w=db.getWritableDatabase();w.beginTransaction();try{while((line=r.readLine())!=null){if(line.trim().isEmpty())continue;List<String>a=parseCsv(line);if(a.size()<3)continue;String m=a.get(0).trim(),d=a.get(1).trim(),n=a.get(2).trim();if(first&&m.toLowerCase(Locale.ROOT).contains("pasaran")){first=false;continue;}first=false;if(!m.isEmpty()&&validDate(d)&&n.matches("\\d{2,4}")){long id=insert(m,d,n);if(id!=-1)added++;}}w.setTransactionSuccessful();}finally{w.endTransaction();}return added;}
    List<String> parseCsv(String line){List<String> out=new ArrayList<>();StringBuilder b=new StringBuilder();boolean q=false;for(int i=0;i<line.length();i++){char ch=line.charAt(i);if(ch=='"'){if(q&&i+1<line.length()&&line.charAt(i+1)=='"'){b.append('"');i++;}else q=!q;}else if(ch==','&&!q){out.add(b.toString());b.setLength(0);}else b.append(ch);}out.add(b.toString());return out;}

    void syncOnline(){String link=prefs.getString("feed_url","").trim();if(link.isEmpty()&&urlField!=null)link=urlField.getText().toString().trim();if(!link.startsWith("https://")){toast("Masukkan dan simpan URL HTTPS CSV di Pengaturan.");return;}final String source=link;toast("Mengambil data CSV...");new Thread(()->{HttpURLConnection con=null;try{con=(HttpURLConnection)new URL(source).openConnection();con.setConnectTimeout(15000);con.setReadTimeout(25000);con.setRequestProperty("User-Agent","AnalyticsTogelPro/1.0");con.setInstanceFollowRedirects(true);int code=con.getResponseCode();if(code<200||code>=300)throw new IOException("HTTP "+code);BufferedReader r=new BufferedReader(new InputStreamReader(con.getInputStream(),"UTF-8"));int n=importCsv(r);r.close();runOnUiThread(()->{toast("Sinkronisasi selesai: "+n+" baris baru.");showHome();});}catch(Exception e){runOnUiThread(()->toast("Sinkronisasi gagal. Pastikan URL adalah file CSV HTTPS publik."));}finally{if(con!=null)con.disconnect();}}).start();}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}

    static class DB extends SQLiteOpenHelper{
        DB(Context c){super(c,"analytics_togel.db",null,2);}
        public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE draws (_id INTEGER PRIMARY KEY AUTOINCREMENT, market TEXT NOT NULL COLLATE NOCASE, draw_date TEXT NOT NULL, number TEXT NOT NULL, UNIQUE(market,draw_date,number))");d.execSQL("CREATE INDEX idx_draws_date ON draws(draw_date)");d.execSQL("CREATE INDEX idx_draws_market ON draws(market)");}
        public void onUpgrade(SQLiteDatabase d,int old,int now){if(old<2){try{d.execSQL("CREATE INDEX IF NOT EXISTS idx_draws_date ON draws(draw_date)");d.execSQL("CREATE INDEX IF NOT EXISTS idx_draws_market ON draws(market)");}catch(Exception ignored){}}}
    }
}
