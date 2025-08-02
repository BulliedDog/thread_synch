/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package pkg04.pkg07.pkg2025.io;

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
        int N=2,M=3,K=5,L=10,TG=8,DG=5,TP=10,DP=5;
        Collector C=new Collector(L,M,K);
        GeneratorThread [] G=new GeneratorThread[N];
        ProcessorThread [] P=new ProcessorThread[M];
        PrinterThread [] PR=new PrinterThread[2];
        for(int x=0;x<N;x++){
            G[x]=new GeneratorThread(TG,DG,C);
            G[x].setName("G"+(x+1));
            G[x].start();
        }
        for(int x=0;x<M;x++){
            P[x]=new ProcessorThread((x+1),TP,DP,C);
            P[x].setName("P"+(x+1));
            P[x].start();
        }
        for(int x=0;x<2;x++){
            PR[x]=new PrinterThread(C);
            PR[x].setName("PR"+(x+1));
            PR[x].start();
        }
        try {
            Thread.sleep(10*1000);
            for(int x=0;x<N;x++){
                G[x].interrupt();
            }
            for(int x=0;x<M;x++){
                P[x].interrupt();
            }
            for(int x=0;x<2;x++){
                PR[x].interrupt();
            }
            for(int x=0;x<N;x++){
                G[x].join();
            }
            for(int x=0;x<M;x++){
                P[x].join();
            }
            for(int x=0;x<2;x++){
                PR[x].join();
            }
        } catch (InterruptedException ex) {
            //
        }
    }
    
}

class Msg{
    int K,result=0;
    int [] array;
    public Msg(int K, int count){
        this.K=K;
        this.array = new int [K];
    }
}

class Collector{
    ArrayList<Msg> coda1=new ArrayList<>();
    ArrayList<Msg> coda2=new ArrayList<>();
    int generati=0,estratti=0,salvati=0,stampati=0,L,check_get=0,check_result=0,M,K;
    public Collector(int L,int M,int K){
        this.L=L;//dimensione coda1
        this.M=M;//numero ProcessorThreads in esecuzione
        this.K=K;
    }
    public synchronized void add(Msg m) throws InterruptedException{
        while(coda1.size()>=L){
            System.out.println(Thread.currentThread().getName()+" in attesa, la coda1 ha "+coda1.size()+" elementi...");
            wait(); //finche' non avviene il notifyAll() dei ProcessorThreads
        }
        //appena riparte
        coda1.add(m);
        generati++;
        System.out.println(Thread.currentThread().getName()+" ha aggiunto un elemento, la coda1 ha "+coda1.size()+" elementi...");
        notifyAll();
    }
    public synchronized void get() throws InterruptedException{
        while(coda1.isEmpty()){
            wait();//in attesa finchè non si riempie di almeno un elemento
        }
        ((ProcessorThread)Thread.currentThread()).m=coda1.get(0);
        estratti++;
        while(check_result!=0){
            wait();
        }
        check_get++;
        if(check_get==M){
            System.out.println(Thread.currentThread().getName()+" ultimo ad accedere al pacchetto, ripartono tutti i producer!");
            coda1.remove(0);
            check_result=M;
            notifyAll(); //ripartono anche i generators
        }
        while(check_get<M){
            System.out.println(Thread.currentThread().getName()+" in attesa perche' solo "+check_get+" processi hanno richiesto il messaggio");
            wait();
        }
    }
    public synchronized void result(Msg m) throws InterruptedException{
        check_get--;
        salvati++;
        if(check_get==0){
            System.out.println(Thread.currentThread().getName()+" ultimo a depositare il risultato, ripartono tutti i producer!");
            coda2.add(((ProcessorThread)Thread.currentThread()).m);
            notifyAll();
        }
        while(check_get>0){
            System.out.println(Thread.currentThread().getName()+" in attesa perche' e' il numero "+check_get+" a depositare il risultato");
            wait();
        }
        check_result--;
        if(check_result==0)
            notifyAll();
    }
    public synchronized void print() throws InterruptedException{
        while(coda2.isEmpty()){
            System.out.println(Thread.currentThread().getName()+" in attesa perche' la coda2 e' vuota!");
            wait();
        }
        System.out.println(Thread.currentThread().getName()+" stampa perche' la coda2 ha "+coda2.size()+" elementi, risultato -> "+coda2.get(0).result);
        coda2.remove(0);
        stampati++;
    }
}

class GeneratorThread extends Thread{
    int TG,DG;
    static int counter=0;
    int count=0;
    Collector C;
    public GeneratorThread(int TG,int DG,Collector C){
        this.TG=TG;
        this.DG=DG;
        this.C=C;
    }
    @Override
    public void run(){
        while(!isInterrupted()){
            try{
                int [] array=new int [C.K];
                for(int i=0;i<C.K;i++){
                    counter++;
                    array[i]=counter+i;
                }
                Msg m=new Msg(C.K,counter);
                m.array=array;
                Thread.sleep((long)(TG+Math.random()*DG));
                C.add(m);
                count++;
            }catch(InterruptedException e){
                //e.printStackTrace();
                break;
            }
        }
        System.out.println("Numero operazioni "+getName()+" = "+count);
    }
}

class ProcessorThread extends Thread{
    Msg m;
    int TP,DP,count=0,id;
    Collector C;
    static ArrayList<Integer> coda=new ArrayList<Integer>();
    public ProcessorThread(int id,int TP, int DP,Collector C){
        this.id=id;
        this.TP=TP;
        this.DP=DP;
        this.C=C;
    }
    @Override
    public void run(){
        while(!isInterrupted()){
            try{
                C.get();
                for(int i=0;i<C.K;i++){
                    m.result+=m.array[i];
                }
                m.result*=(id);
                sleep((long)(TP+Math.random()*DP));
                C.result(m);
                count++;
            }catch(InterruptedException e){
                //e.printStackTrace();
                break;
            }
        }
        System.out.println("Numero operazioni "+getName()+" = "+count);
    }
}

class PrinterThread extends Thread{
    int count=0;
    Collector C;
    public PrinterThread(Collector C){
        this.C=C;
    }
    @Override
    public void run(){
        while(!isInterrupted()){
            try{
                C.print();
                count++;
                sleep(10);
            }catch(InterruptedException e){
                //e.printStackTrace();
                break;
            }
        }
        System.out.println("Numero operazioni "+getName()+" = "+count);
    }
}