package com.kocakotoyikama.app;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.text.*;
import java.util.*;

public class MainActivity extends Activity {
    private final String PREF="records";
    private JSONArray records;
    private LinearLayout root, summary;
    private EditText plate, model, phone, amount, expenseNote, expenseAmount;
    private Spinner payment;
    private TextView totals;
    private int gold=Color.rgb(201,162,39), dark=Color.rgb(18,18,18);
    @Override public void onCreate(Bundle b){ super.onCreate(b); getWindow().setStatusBarColor(dark); getWindow().setNavigationBarColor(dark); try{records=new JSONArray(getPreferences(0).getString(PREF,"[]"));}catch(Exception e){records=new JSONArray();} showHome(); }
    private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(8,8,8,8);return t;}
    private EditText edit(String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setTextColor(Color.WHITE);e.setHintTextColor(0xffaaaaaa);e.setPadding(14,8,14,8);e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(gold));return e;}
    private Button btn(String label,Runnable r){Button b=new Button(this);b.setText(label);b.setTextColor(Color.BLACK);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(gold));b.setOnClickListener(v->r.run());return b;}
    private void base(String title){root=new LinearLayout(this);root.setOrientation(1);root.setPadding(16,12,16,16);root.setBackgroundColor(dark);ScrollView sc=new ScrollView(this);sc.addView(root);setContentView(sc);TextView h=text(title,25,gold);h.setGravity(Gravity.CENTER);root.addView(h);}
    private void showHome(){base("KOÇAK OTO YIKAMA");root.addView(text("Günlük kasa özeti",18,Color.WHITE)); totals=text("",17,Color.WHITE);root.addView(totals);refreshTotals();root.addView(btn("+ Araç / Yıkama Kaydı",()->showSale()));root.addView(btn("+ Gider Ekle",()->showExpense()));root.addView(btn("Kayıtları Gör",()->showRecords()));root.addView(text("Kayıtlar telefonda yerel olarak saklanır.",12,0xffbbbbbb));}
    private void refreshTotals(){double total=0,cash=0,card=0,iban=0,expenses=0;String today=new SimpleDateFormat("yyyy-MM-dd",Locale.getDefault()).format(new Date());for(int i=0;i<records.length();i++){JSONObject o=records.optJSONObject(i);if(o==null||!today.equals(o.optString("date")))continue;double a=o.optDouble("amount");if("expense".equals(o.optString("type")))expenses+=a;else{total+=a;String p=o.optString("payment");if(p.equals("Nakit"))cash+=a;else if(p.equals("Kart"))card+=a;else iban+=a;}}totals.setText(String.format(Locale.getDefault(),"Ciro: %.2f TL\nNakit: %.2f TL\nKart: %.2f TL\nIBAN / Havale: %.2f TL\nGider: %.2f TL\nNet: %.2f TL",total,cash,card,iban,expenses,total-expenses));}
    private void save(JSONObject o){records.put(o);getPreferences(0).edit().putString(PREF,records.toString()).apply();}
    private JSONObject item(String type,double a){JSONObject o=new JSONObject();try{o.put("type",type);o.put("amount",a);o.put("date",new SimpleDateFormat("yyyy-MM-dd",Locale.getDefault()).format(new Date()));o.put("time",new SimpleDateFormat("HH:mm",Locale.getDefault()).format(new Date()));}catch(Exception ignored){}return o;}
    private void showSale(){base("ARAÇ / YIKAMA KAYDI");plate=edit("Plaka");model=edit("Araç modeli");phone=edit("Müşteri telefonu (isteğe bağlı)");amount=edit("Ücret (TL) - İç dış yıkama 500 TL");amount.setInputType(8194);payment=new Spinner(this);ArrayAdapter<String>a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Nakit","Kart","IBAN / Havale"});payment.setAdapter(a);for(EditText e:new EditText[]{plate,model,phone,amount})root.addView(e);root.addView(text("Ödeme türü",14,Color.WHITE));root.addView(payment);root.addView(btn("Kaydet",()->{String p=plate.getText().toString().trim();if(p.isEmpty()||amount.getText().toString().trim().isEmpty()){toast("Plaka ve ücret gerekli.");return;}try{JSONObject o=item("sale",Double.parseDouble(amount.getText().toString().replace(',','.')));o.put("plate",p.toUpperCase(Locale.ROOT));o.put("model",model.getText().toString());o.put("phone",phone.getText().toString());o.put("payment",payment.getSelectedItem().toString());save(o);toast("Yıkama kaydedildi.");showHome();}catch(Exception ex){toast("Ücreti kontrol et.");}}));root.addView(btn("Ana sayfa",()->showHome()));}
    private void showExpense(){base("GİDER EKLE");expenseNote=edit("Gider açıklaması");expenseAmount=edit("Tutar (TL)");expenseAmount.setInputType(8194);root.addView(expenseNote);root.addView(expenseAmount);root.addView(btn("Gideri Kaydet",()->{try{double v=Double.parseDouble(expenseAmount.getText().toString().replace(',','.'));if(v<=0)throw new Exception();JSONObject o=item("expense",v);o.put("note",expenseNote.getText().toString());save(o);toast("Gider kaydedildi.");showHome();}catch(Exception e){toast("Geçerli tutar gir.");}}));root.addView(btn("Ana sayfa",()->showHome()));}
    private void showRecords(){base("SON KAYITLAR");for(int i=records.length()-1;i>=0;i--){JSONObject o=records.optJSONObject(i);if(o==null)continue;String line=o.optString("date")+" "+o.optString("time")+" | "+(o.optString("type").equals("expense")?"GİDER: "+o.optString("note"):o.optString("plate")+" - "+o.optString("payment"))+" | "+o.optDouble("amount")+" TL";root.addView(text(line,14,Color.WHITE));}root.addView(btn("Ana sayfa",()->showHome()));}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}
