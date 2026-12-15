package app.pulso.timer;
import java.util.*;

class Routine {
    static boolean finalCue(int pending, int lastCue, boolean preparing, boolean paused, boolean sound){
        return sound && !preparing && !paused && pending>=1 && pending<=3 && pending!=lastCue;
    }
    int[] v={4,8,20,10,60};
    static class Step {
        final int round,exercise,seconds,type;
        Step(int r,int e,int s,int t){round=r;exercise=e;seconds=s;type=t;}
    }
    int total(){return v[0]*(v[1]*v[2]+(v[1]-1)*v[3])+(v[0]-1)*v[4];}
    List<Step> steps(){
        List<Step> list=new ArrayList<>();
        list.add(new Step(1,1,5,0));
        for(int r=1;r<=v[0];r++){
            for(int e=1;e<=v[1];e++){
                list.add(new Step(r,e,v[2],1));
                if(e<v[1] && v[3]>0) list.add(new Step(r,e,v[3],2));
            }
            if(r<v[0] && v[4]>0) list.add(new Step(r,v[1],v[4],3));
        }
        return list;
    }
}
