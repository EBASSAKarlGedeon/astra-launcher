package local.astra;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.tv.TvContract;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;

public class Home extends Activity implements View.OnClickListener {
    FrameLayout root;
    BitmapDrawable sky;
    float scale;
    boolean en;
    int page;
    final int white=Color.WHITE, ink=0xff20243a;
    int px(int n){return Math.round(n*scale);}
    String lang(String fr,String eng){return en?eng:fr;}
    public void onCreate(Bundle state){
        super.onCreate(state);
        en=getPreferences(0).getBoolean("en",false);
        root=new FrameLayout(this);
        scale=getResources().getDisplayMetrics().widthPixels/1280f;
        try(InputStream in=getAssets().open("dusk.webp")){
            BitmapFactory.Options opt=new BitmapFactory.Options();
            opt.inPreferredConfig=Bitmap.Config.RGB_565;
            sky=new BitmapDrawable(getResources(),BitmapFactory.decodeStream(in,null,opt));
            sky.setGravity(Gravity.FILL);
            root.setBackground(sky);
        }catch(IOException e){root.setBackgroundColor(ink);}
        setContentView(root);
        show(0);
    }
    GradientDrawable box(int color,boolean focus){
        GradientDrawable d=new GradientDrawable();
        d.setColor(color);d.setCornerRadius(px(13));
        if(focus)d.setStroke(px(4),white);
        return d;
    }
    TextView add(TextView v,String label,int x,int y,int w,int h,int size,int fg,int bg,Object action){
        v.setText(label);v.setTextSize(0,px(size));v.setTextColor(fg);
        v.setGravity(action==null?Gravity.CENTER_VERTICAL:Gravity.CENTER);
        v.setSingleLine();v.setIncludeFontPadding(false);
        v.setTypeface(Typeface.create("sans-serif-medium",0));
        if(action!=null){
            v.setTag(action);v.setFocusable(true);v.setOnClickListener(this);
            StateListDrawable states=new StateListDrawable();
            states.addState(new int[]{android.R.attr.state_focused},box(bg==white?0xffffda95:bg,true));
            states.addState(new int[]{},box(bg,false));
            v.setBackground(states);
            v.setDefaultFocusHighlightEnabled(false);
        }
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(px(w),px(h));
        p.leftMargin=px(x);p.topMargin=px(y);root.addView(v,p);
        return v;
    }
    TextView tile(String s,int x,int y,int w,int h,int size,int bg,Object action){
        return add(new TextView(this),s,x,y,w,h,size,bg==white?Color.BLACK:white,bg,action);
    }
    void clock(String format,int y,int h,int size){
        TextClock c=new TextClock(this);
        add(c,"",72,y,650,h,size,white,0,null);
        c.setFormat12Hour(format);c.setFormat24Hour(format);
        c.setTypeface(Typeface.create(size>50?"sans-serif-light":"sans-serif",0));
    }
    void show(int n){
        page=n;root.removeAllViews();
        tile("✦ Astra",70,30,220,52,33,0,null);
        String[] tabs={lang("Accueil","Home"),"Apps",lang("Sources","Inputs")};
        for(int i=0;i<3;i++)tile(tabs[i],433+i*140,32,134,48,21,n==i?ink:0,i);
        tile(en?"FR":"EN",1030,32,74,48,20,0,3);
        tile("⚙",1122,29,76,54,33,0,"settings").setContentDescription(lang("Paramètres","Settings"));
        if(n==0){
            clock("HH:mm",139,122,104);
            clock(en?"EEEE, MMMM d":"EEEE d MMMM",264,38,25);
            tile(lang("Mes favoris","Favorites"),70,351,600,42,24,0,null);
            String[] names={"▶ YouTube","NETFLIX","▶ WeTV","EShare",lang("Navigateur","Browser"),"Play Store"};
            String[] pkgs={"com.google.android.youtube.tv","com.netflix.mediaclient","com.ktcp.osvideo","com.ecloud.eshare.server","com.android.browser","com.android.vending"};
            int[] colors={white,0xff100f13,0xff105acf,0xff057464,0xff944426,0xff303754};
            for(int i=0;i<6;i++){
                TextView b=tile(names[i],70+i*193,405,175,106,24,colors[i],pkgs[i]);
                if(i==1)b.setTextColor(0xffff2335);
                if(i==0)b.requestFocus();
            }
        }
        if(n==1){apps();return;}
        int y=n==0?584:256;
        tile(n==0?lang("Accès rapide","Quick access"):tabs[2],70,y-57,500,42,24,0,null);
        String[] names={lang("TV en direct","Live TV"),"HDMI 1","HDMI 2","Miracast",lang("Mes fichiers","My files")};
        String[] targets={"com.android.tv","1","2","com.droidlogic.miracast","com.cultraview.newfilemanager"};
        for(int i=0;i<5;i++){
            TextView b=tile(names[i],70+i*231,y,215,76,21,ink,targets[i]);
            if(n==2&&i==0)b.requestFocus();
        }
    }
    void apps(){
        GridLayout grid=new GridLayout(this);grid.setColumnCount(4);
        ScrollView scroll=new ScrollView(this);scroll.addView(grid);
        scroll.setBackgroundColor(0xeb101329);
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(px(1160),px(535));
        lp.leftMargin=px(60);lp.topMargin=px(128);root.addView(scroll,lp);
        PackageManager pm=getPackageManager();
        Set<String> seen=new HashSet<>();
        for(String category:new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER,Intent.CATEGORY_LAUNCHER}){
            for(ResolveInfo info:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(category),0)){
                String pkg=info.activityInfo.packageName;
                if(!seen.add(pkg)||pkg.equals(getPackageName()))continue;
                TextView b=tile(info.loadLabel(pm).toString(),0,0,0,0,21,ink,pkg);
                root.removeView(b);
                GridLayout.LayoutParams p=new GridLayout.LayoutParams();
                p.width=px(268);p.height=px(90);p.setMargins(px(10),px(10),px(10),px(10));
                grid.addView(b,p);
                if(grid.getChildCount()==1)b.requestFocus();
            }
        }
    }
    public void onClick(View v){
        Object tag=v.getTag();
        if(tag instanceof Integer){
            int n=(Integer)tag;
            if(n==3){en=!en;getPreferences(0).edit().putBoolean("en",en).apply();n=page;}
            show(n);return;
        }
        String pkg=(String)tag;
        try{
            Intent i;
            if(pkg.equals("settings"))i=new Intent(android.provider.Settings.ACTION_SETTINGS);
            else if(pkg.length()==1)i=new Intent(Intent.ACTION_VIEW,TvContract.buildChannelUriForPassthroughInput(
                "com.droidlogic.tvinput/.services.Hdmi"+pkg+"InputService/HW"+(pkg.equals("1")?"5":"6")));
            else{
                i=getPackageManager().getLeanbackLaunchIntentForPackage(pkg);
                if(i==null)i=getPackageManager().getLaunchIntentForPackage(pkg);
            }
            if(i==null)throw new ActivityNotFoundException();
            startActivity(i);
        }catch(ActivityNotFoundException|SecurityException ex){
            Toast.makeText(this,lang("Indisponible","Unavailable"),Toast.LENGTH_SHORT).show();
        }
    }
    public void onBackPressed(){if(page!=0)show(0);else super.onBackPressed();}
}
