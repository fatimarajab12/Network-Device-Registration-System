import java.io.*;
import java.net.*;

public class DeviceRegistrationClient {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("server")) {
            System.out.println("Please run the server using: java DeviceRegistrationServer");
            return;
        }
        
        try (Socket socket = new Socket("localhost", 12345);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader consoleInput = new BufferedReader(new InputStreamReader(System.in))) {
            
            System.out.println("Connected to server successfully!");
            System.out.println("Available commands:");
            System.out.println("  REGISTER - Register a new device");
            System.out.println("  LIST     - Show all registered devices");
            System.out.println("  EXIT     - Disconnect from server");
            System.out.println("----------------------------------------");
            
            String userInput;
            while (true) {
                System.out.print("\nEnter command (REGISTER/LIST/EXIT): ");
                userInput = consoleInput.readLine();
                
                if (userInput == null) break;
                
                out.println(userInput.toUpperCase());
                
                if (userInput.equalsIgnoreCase("REGISTER")) {
                    System.out.print("Enter device name: ");
                    String deviceName = consoleInput.readLine();
                    out.println(deviceName);
                    
                    System.out.print("Enter IP address: ");
                    String ipAddress = consoleInput.readLine();
                    out.println(ipAddress);
                    
                    System.out.print("Enter MAC address: ");
                    String macAddress = consoleInput.readLine();
                    out.println(macAddress);
                    
                    String response = in.readLine();
                    System.out.println("Server: " + response);
                    
                } else if (userInput.equalsIgnoreCase("LIST")) {
                    System.out.println("\nRegistered Devices:");
                    System.out.println("-------------------");
                    
                    String response;
                    while (!(response = in.readLine()).equals("END_OF_LIST")) {
                        System.out.println(response);
                    }
                    
                } else if (userInput.equalsIgnoreCase("EXIT")) {
                    String response = in.readLine();
                    System.out.println("Server: " + response);
                    break;
                    
                } else {
                    String response = in.readLine();
                    System.out.println("Server: " + response);
                }
            }
            
            System.out.println("Disconnected from server.");
            
        } catch (UnknownHostException e) {
            System.out.println("Server not found: " + e.getMessage());
            System.out.println("Make sure the server is running on localhost port 12345");
        } catch (ConnectException e) {
            System.out.println("Connection failed: " + e.getMessage());
            System.out.println("Please start the server first using: java DeviceRegistrationServer");
        } catch (IOException e) {
            System.out.println("I/O error: " + e.getMessage());
        }
    }
}