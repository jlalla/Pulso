package app.pulso.timer;
class RoutineTest {
 public static void main(String[] args){
  Routine p=new Routine();
  for(int r:new int[]{1,2,4,99})for(int e:new int[]{1,3,8,99})
  for(int a:new int[]{0,10})for(int b:new int[]{0,60}){
   p.v=new int[]{r,e,20,a,b};
   java.util.List<Routine.Step> list=p.steps();
   int[] counts=new int[4];int sum=0;
   for(Routine.Step s:list){sum+=s.seconds;counts[s.type]++;}
   if(sum!=p.total()+5||counts[0]!=1||counts[1]!=r*e||counts[2]!=(a==0?0:r*(e-1))||counts[3]!=(b==0?0:r-1)||list.get(list.size()-1).type!=1)throw new AssertionError();
  }
  for(int duration=1;duration<=10;duration++){
   int last=-1,count=0;
   for(int ms=duration*1000;ms>=0;ms-=100){
    int seconds=(ms+999)/1000;
    if(Routine.finalCue(seconds,last,true,false,true) ||
       Routine.finalCue(seconds,last,false,true,true) ||
       Routine.finalCue(seconds,last,false,false,false))throw new AssertionError();
    if(Routine.finalCue(seconds,last,false,false,true)){
     if(seconds!=Math.min(3,duration)-count)throw new AssertionError();
     last=seconds;count++;
    }
   }
   if(count!=Math.min(3,duration))throw new AssertionError();
  }
  System.out.println("64 routines and 10 countdowns OK");
 }
}
