import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        String shellInputLine = "";
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("$ ");

            if (scanner.hasNextLine()) {
                shellInputLine = scanner.nextLine().trim().toLowerCase();
            
                // We have a non-empty command, start the parsing
                if (!shellInputLine.isEmpty()) {

                    ArrayList<String> arguments = new ArrayList<String>(
                        Arrays.asList(shellInputLine.split(" ")));
                    String command = arguments.removeFirst();

                    if (command.equals("exit")) {
                        // System.out.println("We're exiting now!");
                        break;
                    } else if (command.equals("echo")) {
                        // System.out.println("Echo command");
                        commandEcho(arguments);
                    }
                    else {
                        System.out.println(command + ": command not found");
                    }
                }
            } else {
                break;
            }
        }
        scanner.close();
    }

    private static void commandEcho (ArrayList<String> args) {
        for (Iterator<String> it = args.iterator(); it.hasNext(); ) {
            System.out.print(it.next());
            if (it.hasNext())
                System.out.print(" ");
        }
        System.out.println("");
    }
}
