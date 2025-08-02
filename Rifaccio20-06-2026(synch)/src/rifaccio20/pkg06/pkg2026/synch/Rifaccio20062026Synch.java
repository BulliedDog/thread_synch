/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package rifaccio20.pkg06.pkg2026.synch;

import java.util.ArrayList;

/**
 *
 * @author Lenovo
 */
public class Rifaccio20062026Synch {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws InterruptedException {
        int N=2,K=5,X=100,TP=50,DP=50;
        GeneratorThread GT=new GeneratorThread(K,N,X);
        GT.setName("Generator");
        ResultCollector RC=new ResultCollector();
        PrinterThread PT=new PrinterThread(RC);
        PT.setName("Printer");
        ProcessorThread[] PTS=new ProcessorThread[N];
        for(int i=0;i<N;i++){
            PTS[i]=new ProcessorThread(TP,DP,GT,RC);
            PTS[i].setName("Processor"+(i+1));
        }
        
        //START//
        GT.start();
        for(int i=0;i<N;i++){
            PTS[i].start();
        }
        PT.start();
        
        for(int i=0;i<10;i++){
            Thread.sleep(1000);
            GT.pause(true);
            System.out.println(GT.getName()+" ha come ultimo valore generato "+GT.count);
            System.out.print("Valori in coda=>");
            for(int x=0;x<GT.coda.size();x++){
                System.out.print("["+GT.coda.get(x)+"]");
            }
            System.out.println(""); //va a capo
            GT.pause(false);
            while(GT.coda.size()>=K){
                GT.pause(true);
            }
            GT.pause(false);
        }
        
        //INTERRUPT//
        GT.interrupt();
        for(int i=0;i<N;i++){
            PTS[i].interrupt();
        }
        PT.interrupt();
        
        //JOIN//
        GT.join();
        for(int i=0;i<N;i++){
            PTS[i].join();
        }
        PT.join();
    }
    
}

class GeneratorThread extends Thread{
    int K,N,X,dim,count=0;
    ArrayList<Integer> coda=new ArrayList<Integer>();
    boolean pause=false;
    public GeneratorThread(int K,int N,int X){
        this.K=K;
        this.N=N;
        this.X=X;
        this.dim=3*N*K;
    }
    @Override
    public void run(){
        try{
            synchronized(this){
                while(!isInterrupted()){
                    //controllo che ci sia abbastanza spazio nella coda per generare un'altro valore
                    while(pause){
                        System.out.println(getName()+" BLOCCATO OGNI SECONDO!");
                        wait();
                    }
                    while(coda.size()>=dim){
                        System.out.println(getName()+" in attesa, la coda e' piena!");
                        wait();
                    }
                    sleep(X);
                    count++;
                    coda.add(count);
                    System.out.println(getName()+" in generazione, valore "+this.count+" aggiunto!");
                    notifyAll(); //notifica di aver appena aggiunto un nuovo elemento
                }
            }
        }catch(InterruptedException e){
            e.printStackTrace();
        }
    }
    
    public synchronized int [] popk() throws InterruptedException{
        int[] popk = new int[K];
        while(coda.size()<K){
            System.out.println(Thread.currentThread().getName()+" in attesa, ci sono solo "+coda.size()+" elementi");
            wait();
        }
        System.out.println(Thread.currentThread().getName()+" sta estraendo "+K+" elementi...");
        for(int i=0;i<K;i++){
            popk[i]=coda.get(0);
            coda.remove(0);
        }
        notifyAll();
        return popk;
    }
    public synchronized void pause(boolean p){
        if(p){
            this.pause=p;
        }
        else{
            this.pause=p;
            notifyAll();
        }
    }
}

class ProcessorThread extends Thread{
    int count=0,TP,DP;
    GeneratorThread G;
    ResultCollector RC;
    int[] arrayk;
    Msg m;
    public ProcessorThread(int TP,int DP,GeneratorThread G,ResultCollector RC){
        this.TP=TP;
        this.DP=DP;
        this.G=G;
        this.RC=RC;
        arrayk=new int[G.K];
    }
    @Override
    public void run(){
        synchronized(this){
            try{
                while(!isInterrupted()){
                    arrayk=G.popk();
                    sleep((long)(TP+Math.random()*DP));
                    count++;
                    int sum=0;
                    for(int i=0;i<G.K;i++){
                        sum+=arrayk[i];
                    }
                    m=new Msg(sum,count);
                    RC.put(m);
                }
            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }
    }
}

class Msg{
    int count,sum;
    public Msg(int sum,int count){
        this.sum=sum;
        this.count=count;
    }
}

class ResultCollector{
    Msg m=null;
    boolean empty=true;
    
    public synchronized void put(Msg m) throws InterruptedException{
        while(!empty){
            System.out.println(Thread.currentThread().getName()+" in attesa, il pacchetto non e' stato ancora acquisito.");
            wait();
        }
        System.out.println(Thread.currentThread().getName()+" in deposito, il pacchetto viene inserito.");
        this.m=m;
        empty=false;
        notifyAll(); //notifica il PrinterThread
    }
    
    public synchronized Msg get() throws InterruptedException{
        while(empty){
            System.out.println(Thread.currentThread().getName()+" in attesa, il pacchetto non e' stato ancora inserito.");
            wait();
        }
        System.out.println(Thread.currentThread().getName()+" in attesa, il pacchetto non e' stato ancora stampato.");
        empty=true;
        Msg copy = m; //così m non viene modificata nel notifyAll prima del return;
        notifyAll();
        return copy;
    }
}

class PrinterThread extends Thread{
    ResultCollector RC;
    Msg m;
    public PrinterThread(ResultCollector RC){
        this.RC=RC;
    }
    
    @Override
    public void run(){
        try{
            while(!isInterrupted()){
                m=RC.get();
                System.out.println(getName()+" STAMPA PACCHETTO -> SUM="+m.sum+" N="+m.count);
            }
        }catch(InterruptedException e){
            e.printStackTrace();
        }
    }
}