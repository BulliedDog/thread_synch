package threadtest;

public class ThreadTest {
    public static void main(String[] args) {
        CountDownThread cdt = new CountDownThread();
        cdt.start();
        try {
            cdt.join();
        } catch (InterruptedException ex) {
            ex.printStackTrace();
        }
    }
    
}
