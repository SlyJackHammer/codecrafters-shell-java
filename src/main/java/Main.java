import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        System.out.print("$ ");
        Scanner scanner = new Scanner(System.in);
        String shellInputLine = scanner.nextLine();
        
        System.out.println(shellInputLine + ": command not found");    }
}
