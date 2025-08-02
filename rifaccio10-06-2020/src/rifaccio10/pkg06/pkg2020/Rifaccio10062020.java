/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package rifaccio10.pkg06.pkg2020;

import java.util.ArrayList;

/**
 *
 * @author Lenovo
 */
public class Rifaccio10062020 {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws InterruptedException{
        int N=2,M=4,P=3,T1=1,T2=1;
        PriorityResourceManager prm = new PriorityResourceManager(N,P);
        Requester requesters[]=new Requester[M];
        for(int i=0;i<M;i++){
            requesters[i]=new Requester(i, i<P? i : P-1,T1,T2,prm);
            requesters[i].setName("P"+i);
            requesters[i].start();
            Thread.sleep(1*1000);
        }
        Thread.sleep(60*1000);
        for(int i=0;i<M;i++){
            requesters[i].interrupt();
        }
        for(int i=0;i<P;i++){
            requesters[i].join();
            System.out.println("Processo "+requesters[i].getName()+" terminato, risorse usate "+requesters[i].count);
        }
    }
    
}

class PriorityResourceManager{
    public int nResources;
    public ArrayList<Integer>[] requests; //array ArrayList di interi
    
    public PriorityResourceManager(int maxResources, int nPriorita){
        this.nResources = maxResources;
        requests = new ArrayList[nPriorita]; //istanziati i nPriorita array list ma sono null devo inizializzarli uno a uno
        for(int i=0;i<nPriorita;i++) //inizializzazione di ogni arraylist
            this.requests[i] = new ArrayList<>();
    }
    
    public synchronized void acquire(int id, int priorita){
        //aggiunge il processo nella coda con priorità corrispondente
        this.requests[priorita].add(id);
        //effettua il check, se restituisce True rende il processo request in attesa...
        while(check(id, priorita)){
            System.out.println("Process "+id+" is waiting, no resources left...");
            try{
                //deve entrere in stato di attesa indefinita, viene risvegliato solo quando notify() o notifyAll()
                wait();
            }
            catch(InterruptedException e){
                System.out.println("Errore nell'inizializzazione dell'attesa del processo di request");
                e.printStackTrace();
            }
        }
        //se non viene messo in attesa, il processo è stato tolto dalla coda in check e adesso può consumare una risorsa
        this.nResources--;
    }
    
    private boolean check(int id, int priorita){
        //controlla che ci siano risorse disponibili
        if(this.nResources == 0)
            return true;
        //controlla che ci siano processi in attesa di priorità più alta di quella del processo attualmente richiedente
        for(int i=0;i<priorita;i++){
            if(this.requests[i].size() != 0)
                return true;
        }
        //non deve attendere se il processo è il primo in coda e quindi non vi sono altri processi con maggiore priorità
        if(this.requests[priorita].get(0) == id){
            //rimuovo l'elemento dalla coda
            this.requests[priorita].remove(0);
            //ritorna false perché non deve attendere
            return false;
        }
        return true;
    }
    
    public synchronized void release(){
        this.nResources++;
        System.out.println("Processo "+Thread.currentThread().getName()+" rilasciato...");
        notifyAll();
    }
}

//la classe thread dovrà contenere il gestore risorse così da poter chiamare le funzioni acquire e release.
class Requester extends Thread{
    int id, priorita, count=0;
    int T1,T2;
    PriorityResourceManager prm;
    //costruttore
    public Requester(int id, int priorita, int T1, int T2, PriorityResourceManager prm){
        this.id=id;
        this.priorita=priorita;
        this.T1=T1;
        this.T2=T2;
        this.prm=prm;
    }
    @Override
    public void run(){
        //il thread tenterà costantemente di acquisire la risorsa...
        while(true){
            System.out.println("Processo "+Thread.currentThread().getName()+" richiede risorsa...");
            prm.acquire(this.id,this.priorita);
            System.out.println("Processo "+Thread.currentThread().getName()+" ha acquisito la risorsa!");            
            count++;
            try{
                try {
                    sleep(T1*1000); //aspetta T1 secondi...
                }finally{
                    prm.release();
                    System.out.println("Processo "+Thread.currentThread().getName()+" ha rilasciato la risorsa!");
                }
                sleep(T2*1000);
            }catch (InterruptedException ex) {
                ex.printStackTrace();
            }
        }
    }
}