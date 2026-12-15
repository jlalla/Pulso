package app.pulso.timer;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    SharedPreferences prefs;
    Routine plan=new Routine();
    String[] fields={"Rondas","Ejercicios por ronda","Ejercicio","Entre ejercicios","Entre rondas"};
    String[] phases={"Preparate","Ejercicio","Descanso","Fin de ronda"};
    int bg,card,ink,soft,accent,black=0xff171a20;
    boolean dark,paused;
    LinearLayout page;
    TextView[] values=new TextView[5];
    TextView total,clock,label,info,next,pause;
    ProgressBar progress;
    Handler handler=new Handler(Looper.getMainLooper());
    ToneGenerator tone;
    List<Routine.Step> steps;
    int index=-1;
    long deadline,left;
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    String time(int s){return String.format(Locale.US,"%02d:%02d",s/60,s%60);}
    String[] names=new String[99];
    boolean sound;
    int beep=-1, lastCue=-1;
    TextView remainingTotal;
    String data(){String result=Arrays.toString(plan.v).replaceAll("[^0-9,]","");
        for(int i=0;i<plan.v[1];i++)result+="|"+android.net.Uri.encode(names[i]==null?"":names[i]);
        return result;
    }
    void load(String data){
        String[] parts=data.split("[|]",-1);
        Arrays.fill(names,"");
        for(int i=1;i<parts.length;i++)names[i-1]=android.net.Uri.decode(parts[i]);
        plan.v=Arrays.stream(parts[0].split(",")).mapToInt(Integer::parseInt).toArray();}
    public void onCreate(Bundle state){
        super.onCreate(state);
        prefs=getSharedPreferences("local",0);
        sound=prefs.getBoolean("sound",true);
        dark=prefs.getBoolean("dark",(getResources().getConfiguration().uiMode&48)==32);
        load(prefs.getString("last",data()));
        try{tone=new ToneGenerator(AudioManager.STREAM_MUSIC,75);}catch(RuntimeException ignored){}
        if(Build.VERSION.SDK_INT>=33)getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0,()->{
            if(index>=0)stopPrompt();else finish();
        });
        home();
        if(state!=null && state.getInt("index",-1)>=0){
            lastCue=state.getInt("cue",-1);
            index=state.getInt("index");paused=state.getBoolean("paused");
            deadline=state.getLong("end");left=state.getLong("left");runScreen();
        }
    }
    protected void onSaveInstanceState(Bundle b){
        super.onSaveInstanceState(b);
        b.putInt("cue",lastCue);
        b.putInt("index",index);b.putBoolean("paused",paused);
        b.putLong("end",deadline);b.putLong("left",left);
    }
    protected void onDestroy(){handler.removeCallbacksAndMessages(null);if(tone!=null)tone.release();super.onDestroy();}
    LinearLayout box(LinearLayout parent,boolean horizontal){
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(horizontal?0:1);l.setGravity(Gravity.CENTER_VERTICAL);
        parent.addView(l,-1,-2);return l;
    }
    void fill(View v,int color,int radius){
        GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));v.setBackground(g);
    }
    void gap(int h){page.addView(new View(this),1,dp(h));}
    TextView text(LinearLayout p,String s,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
        t.setTypeface(Typeface.create("sans-serif",bold?1:0));t.setGravity(Gravity.CENTER);
        p.addView(t,new LinearLayout.LayoutParams(p.getOrientation()==0?0:-1,-2,p.getOrientation()==0?1:0));
        return t;
    }
    void align(TextView t){t.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);}
    TextView button(LinearLayout p,String s,boolean main,Runnable action){
        TextView t=text(p,s,16,main?black:ink,true);
        fill(t,main?accent:card,18);t.setMinHeight(dp(main?58:48));
        t.setOnClickListener(v->action.run());return t;
    }
    void screen(){
        bg=dark?0xff101316:0xfff1f3ef;card=dark?0xff20252a:Color.WHITE;
        ink=dark?0xfff8faf6:black;soft=dark?0xffb6c1c4:0xff535e62;accent=0xffc5f774;
        ScrollView root=new ScrollView(this);root.setBackgroundColor(bg);
        root.setSystemUiVisibility(dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        root.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(0,i.getSystemWindowInsetTop(),0,i.getSystemWindowInsetBottom());return i;
        });
        page=new LinearLayout(this);page.setOrientation(1);
        page.setPadding(dp(18),dp(16),dp(18),dp(22));root.addView(page);setContentView(root);
    }
    void home(){
        handler.removeCallbacksAndMessages(null);index=-1;
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        screen();
        LinearLayout bar=box(page,true);
        align(text(bar,"Pulso",29,ink,true));
        LinearLayout themes=new LinearLayout(this);
        themes.setPadding(dp(4),dp(4),dp(4),dp(4));
        fill(themes,card,28);
        bar.addView(themes,dp(128),dp(56));
        for(boolean night:new boolean[]{false,true}){
            boolean active=dark==night;
            TextView option=button(themes,night?"☾":"☀",false,()->{
                if(dark==night)return;
                dark=night;prefs.edit().putBoolean("dark",dark).apply();home();
            });
            option.setContentDescription(night?"Modo oscuro":"Modo claro");
            option.setSelected(active);
            option.setTextSize(24);
            option.setTextColor(active?black:soft);
            fill(option,active?accent:card,24);
        }
        gap(16);
        LinearLayout hero=box(page,true);fill(hero,accent,24);hero.setPadding(dp(18),dp(14),dp(18),dp(14));
        total=text(hero,time(plan.total()),36,black,true);align(total);
        text(hero,"Duración total",14,black,true);
        for(int i=0;i<5;i++){
            if(i==0||i==2){gap(17);align(text(page,i==0?"Estructura":"Tiempos  ·  min:seg",15,soft,true));}
            gap(6);int k=i;
            LinearLayout row=box(page,true);fill(row,card,16);row.setPadding(dp(14),dp(4),dp(4),dp(4));
            align(text(row,fields[i],15,ink,true));
            TextView minus=button(row,"−",false,()->change(k,-1));
            TextView val=values[i]=button(row,i<2?""+plan.v[i]:time(plan.v[i]),false,()->edit(k));
            TextView plus=button(row,"+",false,()->change(k,1));
            for(TextView t:new TextView[]{minus,val,plus}){
                t.setLayoutParams(new LinearLayout.LayoutParams(dp(t==val?68:46),dp(48)));
                if(t!=val)t.setTextSize(23);
                t.setContentDescription((t==val?"Editar "+val.getText():t==minus?"Reducir":"Aumentar")+" "+fields[k]);
            }
        }
        gap(10);
        LinearLayout options=box(page,true);
        button(options,"Poner nombres",false,this::exerciseNames);
        options.addView(new View(this),dp(10),1);
        TextView audio=button(options,sound?"Sonido: sí":"Sonido: no",false,()->{});
        audio.setOnClickListener(v->{
            sound=!sound;prefs.edit().putBoolean("sound",sound).apply();
            audio.setText(sound?"Sonido: sí":"Sonido: no");
            if(sound&&tone!=null)tone.startTone(ToneGenerator.TONE_PROP_BEEP,120);
        });
        gap(10);LinearLayout actions=box(page,true);
        button(actions,"Mis rutinas",false,this::library);actions.addView(new View(this),dp(10),1);
        button(actions,"Guardar",false,this::save);
        gap(12);button(page,"Empezar  ▶",true,()->{index=0;lastCue=beep=-1;paused=false;deadline=now()+5000;runScreen();});
        gap(9);text(page,"5 segundos de preparación antes de empezar",13,soft,false);
    }
    void exerciseNames(){
        ScrollView scroll=new ScrollView(this);
        LinearLayout list=new LinearLayout(this);list.setOrientation(1);
        list.setPadding(dp(20),0,dp(20),0);scroll.addView(list);
        EditText[] inputs=new EditText[plan.v[1]];
        for(int i=0;i<inputs.length;i++){
            LinearLayout row=box(list,true);
            TextView number=text(row,""+(i+1),15,soft,true);
            number.setLayoutParams(new LinearLayout.LayoutParams(dp(34),-2));
            EditText field=new EditText(this);inputs[i]=field;
            field.setSingleLine();field.setHint("Ejercicio "+(i+1));field.setText(names[i]);
            field.setTextColor(ink);field.setHintTextColor(soft);field.setMinHeight(dp(50));
            field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(36)});
            row.addView(field,new LinearLayout.LayoutParams(0,-2,1));
        }
        dialog("Nombres opcionales").setView(scroll).setNegativeButton("Cancelar",null)
            .setPositiveButton("Listo",(d,b)->{
                for(int i=0;i<inputs.length;i++)names[i]=inputs[i].getText().toString().trim();
                persist();
            }).show();
    }
    String title(Routine.Step s){
        if(s.type==3)return "Descanso de ronda";
        if(s.type!=1)return phases[s.type];
        String name=names[s.exercise-1];
        return name==null||name.isEmpty()?"Ejercicio "+s.exercise:name;
    }
    int min(int i){return i<3?1:0;}
    int max(int i){return i<2?99:3599;}
    void change(int i,int sign){
        int n=plan.v[i];
        plan.v[i]=Math.max(min(i),Math.min(max(i),n+sign*(i<2||n<5?1:5)));
        prefs.edit().putString("last",data()).apply();
        total.setText(time(plan.total()));
        TextView value=values[i];
        value.setText(i<2?""+plan.v[i]:time(plan.v[i]));
        value.setContentDescription("Editar "+value.getText()+" "+fields[i]);
    }
    void set(int i,int n){plan.v[i]=n;persist();}
    void persist(){prefs.edit().putString("last",data()).apply();home();}
    AlertDialog.Builder dialog(String title){
        return new AlertDialog.Builder(this,dark?AlertDialog.THEME_DEVICE_DEFAULT_DARK:AlertDialog.THEME_DEVICE_DEFAULT_LIGHT).setTitle(title);
    }
    void edit(int i){
        EditText input=new EditText(this);input.setInputType(2);input.setTextColor(ink);
        input.setText(""+plan.v[i]);input.selectAll();
        AlertDialog d=dialog(fields[i]).setMessage((i<2?"Cantidad":"Segundos")+" ("+min(i)+" a "+max(i)+")")
            .setView(input).setNegativeButton("Cancelar",null).setPositiveButton("Listo",null).show();
        d.getButton(-1).setOnClickListener(v->{
            int n=-1;try{n=Integer.parseInt(input.getText().toString());}catch(Exception ignored){}
            if(n<min(i)||n>max(i)){input.setError("Valor fuera de rango");return;}
            set(i,n);d.dismiss();
        });
    }
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    void save(){
        EditText input=new EditText(this);input.setSingleLine();input.setTextColor(ink);
        dialog("Nombre de la rutina").setView(input).setNegativeButton("Cancelar",null).setPositiveButton("Guardar",(d,b)->{
            String name=input.getText().toString().trim();if(name.isEmpty()){toast("Falta el nombre");return;}
            Runnable write=()->{prefs.edit().putString("r:"+name,data()).apply();toast("Rutina guardada");};
            if(prefs.contains("r:"+name))dialog("¿Reemplazar "+name+"?").setNegativeButton("Cancelar",null)
                .setPositiveButton("Reemplazar",(a,c)->write.run()).show();else write.run();
        }).show();
    }
    void library(){
        String[] names=prefs.getAll().keySet().stream().filter(k->k.startsWith("r:")).map(k->k.substring(2)).sorted().toArray(String[]::new);
        if(names.length==0){toast("Usá Guardar para crear tu primera rutina");return;}
        dialog("Mis rutinas").setItems(names,(d,i)->{
            String key="r:"+names[i],value=prefs.getString(key,"");
            dialog(names[i]).setPositiveButton("Cargar",(a,b)->{load(value);persist();})
            .setNegativeButton("Cancelar",null).setNeutralButton("Eliminar",(a,b)->dialog("¿Eliminar "+names[i]+"?")
                .setPositiveButton("Eliminar",(x,y)->prefs.edit().remove(key).apply()).setNegativeButton("Cancelar",null).show()).show();
        }).show();
    }
    long now(){return SystemClock.elapsedRealtime();}
    void runScreen(){
        steps=plan.steps();getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        screen();gap(24);info=text(page,"",17,soft,true);gap(26);
        LinearLayout panel=box(page,false);fill(panel,black,30);panel.setPadding(dp(10),dp(42),dp(10),dp(42));
        label=text(panel,"",27,accent,true);clock=text(panel,"",86,Color.WHITE,true);
        clock.setSingleLine();clock.setAutoSizeTextTypeUniformWithConfiguration(28,90,2,2);
        clock.setHeight(dp(135));
        progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        progress.setMax(1000);panel.addView(progress,-1,dp(14));
        gap(18);remainingTotal=text(page,"",19,ink,true);gap(10);next=text(page,"",17,soft,false);gap(28);
        pause=button(page,paused?"Continuar":"Pausar",true,()->{
            if(paused){deadline=now()+left;paused=false;pause.setText("Pausar");tick();}
            else{left=Math.max(0,deadline-now());paused=true;handler.removeCallbacksAndMessages(null);pause.setText("Continuar");tick();}
        });
        gap(12);button(page,"Terminar",false,this::stopPrompt);tick();
    }
    void stopPrompt(){
        dialog("¿Terminar el entrenamiento?").setNegativeButton("Volver",null).setPositiveButton("Terminar",(d,i)->home()).show();
    }
    public void onBackPressed(){if(index>=0)stopPrompt();else super.onBackPressed();}
    void tick(){
        long remaining=paused?left:deadline-now();
        int old=index;
        while(remaining<=0 && !paused){
            if(++index>=steps.size()){
                if(sound&&tone!=null)tone.startTone(ToneGenerator.TONE_PROP_ACK,600);
                home();dialog("¡Entrenamiento completo!").setMessage(plan.v[0]+(plan.v[0]==1?" ronda  ·  ":" rondas  ·  ")+time(plan.total())).setPositiveButton("Listo",null).show();return;
            }
            deadline+=steps.get(index).seconds*1000L;remaining=deadline-now();
        }
        Routine.Step s=steps.get(index);
        int seconds=(int)((remaining+999)/1000);
        if(s.type==0 && !paused && beep!=seconds){
            if(sound&&tone!=null)tone.startTone(ToneGenerator.TONE_PROP_BEEP,100);
            beep=seconds;
        }
        int pending=s.type==0?0:seconds;
        for(int j=index+1;j<steps.size();j++)pending+=steps.get(j).seconds;
        if(Routine.finalCue(pending,lastCue,s.type==0,paused,sound)){
            lastCue=pending;
            if(tone!=null)tone.startTone(ToneGenerator.TONE_PROP_BEEP,100);
        }else if(sound && index!=old && tone!=null){
            tone.startTone(s.type==1?ToneGenerator.TONE_PROP_BEEP2:ToneGenerator.TONE_PROP_BEEP,350);
        }
        remainingTotal.setText("Tiempo restante  "+time(pending));
        int color=s.type>=2?0xff86dcff:accent;
        info.setText("Ronda "+s.round+" / "+plan.v[0]+"    ·    Ejercicio "+s.exercise+" / "+plan.v[1]);
        label.setTextColor(color);label.setText(paused?"En pausa":title(s));
        clock.setText(time((int)((remaining+999)/1000)));
        progress.setProgressTintList(android.content.res.ColorStateList.valueOf(color));
        progress.setProgress((int)(remaining/s.seconds));
        if(index+1==steps.size())next.setText("Último ejercicio");
        else{
            Routine.Step n=steps.get(index+1);
            next.setText("Luego  ·  "+title(n)+"  "+time(n.seconds));
        }
        if(!paused)handler.postDelayed(this::tick,Math.min(100,remaining));
    }
}
