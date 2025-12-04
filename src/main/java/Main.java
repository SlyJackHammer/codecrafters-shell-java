import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        boolean replStillHasInput = true;
        String shellInputLine = "";
        Scanner scanner = new Scanner(System.in);

        // Put a limit on the iterations of the forever repl. TODO remove
        int TMP_ITERATIONS_LIMIT = 1000;
        int TMP_iterations_counter = 0;

        while (replStillHasInput && TMP_iterations_counter < TMP_ITERATIONS_LIMIT) {
            System.out.print("$ ");

            if (scanner.hasNextLine()) {
                shellInputLine = scanner.nextLine().trim().toLowerCase();
            
                // We have a non-empty command, start the parsing
                if (!shellInputLine.isEmpty()) {
                    switch (shellInputLine) {
                        case "exit":
                            // System.out.println("We're exiting now!");
                            replStillHasInput = false;
                            break;
                    
                        default:
                            System.out.println(shellInputLine + ": command not found");
                            break;
                    }
                }
            } else {
                replStillHasInput = false;
            }
            TMP_iterations_counter++;
        }
        scanner.close();
    }
}
