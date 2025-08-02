/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package pkg20.pkg06.pkg2025.semaphore;

import java.util.ArrayList;
import java.util.concurrent.Semaphore;

/**
 *
 * @author Lenovo
 */
public class Semafori {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws InterruptedException{
        int N=2,K=5;
        Queue q=new Queue(N,K);
        ResultCollector rc=new ResultCollector();
        GeneratorThread gt=new GeneratorThread(q,3);
        gt.setName("Generator");
        gt.start();
        ProcessorThread[] pts=new ProcessorThread[N];
        for(int i=0;i<N;i++){
            pts[i]=new ProcessorThread(q,rc,5,5);
            pts[i].setName("Processor"+(i+1));
            pts[i].start();
        }
        PrinterThread pt=new PrinterThread(rc);
        pt.setName("Printer");
        pt.start();
        for(int i=0;i<10;i++){
            q.printSize();
            Thread.sleep(1000);
        }
        gt.interrupt();
        gt.join();
        for(ProcessorThread x:pts){
            x.interrupt();
            x.join();
        }
        pt.interrupt();
        pt.join();
    }
    
}

class Msg{
    public int count, sum;
    public int[] valori;
}

class Queue{
    private int count=0,messaggi=0,N,K;
    private ArrayList<Integer> coda=new ArrayList<Integer>();
    private Semaphore mutex=new Semaphore(1,false);
    private Semaphore pieni=new Semaphore(0,false);
    private Semaphore vuoti;
    
    public Queue(int N,int K){
        this.N=N;
        this.K=K;
        vuoti=new Semaphore(3*N*K,false);
    }
    public void add(int value) throws InterruptedException{
        vuoti.acquire(); //aspetta se non ci sono più vuoti
        mutex.acquire();
        coda.add(value);
        count++;
        pieni.release(); //aumenta il numero di elementi pieni in coda
        mutex.release();
    }
    public Msg remove() throws InterruptedException{
        pieni.acquire(K); //aspetta se non ci sono K elementi in coda
        mutex.acquire();
        Msg m=new Msg();
        int[] copy=new int[K];
        for(int i=0;i<K;i++){
            copy[i]=coda.remove(0);
        }
        m.valori=copy;
        m.count=count;
        vuoti.release(K);
        mutex.release();
        return m;
    }
    public void printSize(){
        System.out.println("La coda contiene "+coda.size()+" elementi");
    }
}

class ResultCollector{
    private Msg m;
    private Semaphore mutex=new Semaphore(1,false);
    private Semaphore stampato=new Semaphore(1,false);
    private Semaphore daStampare=new Semaphore(0,false);
    private Semaphore appenaStampato=new Semaphore(0,false);
    
    public void save(Msg m) throws InterruptedException{
        stampato.acquire(); //il messaggio è già stato acquisito
        mutex.acquire();
        this.m=m;
        daStampare.release();
        mutex.release();
        appenaStampato.acquire(); //fa sì che attenda che venga stampato
    }
    public Msg extract() throws InterruptedException{
        daStampare.acquire();
        mutex.acquire();
        Msg copy=m;
        stampato.release();
        mutex.release();
        appenaStampato.release();
        return copy;
    }
}

class GeneratorThread extends Thread{
    private static int count=0;
    private int X;
    private Queue q;
    
    public GeneratorThread(Queue q,int X){
        this.q=q;
        this.X=X;
    }
    @Override
    public void run(){
        try{
            while(!isInterrupted()){
                q.add(++count);
                System.out.println(getName()+" ha appena aggiunto un nuovo elemento alla coda");
                sleep(X);
            }
        }catch(InterruptedException e){
            System.out.println(getName()+" operazioni: "+count);
        }
    }
}

class ProcessorThread extends Thread{
    private Msg m;
    private Queue q;
    private ResultCollector rc;
    private int TP,DP,count=0;
    public ProcessorThread(Queue q,ResultCollector rc,int TP,int DP){
        this.q=q;
        this.rc=rc;
        this.TP=TP;
        this.DP=DP;
    }
    @Override
    public void run(){
        try{
            while(!isInterrupted()){
                m=q.remove();
                System.out.println(getName()+" ha appena estratto gli elementi, elaborazione in corso...");
                for(int x:m.valori)
                    m.sum+=x;
                sleep((long)(TP+Math.random()*DP));
                System.out.println(getName()+" salvataggio risultato in corso...");
                rc.save(m);
                System.out.println(getName()+" messaggio salvato con successo!");
                count++;
            }
        }catch(InterruptedException e){
            System.out.println(getName()+" operazioni: "+count);
        }
    }
}

class PrinterThread extends Thread{
    private Msg m;
    private int count=0;
    private ResultCollector rc;
    
    public PrinterThread(ResultCollector rc){
        this.rc=rc;
    }
    @Override
    public void run(){
        try{
            while(!isInterrupted()){
                m=rc.extract();
                System.out.println(getName()+" messaggio n"+m.count+" ha risultato sum="+m.sum+" con valori:");
                for(int x:m.valori)
                    System.out.print("["+x+"]");
                System.out.println("");
            }
        }catch(InterruptedException e){
            
        }
    }
        
}