import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        DNSService dns = new DNSService();
        try {
            dns.loadTree();
        } catch (Exception e) {
            System.out.println("Could not connect to MySQL / load records: " + e.getMessage());
            System.out.println("Check schema.sql was run and DBConnection.java credentials are correct.");
            return;
        }

        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n===== DNS LOOKUP SIMULATOR =====");
            System.out.println("1. Lookup domain");
            System.out.println("2. Add / update domain record");
            System.out.println("3. Show domain tree");
            System.out.println("4. Show cache");
            System.out.println("5. Show query log");
            System.out.println("6. Clear cache");
            System.out.println("0. Exit");
            System.out.print("Choice: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Domain: ");
                        dns.lookup(sc.nextLine());
                    }
                    case "2" -> {
                        System.out.print("Domain: ");
                        String d = sc.nextLine();
                        System.out.print("IP address: ");
                        String ip = sc.nextLine().trim();
                        dns.addRecord(d, ip);
                    }
                    case "3" -> dns.showTree();
                    case "4" -> dns.showCache();
                    case "5" -> dns.showLog(20);
                    case "6" -> dns.clearCache();
                    case "0" -> {
                        System.out.println("Bye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
