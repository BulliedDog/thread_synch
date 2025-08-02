package esame22.pkg07.pkg2025;

import java.util.ArrayList;
import java.util.concurrent.Semaphore;

/**
 * @author Alberto Rovai
 */

class Msg{
    int[] array;
    int copy;
    int result;
    ClientThread c;
}

class Queue{
    ArrayList<Msg> coda=new ArrayList<>();
    int L;
    Semaphore mutex=new Semaphore(1,false);
    Semaphore vuoti;
    Semaphore pieni=new Semaphore(0);
    
    public Queue(int L){
        this.L=L;
        vuoti=new Semaphore(L);
    }
    
    public void add(Msg[] M) throws InterruptedException{
        vuoti.acquire(M.length); //ho usato le parentesi nel cartaceo, non è una funzione
        mutex.acquire();
        for(int i=0;i<M.length;i++){
            coda.add(M[i]);
        }
        pieni.release(M.length);
        mutex.release();
    }
    
    public Msg extract() throws InterruptedException{
        pieni.acquire();
        mutex.acquire();
        Msg copy=coda.remove(0);
        vuoti.release();
        mutex.release();
        return copy;
    }
}

class ClientThread extends Thread{
    int K,TG,DG,id,count=0,prog,X;
    long lastQueued,lastReturned,timespan;
    ArrayList<Long> tempi=new ArrayList<>(); //Long e non LongInteger
    ArrayList<Msg> risultati=new ArrayList<>();
    Semaphore mutex=new Semaphore(1);
    Semaphore pieni=new Semaphore(0);
    Semaphore vuoti;
    Queue q;
    
    public ClientThread(int K,int TG,int DG,int id,int X,Queue q){
        this.K=K;
        this.TG=TG;
        this.DG=DG;
        this.id=id;
        this.X=X;
        prog=(id+1);
        vuoti=new Semaphore(X);
        this.q=q;
    }
    
    @Override
    public void run(){
        try{
            while(!isInterrupted()){
                int[] array=new int[K];
                for(int i=0;i<K;i++)
                    array[i]=prog++;
                sleep((long)(TG+Math.random()*DG));
                Msg[] M=new Msg[X];
                for(int i=0;i<X;i++){
                    M[i]=new Msg();
                    M[i].array=array;
                    M[i].copy=(i+1);
                    M[i].c=this;
                }
                q.add(M);
                lastQueued=System.currentTimeMillis();
                System.out.println(getName()+" ha aggiunto X messaggi alla coda");
                pieni.acquire(X);
                mutex.acquire();
                lastReturned=System.currentTimeMillis();
                timespan=lastReturned-lastQueued;
                tempi.add(timespan);
                Msg risultato=null;
                for(int i=0;i<X;i++){
                    risultato=risultati.remove(0);
                    System.out.print(getName()+" stampa array= ");
                    for(int val : risultato.array)
                        System.out.print("["+val+"]");
                    System.out.print("copia="+risultato.copy+" risultato="+risultato.result);
                    System.out.println(" e i risultati sono stati ricevuti dalla aggiunta in coda in "+timespan+"ms");
                    count++;
                }
                vuoti.release(X);
                mutex.release();
            }
        }catch(InterruptedException e){
            long meanTime=0;
            for(long tmp : tempi)
                meanTime+=tmp;
            meanTime=meanTime/tempi.size();
            System.out.println(getName()+" interrotto! Operazioni="+count+"tempo medio="+meanTime);
        }
    }
    
    public void add(Msg m) throws InterruptedException{
        vuoti.acquire();
        mutex.acquire();
        risultati.add(m);
        pieni.release();
        mutex.release();
    }
}

class WorkerThread extends Thread{
    Queue q;
    int TW,DW,count=0;
    
    public WorkerThread(Queue q,int TW,int DW){
        this.q=q;
        this.TW=TW;
        this.DW=DW;
    }
    
    @Override
    public void run(){
        try{
            while(!isInterrupted()){
                Msg m=q.extract();
                System.out.println(getName()+" ha estratto un messaggio");
                m.result=0;
                for(int i=0;i<m.array.length;i++)
                    m.result+=m.array[i];
                m.result*=m.copy;
                sleep((long)(TW+Math.random()*DW));
                m.c.add(m);
                System.out.println(getName()+" ha aggiunto il risultato al "+m.c.getName());
                count++;
            }
        }catch(InterruptedException e){
            System.out.println(getName()+" interrotto! Operazioni="+count);
        }
    }
}

public class Esame22072025 {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws InterruptedException{
        int N=3,M=3,L=10,K=5,TG=5,DG=5,X=3;
        Queue q=new Queue(L);
        ArrayList<ClientThread> clients=new ArrayList<>();
        ArrayList<WorkerThread> workers=new ArrayList<>();
        int TW=5,DW=5;
        for(int i=0;i<N;i++){
            ClientThread c=new ClientThread(K,TG,DG,i,X,q);
            c.setName("Client"+(i+1)); //non id, volevo usare l'indice i
            c.start();
            clients.add(c);
        }
        for(int i=0;i<M;i++){
            WorkerThread w=new WorkerThread(q,TW,DW);
            w.setName("Worker"+(i+1));
            w.start();
            workers.add(w);
        }
        Thread.sleep(10000);
        for(ClientThread c:clients){
            c.interrupt();
            c.join();
        }
        for(WorkerThread w:workers){
            w.interrupt();
            w.join();
        }
    }
}
