import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        boolean replStillHasInput = true;

        while (replStillHasInput) {
            System.out.print("$ ");
            Scanner scanner = new Scanner(System.in);
            String shellInputLine = scanner.nextLine();
            
            System.out.println(shellInputLine + ": command not found");    
        }
    }
}
