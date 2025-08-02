/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package pkg13.pkg01.pkg2025;

import java.util.ArrayList;

/**
 *
 * @author Lenovo
 */
public class Main {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
    }
    
}

class Risorsa{
    
}

class Msg{
    public int inviato,ricevuto;
    public ArrayList<Risorsa>[] risorse;
    public boolean fallito=false;
    public Msg(int inviato){
        this.inviato=inviato;
    }
}

class Queue{
    private ArrayList<Integer> coda=new ArrayList<Integer>();
    private ArrayList<Risorsa>[] risorse;
    private int K,S,X;
    
    public Queue(int K,int S,int X){
        this.K=K;
        this.S=S;
        this.X=X;
        risorse=new ArrayList[K];
        for(ArrayList<Risorsa> r:risorse){
            r=new ArrayList<Risorsa>();
        }
    }
    public synchronized void add(Msg m) throws InterruptedException{
        
    }
}