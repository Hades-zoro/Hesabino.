package com.hesabino.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import java.text.DecimalFormat;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private final int bg=0xff101114, key=0xff292c33, orange=0xffff8a24;
    private TextView display, mode;
    private LinearLayout pad;
    private String current="0", stored="", operator="";
    private boolean fresh=true, scientific=false;
    private final ArrayList<String> history=new ArrayList<>();

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        build();
    }

    private void build() {
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(14,10,14,10);
        root.setBackgroundColor(bg);
        setContentView(root);

        TextView title=new TextView(this);
        title.setText("حسابینو");
        title.setTextColor(Color.WHITE);
        title.setTextSize(27);
        title.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        root.addView(title,new LinearLayout.LayoutParams(-1,52));

        LinearLayout tabs=new LinearLayout(this);
        root.addView(tabs,new LinearLayout.LayoutParams(-1,52));
        addTab(tabs,"معمولی",0);
        addTab(tabs,"علمی",1);
        addTab(tabs,"تبدیل واحد",2);
        addTab(tabs,"تاریخچه",3);

        display=new TextView(this);
        display.setText("0");
        display.setTextColor(Color.WHITE);
        display.setTextSize(40);
        display.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        display.setPadding(8,8,8,8);
        root.addView(display,new LinearLayout.LayoutParams(-1,0,1));

        mode=new TextView(this);
        mode.setTextColor(orange);
        mode.setGravity(Gravity.RIGHT);
        root.addView(mode,new LinearLayout.LayoutParams(-1,28));

        pad=new LinearLayout(this);
        pad.setOrientation(LinearLayout.VERTICAL);
        root.addView(pad,new LinearLayout.LayoutParams(-1,0,3));
        showKeys();
    }

    private void addTab(LinearLayout row,String label,int id) {
        Button b=new Button(this);
        b.setText(label);
        b.setTextSize(12);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setPadding(2,0,2,0);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(key));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);
        lp.setMargins(2,2,2,2);
        row.addView(b,lp);
        b.setOnClickListener(v->{
            if(id==2) showConverter();
            else if(id==3) showHistory();
            else { scientific=(id==1); mode.setText(scientific?"حالت علمی":""); showKeys(); }
        });
    }

    private void showKeys() {
        pad.removeAllViews();
        String[][] rows=scientific ? new String[][]{
            {"sin","cos","tan","√"},
            {"π","x²","log","("},
            {")","AC","⌫","÷"},
            {"7","8","9","×"},
            {"4","5","6","−"},
            {"1","2","3","+"},
            {"0",".","%","="}
        } : new String[][]{
            {"AC","⌫","%","÷"},
            {"7","8","9","×"},
            {"4","5","6","−"},
            {"1","2","3","+"},
            {"0",".","="}
        };
        for(String[] row:rows) {
            LinearLayout line=new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            for(String label:row) {
                Button b=new Button(this);
                b.setText(label);
                b.setTextSize(16);
                b.setAllCaps(false);
                b.setTextColor(Color.WHITE);
                b.setPadding(2,0,2,0);
                boolean action="÷×−+=".contains(label) || label.equals("=");
                b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(action?orange:key));
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);
                lp.setMargins(3,3,3,3);
                line.addView(b,lp);
                b.setOnClickListener(v->press(label));
            }
            pad.addView(line,new LinearLayout.LayoutParams(-1,0,1));
        }
    }

    private void press(String s) {
        try {
            if(s.equals("AC")) { current="0"; stored=""; operator=""; fresh=true; }
            else if(s.equals("⌫")) {
                if(!fresh && current.length()>1) current=current.substring(0,current.length()-1);
                else current="0";
            } else if(s.length()==1 && "0123456789.".contains(s)) {
                if(fresh) { current=s.equals(".")?"0.":s; fresh=false; }
                else if(!s.equals(".") || !current.contains(".")) current+=s;
            } else if(s.equals("π")) { current=String.valueOf(Math.PI); fresh=true; }
            else if(s.equals("sin")||s.equals("cos")||s.equals("tan")||s.equals("√")||s.equals("log")||s.equals("x²")) {
                double x=Double.parseDouble(current), y;
                switch(s) {
                    case "sin": y=Math.sin(Math.toRadians(x)); break;
                    case "cos": y=Math.cos(Math.toRadians(x)); break;
                    case "tan": y=Math.tan(Math.toRadians(x)); break;
                    case "√": y=Math.sqrt(x); break;
                    case "log": y=Math.log10(x); break;
                    default: y=x*x;
                }
                current=format(y); fresh=true;
            } else if(s.equals("%")) { current=format(Double.parseDouble(current)/100.0); fresh=true; }
            else if("÷×−+".contains(s) && s.length()==1) {
                stored=current; operator=s; fresh=true;
            } else if(s.equals("=") && !operator.isEmpty()) {
                double a=Double.parseDouble(stored), b=Double.parseDouble(current), result;
                switch(operator) {
                    case "+": result=a+b; break;
                    case "−": result=a-b; break;
                    case "×": result=a*b; break;
                    default: result=(b==0)?Double.NaN:a/b;
                }
                String expression=stored+" "+operator+" "+current+" = ";
                current=format(result);
                history.add(0,expression+current);
                operator=""; stored=""; fresh=true;
            }
        } catch(Exception e) { current="خطا"; operator=""; fresh=true; }
        display.setText(current);
    }

    private String format(double n) {
        if(Double.isNaN(n)||Double.isInfinite(n)) return "خطا";
        return new DecimalFormat("0.##########").format(n);
    }

    private void showHistory() {
        pad.removeAllViews();
        mode.setText("تاریخچه محاسبات");
        ScrollView scroll=new ScrollView(this);
        LinearLayout list=new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        if(history.isEmpty()) addHistoryText(list,"هنوز محاسبه‌ای ثبت نشده است");
        else for(String item:history) addHistoryText(list,item);
        Button clear=new Button(this);
        clear.setText("پاک کردن تاریخچه");
        clear.setAllCaps(false);
        clear.setOnClickListener(v->{history.clear();showHistory();});
        list.addView(clear);
        scroll.addView(list);
        pad.addView(scroll,new LinearLayout.LayoutParams(-1,-1));
    }

    private void addHistoryText(LinearLayout list,String text) {
        TextView t=new TextView(this);
        t.setText(text); t.setTextColor(Color.WHITE); t.setTextSize(18);
        t.setPadding(12,14,12,14);
        list.addView(t);
    }

    private void showConverter() {
        pad.removeAllViews();
        mode.setText("تبدیل واحد طول");
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        EditText value=new EditText(this);
        value.setSingleLine(true);
        value.setHint("مقدار را وارد کن");
        value.setInputType( android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL | android.text.InputType.TYPE_NUMBER_FLAG_SIGNED );
        value.setTextColor(Color.WHITE);
        value.setHintTextColor(0xffaaaaaa);
        Spinner from=new Spinner(this), to=new Spinner(this);
        String[] units={"متر","کیلومتر","سانتی‌متر","میلی‌متر"};
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,units);
        from.setAdapter(adapter); to.setAdapter(adapter);
        Button convert=new Button(this); convert.setText("تبدیل کن"); convert.setAllCaps(false);
        TextView result=new TextView(this); result.setTextColor(orange); result.setTextSize(24); result.setGravity(Gravity.CENTER);
        box.addView(value); box.addView(from); box.addView(to); box.addView(convert); box.addView(result);
        pad.addView(box,new LinearLayout.LayoutParams(-1,-1));
        convert.setOnClickListener(v->{
            try {
                double n=Double.parseDouble(value.getText().toString());
                double[] factor={1,1000,0.01,0.001};
                double meters=n*factor[from.getSelectedItemPosition()];
                result.setText(format(meters/factor[to.getSelectedItemPosition()])+" "+units[to.getSelectedItemPosition()]);
            } catch(Exception e) { result.setText("مقدار معتبر وارد کن"); }
        });
    }
}