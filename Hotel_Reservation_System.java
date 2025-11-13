import java.util.*;

class Room {
    int number;
    String type;
    double price;
    boolean available = true;

    Room(int number, String type, double price) {
        this.number = number;
        this.type = type;
        this.price = price;
    }

    public String toString() {
        return number + " | " + type + " | Rs." + price + " | " + (available ? "Available" : "Booked");
    }
}

class Booking {
    int id;
    String customer;
    int roomNo;

    Booking(int id, String customer, int roomNo) {
        this.id = id;
        this.customer = customer;
        this.roomNo = roomNo;
    }

    public String toString() {
        return "Booking ID: " + id + ", Name: " + customer + ", Room: " + roomNo;
    }
}

class Hotel {
    ArrayList<Room> rooms = new ArrayList<>();
    ArrayList<Booking> bookings = new ArrayList<>();
    int nextId = 1;

    void addRoom(Room r) { rooms.add(r); }

    void showAvailableRooms() {
        for (Room r : rooms) if (r.available) System.out.println(r);
    }

    void bookRoom(String customer, int roomNo) {
        for (Room r : rooms) {
            if (r.number == roomNo && r.available) {
                r.available = false;
                bookings.add(new Booking(nextId++, customer, roomNo));
                System.out.println("Room Booked!");
                return;
            }
        }
        System.out.println("Room not available!");
    }

    void cancelBooking(int id) {
        for (Booking b : bookings) {
            if (b.id == id) {
                for (Room r : rooms) if (r.number == b.roomNo) r.available = true;
                bookings.remove(b);
                System.out.println("Booking Cancelled");
                return;
            }
        }
        System.out.println("Booking not found!");
    }

    void showBookings() {
        for (Booking b : bookings) System.out.println(b);
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Hotel h = new Hotel();

        h.addRoom(new Room(101, "Single", 800));
        h.addRoom(new Room(102, "Double", 1200));
        h.addRoom(new Room(201, "Suite", 2000));

        while (true) {
            System.out.println("\n1. Available Rooms\n2. Book Room\n3. Cancel Booking\n4. View Bookings\n5. Exit");
            System.out.print("Choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            if (ch == 1) h.showAvailableRooms();
            else if (ch == 2) {
                System.out.print("Enter Name: ");
                String name = sc.nextLine();
                System.out.print("Enter Room No: ");
                int rn = sc.nextInt();
                h.bookRoom(name, rn);
            }
            else if (ch == 3) {
                System.out.print("Enter Booking ID: ");
                int id = sc.nextInt();
                h.cancelBooking(id);
            }
            else if (ch == 4) h.showBookings();
            else if (ch == 5) break;
        }
    }
}
