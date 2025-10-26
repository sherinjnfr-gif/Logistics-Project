/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package logisticsmanagementsystem;

import java.io.*;
import java.util.*;

public class LogisticsManagementSystem {
     static final int max_cities = 30;
    static final int max_deliveries = 50;
    static final double fuel_price= 310.0;

    static String[] cities = new String[max_cities];
    static int cityCount = 0;
    static int[][] distance = new int[max_cities][max_cities];

    static String[] vehicleNames = {"Van", "Truck", "Lorry"};
    static int[] capacity = {1000, 5000, 10000};
    static double[] ratePerKm = {30, 40, 80};
    static double[] speed = {60, 50, 45};
    static double[] efficiency = {12, 6, 4};

    static int totalDeliveries = 0;
    static double totalDistance = 0, totalRevenue = 0, totalProfit = 0, totalTime = 0;
    static int longestRoute = 0, shortestRoute = Integer.MAX_VALUE;

    static Scanner sc = new Scanner(System.in);
    
    public static void main(String[] args) {
        loadCitiesAndDistances();
        loadDeliveries();

        int choice;
        do {
            System.out.println("\n===== LOGISTICS MANAGEMENT SYSTEM =====");
            System.out.println("1. Manage Cities");
            System.out.println("2. Distance Management");
            System.out.println("3. Handle Delivery");
            System.out.println("4. View Reports");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    manageCities();
                    break;
                case 2: 
                    distanceManagement();
                    break;
                case 3:
                    handleDelivery();
                    break;
                case 4:
                    viewReports();
                    break;
                case 5: 
                    saveCitiesAndDistances();
                    saveDeliveries();
                    System.out.println("Data saved... Thank you!");
                    break;
                
                default:
                    System.out.println("Invalid option!");
            }
        } while (choice != 5);
    }

    static void manageCities() {
        int ch;
        do {
            System.out.println("\n-- City Management --");
            System.out.println("1. Add City");
            System.out.println("2. Rename City");
            System.out.println("3. Remove City");
            System.out.println("4. List Cities");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");
            ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1:
                    addCity();
                    break;
                case 2:
                    renameCity();
                    break;
                case 3:
                    removeCity();
                    break;
                case 4:
                    listCities();
            }
        } while (ch != 0);
    }
    
    static void addCity() {
        if (cityCount >= max_cities) {
            System.out.println("City limit reached!");
            return;
        }
        System.out.print("Enter city name: ");
        String name = sc.nextLine();
        for (int i = 0; i < cityCount; i++)
            if (cities[i].equalsIgnoreCase(name)) {
                System.out.println("City already exists!");
                return;
            }
        cities[cityCount++] = name;
        System.out.println("City added successfully!");
    }

    static void renameCity() {
        listCities();
        System.out.print("Enter city number to rename: ");
        int index = sc.nextInt() - 1;
        sc.nextLine();
        if (index < 0 || index >= cityCount) return;
        System.out.print("Enter new name: ");
        cities[index] = sc.nextLine();
        System.out.println("City renamed!");
    }
    
    static void removeCity() {
        listCities();
        System.out.print("Enter city number to remove: ");
        int index = sc.nextInt() - 1;
        if (index < 0 || index >= cityCount) return;
        for (int i = index; i < cityCount - 1; i++) {
            cities[i] = cities[i + 1];
            for (int j = 0; j < cityCount; j++) {
                distance[i][j] = distance[i + 1][j];
                distance[j][i] = distance[j][i + 1];
            }
        }
        cityCount--;
        System.out.println("City removed!");
    }
    
    static void listCities() {
        System.out.println("\nCities:");
        for (int i = 0; i < cityCount; i++)
            System.out.println((i + 1) + ". " + cities[i]);
    }

    //  DISTANCE MANAGEMENT 
    static void distanceManagement() {
        if (cityCount < 2) {
            System.out.println("Add at least 2 cities first!");
            return;
        }

        System.out.println("\n-- Distance Management --");
        listCities();
        System.out.print("Enter source city index: ");
        int i = sc.nextInt() - 1;
        System.out.print("Enter destination city index: ");
        int j = sc.nextInt() - 1;

        if (i == j) {
            System.out.println("Distance from city to itself is 0!");
            return;
        }

        System.out.print("Enter distance (km): ");
        int d = sc.nextInt();
        distance[i][j] = distance[j][i] = d;
        System.out.println("Distance updated!");
    }
    
    // DELIVERY HANDLING 
    static void handleDelivery() {
        if (cityCount < 2) {
            System.out.println("Please add at least two cities!");
            return;
        }

        listCities();
        System.out.print("Enter source city: ");
        int src = sc.nextInt() - 1;
        System.out.print("Enter destination city: ");
        int dest = sc.nextInt() - 1;
        System.out.print("Enter weight (kg): ");
        double weight = sc.nextDouble();

        System.out.println("1. Van  2. Truck  3. Lorry");
        System.out.print("Select vehicle type: ");
        int type = sc.nextInt() - 1;

        if (src == dest || type < 0 || type > 2 || weight > capacity[type]) {
            System.out.println("Invalid delivery details!");
            return;
        }

        int dist = findLeastDistance(src, dest);
        if (dist == Integer.MAX_VALUE) {
            System.out.println("No valid route found!");
            return;
        }

        double cost = dist * ratePerKm[type] * (1 + weight / 10000);
        double fuelUsed = dist / efficiency[type];
        double fuelCost = fuelUsed * fuel_price;
        double totalCost = cost + fuelCost;
        double profit = cost * 0.25;
        double customerCharge = totalCost + profit;
        double time = dist / speed[type];

        System.out.println("\n===== DELIVERY COST ESTIMATION =====");
        System.out.println("From: " + cities[src]);
        System.out.println("To: " + cities[dest]);
        System.out.println("Minimum Distance: " + dist + " km");
        System.out.println("Vehicle: " + vehicleNames[type]);
        System.out.println("Weight: " + weight + " kg");
        System.out.printf("Base Cost: %.2f LKR\n", cost);
        System.out.printf("Fuel Used: %.2f L\n", fuelUsed);
        System.out.printf("Fuel Cost: %.2f LKR\n", fuelCost);
        System.out.printf("Total Cost: %.2f LKR\n", totalCost);
        System.out.printf("Profit: %.2f LKR\n", profit);
        System.out.printf("Customer Charge: %.2f LKR\n", customerCharge);
        System.out.printf("Estimated Time: %.2f hours\n", time);

        // REPORT UPDATES
        totalDeliveries++;
        totalDistance += dist;
        totalRevenue += customerCharge;
        totalProfit += profit;
        totalTime += time;
        if (dist > longestRoute) longestRoute = dist;
        if (dist < shortestRoute) shortestRoute = dist;

        
        saveDeliveryRecord(cities[src], cities[dest], vehicleNames[type], dist, customerCharge);
    }

    
    static int findLeastDistance(int src, int dest) {
        if (distance[src][dest] > 0) return distance[src][dest];

        int minDist = Integer.MAX_VALUE;
        for (int i = 0; i < cityCount; i++) {
            if (i != src && i != dest && distance[src][i] > 0 && distance[i][dest] > 0) {
                int total = distance[src][i] + distance[i][dest];
                if (total < minDist) minDist = total;
            }
        }
        return minDist;
    }
    
    //REPORTS
    static void viewReports() {
        System.out.println("\n===== PERFORMANCE REPORT =====");
        System.out.println("Total Deliveries: " + totalDeliveries);
        System.out.println("Total Distance Covered: " + totalDistance + " km");
        System.out.printf("Average Delivery Time: %.2f hours\n", (totalDeliveries > 0 ? totalTime / totalDeliveries : 0));
        System.out.printf("Total Revenue: %.2f LKR\n", totalRevenue);
        System.out.printf("Total Profit: %.2f LKR\n", totalProfit);
        System.out.println("Longest Route: " + (longestRoute == 0 ? "N/A" : longestRoute + " km"));
        System.out.println("Shortest Route: " + (shortestRoute == Integer.MAX_VALUE ? "N/A" : shortestRoute + " km"));
    }
    
    static void saveCitiesAndDistances() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("routes.txt"))) {
            pw.println(cityCount);
            for (int i = 0; i < cityCount; i++) pw.println(cities[i]);
            for (int i = 0; i < cityCount; i++) {
                for (int j = 0; j < cityCount; j++) pw.print(distance[i][j] + " ");
                pw.println();
            }
        } catch (IOException e) {
            System.out.println("Error saving routes: " + e.getMessage());
        }
    }

    static void loadCitiesAndDistances() {
        File f = new File("routes.txt");
        if (!f.exists()) return;
        try (Scanner file = new Scanner(f)) {
            cityCount = file.nextInt();
            file.nextLine();
            for (int i = 0; i < cityCount; i++) cities[i] = file.nextLine();
            for (int i = 0; i < cityCount; i++)
                for (int j = 0; j < cityCount; j++) distance[i][j] = file.nextInt();
            System.out.println("Loaded routes.txt successfully.");
        } catch (Exception e) {
            System.out.println("Error loading routes file.");
        }
    }

    static void saveDeliveryRecord(String src, String dest, String vehicle, int dist, double charge) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("deliveries.txt", true))) {
            pw.printf("%s -> %s | %s | %d km | Charge: %.2f LKR\n", src, dest, vehicle, dist, charge);
        } catch (IOException e) {
            System.out.println("Error saving delivery record.");
        }
    }

    static void loadDeliveries() {
        File f = new File("deliveries.txt");
        if (!f.exists()) return;
        try (Scanner file = new Scanner(f)) {
            while (file.hasNextLine()) {
                String line = file.nextLine();
                totalDeliveries++;
                
            }
            System.out.println("Loaded deliveries.txt successfully.");
        } catch (Exception e) {
            System.out.println("Error loading deliveries file.");
        }
    }

    static void saveDeliveries() {
        
    }



    
    
}
