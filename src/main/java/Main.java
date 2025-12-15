import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Scanner;
import java.util.Set;

public class Main {
    private static Set<String> BUILTIN_COMMANDS = new HashSet<>( Arrays.asList("echo", "exit", "type"));

    public static void main(String[] args) {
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

    private static void commandEcho (ArrayList<String> args) {
        for (Iterator<String> it = args.iterator(); it.hasNext(); ) {
            System.out.print(it.next());
            if (it.hasNext())
                System.out.print(" ");
        }
        System.out.println("");
    }

    private static void commandType(ArrayList<String> arguments) {
        if (arguments != null && !arguments.isEmpty()) {
            String command = arguments.getFirst();

            if (BUILTIN_COMMANDS.contains(command))
                System.out.println(command + " is a shell builtin");
            else {
                /*
                If the command is not a builtin, your shell must go through every directory in PATH. For each directory:
                    * Check if a file with the command name exists.
                    * Check if the file has execute permissions.
                    * If the file exists and has execute permissions, print `<command> is <full_path>` and stop.
                    * If the file exists but lacks execute permissions, skip it and continue to the next directory.
                If no executable is found in any directory, print `<command>: not found`.
                */
                String pathEnvVar = System.getenv("PATH");
                // String TMP_COMMAND = "ffmpeg";
                boolean foundCommandExecutable = false;

                pathSearchLoop:
                for (String singlePathDir : pathEnvVar.split(File.pathSeparator)) {
                    File directory = new File(singlePathDir);
                    File[] files = directory.listFiles();
                    
                    if (files != null) {
                        for (File file : files) {
                            if (getBaseFileName(file.getName().toLowerCase()).equals(command)) {
                                // System.out.println(file + " found in " + singlePathDir);
                                if (Files.isExecutable(file.toPath())) {
                                    /**
                                     * Note: on Windows, this can include same-name files with other extensions, such as .txt or .dll
                                     * Example:
                                     *   $ type java
                                     *   java is C:\Program Files\Java\jdk-21\bin\java.dll
                                     * 
                                     * Since java.dll comes first in the directory listing, it shows this one and breaks out, 
                                     * even though this is not an executable binary
                                     */
                                    System.out.println(command + " is " + file.getPath());
                                    foundCommandExecutable = true;
                                    break pathSearchLoop;   // stop searching
                                } else {
                                    continue;
                                }
                            }
                        }
                    } else {
                        // Directory is empty or does not exist
                    }
                }

                if (!foundCommandExecutable)
                    System.out.println(command + ": not found");
            }
        }
    }

    private static String getBaseFileName(String filePathOrName) {
        Path path = Paths.get(filePathOrName);
        String fileName = path.getFileName().toString();
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(0, lastDot) : fileName;
    }
}
