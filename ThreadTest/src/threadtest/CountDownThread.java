/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package threadtest;

import java.io.IOException;

/**
 *
 * @author Lenovo
 */
public class CountDownThread extends Thread{
    public int num=10;
    public CountDownThread(){}
    public CountDownThread(int n){
        try{
            if (n<0)
                throw new IOException("NO BUENO!");
        }
        catch(IOException e){
            e.printStackTrace();
        }
        this.num=n;
    }
    @Override
    public void run(){
        while(num>=0){
            System.out.println("Counting -> "+num);
            num--;
        }
    }
}
