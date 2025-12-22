import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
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
                // If not a builtin command, search the environment PATH for it
                Optional<Path> pathFoundOptional = findCommandPath(command);
                if (pathFoundOptional.isPresent())
                    System.out.println(command + " is " + pathFoundOptional.get());
                else
                    System.out.println(command + ": not found");
            }
        }
    }

    /**
     * Given a system command string, search the environment PATH variable for an executable of the same name. Searches directories in the order given in PATH, and upon finding one, immediately returns its path. If none are found, or only non-executables are found, or any other errors, the Optional returned is empty.
     * @param command
     * @return 
     */
    private static Optional<Path> findCommandPath(String command) {
        String pathEnvVar = System.getenv("PATH");

        for (String singlePathDir : pathEnvVar.split(File.pathSeparator)) {
            File directory = new File(singlePathDir);
            File[] files = directory.listFiles();
            
            if (files != null) {
                for (File file : files) {
                    Map<String, String> fileNameParts = getFilenameParts(file.getName().toLowerCase());
                    if ( command.equals(fileNameParts.get("name")) ) {

                        // String fileMimeType="";
                        // try { fileMimeType = Files.probeContentType(file.toPath()); } catch (IOException e) {}
                        // System.out.println("MIME type: " + fileMimeType);

                        if ( isExecutable(file.toPath()) ) {
                            // stop searching, we've found the binary command path
                            return Optional.of(file.toPath());
                        } else {
                            continue;
                        }
                    }
                }
            } else {
                // Directory is empty or does not exist
            }
        }
        return Optional.empty();
    }

    /**
     * Splits a filename into its name and extension components.
     * @param filePathOrName String representation of a full path or simple filename
     * @return Map with these components:
     *   "name":      simple filename, sans extension
     *   "extension": everything after the last "." (dot) in a filename
     */
    private static Map<String, String> getFilenameParts(String filePathOrName) {
        Path path = Paths.get(filePathOrName);
        String fileName = path.getFileName().toString();
        int lastDot = fileName.lastIndexOf('.');
        Map<String, String> file = new HashMap<>();
        if (lastDot > 0) {
            file.put("name", fileName.substring(0, lastDot));
            file.put("extension", fileName.substring(lastDot + 1));
        } else {
            file.put("name", fileName);
            file.put("extension", "");
        }
        return file;
    }

    /**
     * Determines if the given file is executable on the user's system. Input parameter is a fully qualified Path.
     * 
     * Caveat: on Windows, executable files can include those with other extensions, such as .txt or .dll. To avoid these being included, a lookup is performed to check against a simple library of Windows executable files, so that only the usual suspects (exe, com, bat, ...) are included.
     * 
     * @param filePath
     * @return boolean
     */
    private static boolean isExecutable(Path filePath) {
        final String[] windowsExecutableExtensions = {"exe", "com", "bat", "cmd", "btm", "msi", "msp", "mst", "hta", "js", "jse", "vbs", "vbe", "wsf", "wsh", "ps1", "psm1", "lnk", "pif", "shb", "jar"};

        if (Files.isExecutable(filePath)) {
        /**
         * Note: on Windows, Files.isExecutable() can include same-name files 
         * with other extensions, such as .txt or .dll
         * Example:
         *   $ type java
         *   java is C:\Program Files\Java\jdk-21\bin\java.dll
         * 
         * Since java.dll comes before the .exe in the directory listing, it shows this one and breaks out, 
         * even though this is not a console binary
         */
            String extension = getFilenameParts(filePath.getFileName().toString()).get("extension");

            // Do additional check for files with extensions, most likely Windows files
            if ( !extension.equals("") )
                return Arrays.stream(windowsExecutableExtensions).anyMatch(extension::equals);
        }
        return false;
    }
}
