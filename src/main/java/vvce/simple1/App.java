package vvce.simple1;

public class App {

    public int add(int a, int b) {
        return a + b;
    }

    public int sub(int a, int b) {
        return a - b;
    }

    public static void main(String[] args) {

        App app = new App();

        System.out.println("Addition: " + app.add(10, 5));
        System.out.println("Subtraction: " + app.sub(10, 5));
    }
}