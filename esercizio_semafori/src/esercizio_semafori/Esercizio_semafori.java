/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package esercizio_semafori;

import java.util.ArrayList;
import java.util.concurrent.Semaphore;

/**
 *
 * @author Lenovo
 */
public class Esercizio_semafori {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args){
        Queue Q=new Queue();
        SharedCounter SC=new SharedCounter();
        QueueMonitorThread QMT=new QueueMonitorThread(Q,1);
        QMT.setName("QueueMonitor");
        System.out.println(QMT.getName()+" e' appena cominciato!");
        QMT.start();
        int N=2,count=0;
        ProducerThread [] ps=new ProducerThread[N];
        for(int i=0;i<N;i++){
            try {
                ps[i]=new ProducerThread(SC,Q);
                ps[i].setName("Producer "+(i+1));
                ps[i].start();
                System.out.println(ps[i].getName()+" e' appena cominciato!");
                if(count<3){
                    Thread.sleep(10*1000);
                    count++;
                }
            } catch (InterruptedException ex){}
        }
        try {
            for(int i=0;i<30;i++){
                System.out.println("Elementi nella coda "+Q.size());
                Thread.sleep(1000);
            }
        } catch (InterruptedException e){}
        for(int i=0;i<N;i++){
            ps[i].interrupt();
            System.out.println(ps[i].getName()+" e' appena terminato!");
        }
        for(int i=0;i<N;i++){
            try {
                ps[i].join();
            } catch (InterruptedException ex) {}
        }
        try {
            while(Q.size()==0){
                System.out.println("Elementi rimasti nella coda "+Q.size());
                Thread.sleep(1000);
            }
            QMT.interrupt();
            QMT.join();
        } catch (InterruptedException ex) {
            System.getLogger(Esercizio_semafori.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}

class SharedCounter{
    private int count=0;
    private Semaphore mutex=new Semaphore(1,false); //false alla condizione di first in first out
    
    public int getCount() throws InterruptedException{
        //mutex.acquire();
        //count++;
        //mutex.release();
        //return count; //SBAGLIATO! L'accesso non genera race condition ma quando poi faccio il return potrebbe essere stato modificato in quel piccolo lasso di tempo!
        
        //modo corretto
        mutex.acquire();
        int copy = ++count; //incremento prefisso e salvo in copia
        mutex.release();
        return copy;
    }
}

class Queue{
    ArrayList coda = new ArrayList();
    Semaphore mutex = new Semaphore(1,false);
    Semaphore pieni = new Semaphore(0,false);
    public void put(Object o) throws InterruptedException{
        mutex.acquire();
        coda.add(o);
        mutex.release();
        pieni.release();
    }
    public Object get() throws InterruptedException{
        pieni.acquire();
        mutex.acquire();
        Object copy = coda.remove(0);
        mutex.release();
        return copy;
    }
    public int size() throws InterruptedException{
        mutex.acquire();
        int x=coda.size();
        mutex.release();
        return x;
    }
}

class QueueMonitorThread extends Thread{
    private Queue Q;
    private ArrayList<ConsumerThread> consumers=new ArrayList<>();
    int M;
    public QueueMonitorThread(Queue Q,int M){
        this.Q=Q;
        this.M=M;
    }
    @Override
    public void run(){
        try{
            ConsumerThread c = new ConsumerThread(Q);
            c.setName("Consumer 1");
            c.start();
            consumers.add(c);
            long lastInsert=0;
            int checkCount=0;
            while(!isInterrupted()){
                int x=Q.size();
                if(x>=M*consumers.size()){
                    if(lastInsert==0 || System.currentTimeMillis()-lastInsert>5000){
                        ConsumerThread nc=new ConsumerThread(Q);
                        nc.setName("Consumer "+consumers.size());
                        nc.start();
                        consumers.add(nc);
                        lastInsert=System.currentTimeMillis();
                        checkCount=0;
                        System.out.println("Aggiunto un nuovo "+nc.getName());
                    }
                }
                if(x<10){
                    checkCount++;
                    if(checkCount==3 && consumers.size()>=2){
                        ConsumerThread kill=consumers.remove(0);
                        System.out.println("Rimosso "+kill.getName());
                        kill.interrupt();
                        kill.join();
                        checkCount=0;
                    }
                }
                sleep(1000);
            }
        }catch(InterruptedException e){
            e.printStackTrace();
        }
    }
}

class ProducerThread extends Thread{
    private SharedCounter SC;
    private Queue Q;
    public ProducerThread(SharedCounter SC, Queue Q){
        this.SC=SC;
        this.Q=Q;
    }
    @Override
    public void run(){
        try{
            while(!isInterrupted()){
                int count=SC.getCount(); //già incrementato!
                Q.put(count);
                sleep(10); //aspetta 10ms prima di ricominciare
            }
        }catch(InterruptedException e){
            e.printStackTrace();
        }
    }
}

class ConsumerThread extends Thread{
    //preleva un solo valore dalla coda, poi aspetta 20ms e preleva un ulteriore valore dalla coda condivisa
    private Queue Q;
    public ConsumerThread(Queue Q){
        this.Q=Q;
    }
    @Override
    public void run(){
        try{
            while(!isInterrupted()){
                int value=(int)Q.get();
                sleep(20);
            }
        }catch(InterruptedException e){
            e.printStackTrace();
        }
    }
}