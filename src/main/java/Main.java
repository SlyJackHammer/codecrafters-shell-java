import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Scanner;
import java.util.Set;

public class Main {
    private static Set<String> BUILTIN_COMMANDS = new HashSet<>( Arrays.asList("echo", "exit", "type"));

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
                    } else if (command.equals("type")) {
                        commandType(arguments);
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

    private static void commandType(ArrayList<String> arguments) {
        if (arguments != null && !arguments.isEmpty()) {
            String typeArg = arguments.getFirst();
            if (BUILTIN_COMMANDS.contains(typeArg))
                System.out.println(typeArg + " is a shell builtin");
            else
                System.out.println(typeArg + ": not found");
        }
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
