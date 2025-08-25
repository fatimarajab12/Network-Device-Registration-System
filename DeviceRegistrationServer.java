import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

class Device {
    private String deviceName;
    private String ipAddress;
    private String macAddress;
    
    public Device(String deviceName, String ipAddress, String macAddress) {
        this.deviceName = deviceName;
        this.ipAddress = ipAddress;
        this.macAddress = macAddress;
    }
    
    public String getDeviceName() { return deviceName; }
    public String getIpAddress() { return ipAddress; }
    public String getMacAddress() { return macAddress; }
    
    @Override
    public String toString() {
        return "Device: " + deviceName + ", IP: " + ipAddress + ", MAC: " + macAddress;
    }
}

public class DeviceRegistrationServer {
    private static final int PORT = 12345;
    private static List<Device> devices = new ArrayList<>();
    private static final String DATA_FILE = "devices.dat";
    
    public static void main(String[] args) {
        loadDevices();
        
        ExecutorService pool = Executors.newCachedThreadPool();
        
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT);
            System.out.println("Waiting for clients to connect...");
            
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected: " + clientSocket.getInetAddress());
                
                pool.execute(new ClientHandler(clientSocket));
            }
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }
    
    private static void loadDevices() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            devices = (List<Device>) ois.readObject();
            System.out.println("Loaded " + devices.size() + " devices from file.");
        } catch (FileNotFoundException e) {
            System.out.println("No existing data file found. Starting fresh.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading devices: " + e.getMessage());
        }
    }
    
    private static synchronized void saveDevices() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(devices);
        } catch (IOException e) {
            System.out.println("Error saving devices: " + e.getMessage());
        }
    }
    
    private static synchronized void addDevice(Device device) {
        devices.add(device);
        saveDevices();
        System.out.println("Device registered: " + device);
    }
    
    private static synchronized String getDevicesList() {
        if (devices.isEmpty()) {
            return "No devices registered yet.";
        }
        
        StringBuilder sb = new StringBuilder();
        for (Device device : devices) {
            sb.append(device.toString()).append("\n");
        }
        return sb.toString();
    }
    
    static class ClientHandler implements Runnable {
        private Socket clientSocket;
        
        public ClientHandler(Socket socket) {
            this.clientSocket = socket;
        }
        
        @Override
        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                 PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {
                
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    if (inputLine.equalsIgnoreCase("REGISTER")) {
                        String deviceName = in.readLine();
                        String ipAddress = in.readLine();
                        String macAddress = in.readLine();
                        
                        Device device = new Device(deviceName, ipAddress, macAddress);
                        addDevice(device);
                        out.println("Device registered successfully!");
                        
                    } else if (inputLine.equalsIgnoreCase("LIST")) {
                        String devicesList = getDevicesList();
                        out.println(devicesList);
                        out.println("END_OF_LIST"); // Mark end of list
                        
                    } else if (inputLine.equalsIgnoreCase("EXIT")) {
                        out.println("Goodbye!");
                        break;
                        
                    } else {
                        out.println("Unknown command. Use REGISTER, LIST, or EXIT.");
                    }
                }
                
            } catch (IOException e) {
                System.out.println("Client handling error: " + e.getMessage());
            } finally {
                try {
                    clientSocket.close();
                    System.out.println("Client disconnected: " + clientSocket.getInetAddress());
                } catch (IOException e) {
                    System.out.println("Error closing client socket: " + e.getMessage());
                }
            }
        }
    }
}