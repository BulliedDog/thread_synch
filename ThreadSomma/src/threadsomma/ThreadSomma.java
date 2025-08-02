/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package threadsomma;

/**
 *
 * @author Lenovo
 */
public class ThreadSomma {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws InterruptedException {
        int[] valori = new int[100000];
        for(int i=0;i<valori.length; i++)
            valori[i] = i;
        
        SumThread[] sts=new SumThread[4];
        int n = valori.length / sts.length;
        int start = 0;
        for(int i=0;i<sts.length; i++) {
            sts[i] = new SumThread(valori, start, start + n);
            start += n;
            sts[i].setName("sum"+i);
            sts[i].start();
        }
        
        long sum = 0;
        for(SumThread st : sts) {
            st.join();
            sum += st.sum;
        }
        System.out.println("somma="+sum);
    }
}
class SumThread extends Thread {
    int[] values;
    int start;
    int end;
    long sum = 0;

    public SumThread(int[] values, int start, int end) {
        this.values = values;
        this.start = start;
        this.end = end;
    }
    
    @Override
    public void run() {
        for(int i=start; i<end; i++) {
            sum += values[i];
        }
        System.out.println(getName()+": sum="+sum);
    }
}
