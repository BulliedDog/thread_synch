/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package pkg20.pkg06.pkg2025.io;

import static java.lang.Math.random;
import java.util.ArrayList;

/**
 *
 * @author Lenovo
 */
public class Io {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        try{
            int N=4,K=5,X=10;
            int TD=10,DP=20;
            ResultCollector rc=new ResultCollector();
            GeneratorThread gt=new GeneratorThread(N,K,X);
            gt.setName("GeneratorThread");
            gt.start();
            System.out.println("Processo "+gt.getName()+ " appena iniziato!");
            ProcessorThread [] pr=new ProcessorThread[K];
            PrinterThread pt=new PrinterThread(rc);
            for(int i=0;i<K;i++){
                pr[i]=new ProcessorThread(gt,rc,TD,DP);
                pr[i].setName("ProcessorThread"+i);
                pr[i].start();
                System.out.println("Processo "+pr[i].getName()+ " appena iniziato!");
            }
            pt.setName("PrinterThread");
            pt.start();
            System.out.println("Processo "+pt.getName()+ " appena iniziato!");

            Thread.sleep(10*1000);

            gt.interrupt();
            System.out.println("Processo "+gt.getName()+ " appena interrotto.");
            gt.join();
            for(int i=0;i<K;i++){
                pr[i].interrupt();
                System.out.println("Processo "+pr[i].getName()+ " appena interrotto.");
            }
            for(int i=0;i<K;i++){
                pr[i].join();
            }
            pt.interrupt();
            System.out.println("Processo "+pt.getName()+ " appena interrotto.");
            pt.join();
        }
        catch(InterruptedException e){
            e.printStackTrace();
        }
    }
    
}

class GeneratorThread extends Thread{
    int N,K,X;
    ArrayList<Integer> coda = new ArrayList<>(); //dichiarata e inizializzata lista
    //dovrò anche gestire i controlli sulla dimensione che è 3*N*K
    public GeneratorThread(int N, int K, int X){
        this.N=N;
        this.K=K;
        this.X=X;
    }
    @Override
    public void run(){
        int count=0;
        while(true){
            try{
                Thread.sleep(this.X); //attende X millisecondi prima di rigenerare
                count++;
                synchronized (this){
                    while(coda.size()>3*N*K){
                        System.out.println(Thread.currentThread().getName()+" e' entrato in attesa / la coda ha "+coda.size()+" risorse.");
                        wait(); //si risveglia appena un ProcessorThread estrae k valori e poi lo notifica
                    }
                    System.out.println(Thread.currentThread().getName()+" e' rientrato in esecuzione / la coda ha "+coda.size()+" risorse.");
                    coda.add(count);
                    notifyAll(); //notifica i ProcessorThread di aver inserito un nuovo valore progressivo nella coda
                }
            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }
    }
    
    public synchronized ArrayList<Integer> acquire() throws InterruptedException{
        while(coda.size()<K){
            System.out.println(Thread.currentThread().getName()+" in attesa, ci sono "+coda.size()+" risorse in coda.");
            wait();
        }
        System.out.println(Thread.currentThread().getName()+" ha appena acquisito le risorse!");
        ArrayList<Integer> pacchetto=new ArrayList<>();
        for(int i=0;i<K;i++){
            pacchetto.add(coda.get(0));
            coda.remove(0);
        }
        notifyAll(); //notifico soprattutto per il GeneratorThread così riparte la generazione di valori in coda!
        return pacchetto;
    }
}

class ProcessorThread extends Thread{
    GeneratorThread gt;
    ResultCollector rc;
    Msg m;
    int TD,DP;
    public ProcessorThread(GeneratorThread gt,ResultCollector rc,int TD,int DP){
        this.gt=gt;
        this.TD=TD;
        this.DP=DP;
        this.rc=rc;
    }
    @Override
    public void run(){
        try {
            ArrayList<Integer> pkg=gt.acquire();
            int sum=0;
            sleep((int)(TD+Math.random()*DP)); //[TD,TD*DP)
            for(int i=0;i<pkg.size();i++){
                sum += pkg.get(i);
            }
            m=new Msg(pkg,sum);
            rc.put(m);
        } catch (InterruptedException ex) {
            System.getLogger(ProcessorThread.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}

class ResultCollector{
    Msg m;
    int count=0;
    boolean acquisita=true;
    public synchronized void put(Msg m)throws InterruptedException{
        this.m = m;
        count++;
        acquisita=false;
        notifyAll();
        while(!acquisita)
            wait();
    }
    public synchronized Msg get() throws InterruptedException{
        Msg copy;
        while(acquisita)
            wait();
        acquisita=true;
        copy=this.m;
        notifyAll();
        return copy;
    }
}

class PrinterThread extends Thread{
    Msg m;
    ResultCollector rc;
    public PrinterThread(ResultCollector rc){
        this.rc=rc;
    }
    @Override
    public void run(){
        while(true){
            try {
                m=rc.get();
            } catch (InterruptedException ex) {
                System.getLogger(PrinterThread.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
            System.out.println("Results for "+rc.count+" package: "+m.sum);
        }
    }
}

class Msg{
    ArrayList<Integer> pkg = new ArrayList<Integer>();
    int sum;
    public Msg(ArrayList<Integer> pkg, int sum){
        this.pkg=pkg;
        this.sum=sum;
    }
}