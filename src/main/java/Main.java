import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        boolean replStillHasInput = true;
        String shellInputLine = "";
        Scanner scanner = new Scanner(System.in);

        // TODO remove
        // Put a limit on the iterations of the forever repl. 
        int TMP_ITERATIONS_LIMIT = 1000;
        int TMP_iterations_counter = 0;

        while (replStillHasInput && TMP_iterations_counter < TMP_ITERATIONS_LIMIT) {
            System.out.print("$ ");

            if (scanner.hasNextLine()) {
                shellInputLine = scanner.nextLine().trim().toLowerCase();
            
                // We have a non-empty command, start the parsing
                if (!shellInputLine.isEmpty()) {

                    if (shellInputLine.equals("exit")) {
                        // System.out.println("We're exiting now!");
                        replStillHasInput = false;
                    } else if (shellInputLine.startsWith("echo ")) {
                        // System.out.println("Echo command");
                        String[] echoCommand = shellInputLine.split(" ");
                        commandEcho(echoCommand);
                    }
                    else {
                        System.out.println(shellInputLine + ": command not found");
                    }
                }
            } else {
                replStillHasInput = false;
            }
            TMP_iterations_counter++;
        }
        scanner.close();
    }

    private static void commandEcho (String[] args) {
        for (int i = 1; i < args.length; i++) {
            System.out.print(args[i]);
            if (i == args.length-1)
                System.out.println("");
            else
                System.out.print(" ");
        }
    }
}
