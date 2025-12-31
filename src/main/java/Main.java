import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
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
    private static Set<String> BUILTIN_COMMANDS = new HashSet<>( Arrays.asList("echo", "exit", "type", "pwd", "cd"));
    private static Path currentDirectory;

    public static void main(String[] args) {
        String shellInputLine = "";
        currentDirectory = Path.of(System.getProperty("user.dir"));
        
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("$ ");

            if (scanner.hasNextLine()) {
                shellInputLine = scanner.nextLine().trim();
            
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
                        System.out.println(commandEcho(arguments));
                    } else if (command.equals("type")) {
                        System.out.println(commandType(arguments));
                    } else if (command.equals("pwd")) {
                        System.out.println(commandPwd());
                    } else if (command.equals("cd")) {
                        commandCd(arguments);
                    }
                    else {
                        // Search for the command, and execute if found
                        Optional<Path> pathFoundOptional = findCommandPath(command);
                        if (pathFoundOptional.isPresent())
                            System.out.print(commandRunExternalProgram( pathFoundOptional.get(), arguments));
                        else
                            System.out.println(command + ": command not found");
                    }
                }
            } else {
                break;
            }
        }
        scanner.close();
    }

    private static String commandCd(ArrayList<String> arguments) {
        String newDirectory;

        if (arguments.isEmpty()) {
            // alias for `cd ~`
            newDirectory = "~";
        } else {
            newDirectory = arguments.get(0);
        }
        
        try {
            if (newDirectory.equals("~")) {
                newDirectory = System.getenv("HOME");
                if (newDirectory == null)
                    newDirectory = System.getProperty("user.home"); 
            }
            Path newPath = currentDirectory.resolve(newDirectory);
            newPath = newPath.toRealPath().normalize();
            currentDirectory = newPath;

        } catch (NoSuchFileException e) {
            System.err.println("cd: " + newDirectory + ": No such file or directory");
        } catch (InvalidPathException e) {
            System.err.println("cd: Not a valid path");
        } catch (IOException e) {            
        } catch (Exception e) {
        }
        
        return "";
    }

    private static String commandPwd() {
        return getCurrentDirectory().toString();
    }

    private static Path getCurrentDirectory() {
        // return System.getProperty("user.dir");
        return currentDirectory;
    }

    private static String commandRunExternalProgram(Path path, ArrayList<String> arguments) {
        // System.out.println("gonna execute this cmd now: " + path);
        arguments.addFirst(path.getFileName().toString());
        StringBuilder output = new StringBuilder();
        try {
            Process process = new ProcessBuilder(arguments).start();
            // System.out.println(process.info().toString());
            // System.out.println("Exit value: " + process.exitValue());
            InputStream is = process.getInputStream();
            InputStreamReader isr = new InputStreamReader(is);
            BufferedReader br = new BufferedReader(isr);
            String line;

            // System.out.printf("Output of running %s is:", arguments);

            while ((line = br.readLine()) != null) {
                output.append(line).append("\n");
            }
            is.close();
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
        return output.toString();
    }

    private static String commandEcho (ArrayList<String> args) {
        StringBuilder output = new StringBuilder();
        for (Iterator<String> it = args.iterator(); it.hasNext(); ) {
            output.append(it.next());
            if (it.hasNext())
                output.append(" ");
        }
        return output.toString();
    }

    private static String commandType(ArrayList<String> arguments) {
        if (arguments != null && !arguments.isEmpty()) {
            String command = arguments.getFirst();

            if (BUILTIN_COMMANDS.contains(command))
                return command + " is a shell builtin";
            else {
                // If not a builtin command, search the environment PATH for it
                Optional<Path> pathFoundOptional = findCommandPath(command);
                if (pathFoundOptional.isPresent())
                    return command + " is " + pathFoundOptional.get();
                else
                    return command + ": not found";
            }
        }
        return "";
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
                    Map<String, String> fileNameParts = getFilenameParts(file.getName());
                    if ( command.equals(fileNameParts.get("name")) ) {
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
     * 
     * @param filePathOrName String representation of a full path or simple filename
     * @return Map with these components:
     *   "name":      Simple filename, sans extension.
     *   "extension": Everything after the last "." (dot) in a filename. 
     *                If no extension, set to empty string ""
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
     * Caveat: on Windows, executable files can include those with other extensions, such as .txt or .dll. 
     * To avoid these being included, a lookup is performed to check against a simple library 
     * of Windows executable files, so that only the usual suspects (exe, com, bat, ...) are included.
     * 
     * @param filePath
     * @return boolean
     */
    private static boolean isExecutable(Path filePath) {
        final String[] windowsExecutableExtensions = {"exe", "com", "bat", "cmd", "btm", "msi", "msp", "mst", "hta", "js", "jse", "vbs", "vbe", "wsf", "wsh", "ps1", "psm1", "lnk", "pif", "shb", "jar"};

        if (Files.isExecutable(filePath)) {
        /**
         * Note: on Windows, Files.isExecutable() can include files 
         * with other extensions, such as .txt or .dll
         */
            String extension = getFilenameParts(filePath.getFileName().toString()).get("extension");

            // Do additional check for files with extensions, most likely Windows files
            if ( !extension.equals("") )
                return Arrays.stream(windowsExecutableExtensions).anyMatch(extension::equals);
            else
                return true;
                // assume executable: doesn't have an extension and does have the executable flag
        }
        return false;
    }
}
