import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;


class Room implements Serializable {
    private static final long serialVersionUID = 1L;

    private int roomNumber;
    private String category;
    private double pricePerNight;
    private boolean isAvailable;

    public Room(int roomNumber, String category, double pricePerNight) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.pricePerNight = pricePerNight;
        this.isAvailable = true; 
    }

    
    public int getRoomNumber() { return roomNumber; }
    public String getCategory() { return category; }
    public double getPricePerNight() { return pricePerNight; }
    public boolean isAvailable() { return isAvailable; }

    public void setAvailable(boolean available) { isAvailable = available; }

   
    @Override
    public String toString() {
        return "Room Number: " + roomNumber +
               ", Category: " + category +
               ", Price per Night: $" + String.format("%.2f", pricePerNight) +
               ", Available: " + (isAvailable ? "Yes" : "No");
    }
}


class Customer implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private String contactInfo;

    
    public Customer(String name, String contactInfo) {
        this.name = name;
        this.contactInfo = contactInfo;
    }

   
    public String getName() { return name; }
    public String getContactInfo() { return contactInfo; }

   
    @Override
    public String toString() {
        return "Customer Name: " + name + ", Contact: " + contactInfo;
    }
}


class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    private int bookingId;
    private Customer customer;
    private Room room;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private double totalCost;

    
    public Booking(int bookingId, Customer customer, Room room, LocalDate checkInDate, LocalDate checkOutDate) {
        this.bookingId = bookingId;
        this.customer = customer;
        this.room = room;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.totalCost = calculateTotalCost();
    }

    private double calculateTotalCost() {
        long numberOfNights = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        return room.getPricePerNight() * (numberOfNights > 0 ? numberOfNights : 1);
    }

    // Getters
    public int getBookingId() { return bookingId; }
    public Room getRoom() { return room; }

    
    @Override
    public String toString() {
        return "Booking ID: " + bookingId + "\n" +
               customer.toString() + "\n" +
               room.toString() + "\n" +
               "Check-in Date: " + checkInDate + "\n" +
               "Check-out Date: " + checkOutDate + "\n" +
               "Total Cost: $" + String.format("%.2f", totalCost);
    }
}

class Hotel implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Room> rooms;
    private List<Booking> bookings;
    private int nextBookingId;

    public Hotel() {
        this.rooms = new ArrayList<>();
        this.bookings = new ArrayList<>();
        this.nextBookingId = 1;
    }

    public void addRoom(Room room) {
    
        boolean roomExists = rooms.stream().anyMatch(r -> r.getRoomNumber() == room.getRoomNumber());
        if (roomExists) {
            System.out.println("Error: Room with number " + room.getRoomNumber() + " already exists.");
        } else {
            rooms.add(room);
            System.out.println("Room " + room.getRoomNumber() + " added successfully.");
        }
    }

    public void displayAvailableRooms() {
        List<Room> availableRooms = rooms.stream()
                                         .filter(Room::isAvailable)
                                         .collect(Collectors.toList());

        if (availableRooms.isEmpty()) {
            System.out.println("No rooms are currently available.");
        } else {
            System.out.println("\n--- Available Rooms ---");
            availableRooms.forEach(System.out::println);
            System.out.println("-----------------------\n");
        }
    }

    public boolean bookRoom(Customer customer, int roomNumber, LocalDate checkInDate, LocalDate checkOutDate) {
        Optional<Room> roomToBook = rooms.stream()
                                         .filter(r -> r.getRoomNumber() == roomNumber && r.isAvailable())
                                         .findFirst();

        if (roomToBook.isPresent()) {
            Room room = roomToBook.get();
            room.setAvailable(false);
            Booking newBooking = new Booking(nextBookingId++, customer, room, checkInDate, checkOutDate);
            bookings.add(newBooking);
            System.out.println("\nBooking successful!");
            System.out.println(newBooking);
            return true;
        } else {
            System.out.println("Booking failed. Room " + roomNumber + " is not available or does not exist.");
            return false;
        }
    }

    public boolean cancelBooking(int bookingId) {
        Optional<Booking> bookingToCancel = bookings.stream()
                                                     .filter(b -> b.getBookingId() == bookingId)
                                                     .findFirst();

        if (bookingToCancel.isPresent()) {
            Booking booking = bookingToCancel.get();
            booking.getRoom().setAvailable(true);
            bookings.remove(booking);
            System.out.println("Booking ID " + bookingId + " has been successfully canceled.");
            return true;
        } else {
            System.out.println("Cancellation failed. Booking ID " + bookingId + " not found.");
            return false;
        }
    }

    public void displayAllBookings() {
        if (bookings.isEmpty()) {
            System.out.println("There are no current bookings.");
        } else {
            System.out.println("\n--- All Bookings ---");
            bookings.forEach(b -> {
                System.out.println(b);
                System.out.println("--------------------");
            });
        }
    }
}



public class Main {

    public static void main(String[] args) {
        Hotel hotel = new Hotel();
        Scanner scanner = new Scanner(System.in);

        hotel.addRoom(new Room(101, "Single", 80.00));
        hotel.addRoom(new Room(102, "Double", 120.00));
        hotel.addRoom(new Room(201, "Suite", 200.00));
        hotel.addRoom(new Room(202, "Double", 125.00));

        while (true) {
            System.out.println("\n===== Hotel Reservation System =====");
            System.out.println("1. Display Available Rooms");
            System.out.println("2. Book a Room");
            System.out.println("3. Cancel a Booking");
            System.out.println("4. View All Bookings");
            System.out.println("5. Add a New Room (Admin)");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); 

                switch (choice) {
                    case 1:
                        hotel.displayAvailableRooms();
                        break;
                    case 2:
                        bookRoom(scanner, hotel);
                        break;
                    case 3:
                        cancelBooking(scanner, hotel);
                        break;
                    case 4:
                        hotel.displayAllBookings();
                        break;
                    case 5:
                        addRoom(scanner, hotel);
                        break;
                    case 6:
                        System.out.println("Thank you for using the Hotel Reservation System. Goodbye!");
                        scanner.close();
                        return;
                    default:
                        System.out.println("Invalid choice. Please enter a number between 1 and 6.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid number.");
                scanner.nextLine(); 
            }
        }
    }

    private static void bookRoom(Scanner scanner, Hotel hotel) {
        try {
            System.out.print("Enter your name: ");
            String name = scanner.nextLine();
            System.out.print("Enter your contact info (phone/email): ");
            String contact = scanner.nextLine();
            Customer customer = new Customer(name, contact);

            hotel.displayAvailableRooms();
            System.out.print("Enter the room number you wish to book: ");
            int roomNumber = scanner.nextInt();
            scanner.nextLine(); 

            System.out.print("Enter check-in date (YYYY-MM-DD): ");
            LocalDate checkInDate = LocalDate.parse(scanner.nextLine());

            System.out.print("Enter check-out date (YYYY-MM-DD): ");
            LocalDate checkOutDate = LocalDate.parse(scanner.nextLine());
            
            if (checkOutDate.isBefore(checkInDate) || checkOutDate.isEqual(checkInDate)) {
                System.out.println("Error: Check-out date must be after the check-in date.");
                return;
            }

            hotel.bookRoom(customer, roomNumber, checkInDate, checkOutDate);

        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Please enter the correct data type.");
            scanner.nextLine();
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Please use YYYY-MM-DD.");
        }
    }

    private static void cancelBooking(Scanner scanner, Hotel hotel) {
        try {
            System.out.print("Enter the booking ID to cancel: ");
            int bookingId = scanner.nextInt();
            scanner.nextLine(); 
            hotel.cancelBooking(bookingId);
        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Please enter a valid booking ID number.");
            scanner.nextLine(); 
        }
    }

    private static void addRoom(Scanner scanner, Hotel hotel) {
        try {
            System.out.print("Enter new room number: ");
            int roomNumber = scanner.nextInt();
            scanner.nextLine(); 

            System.out.print("Enter room category (e.g., Single, Double, Suite): ");
            String category = scanner.nextLine();

            System.out.print("Enter price per night: ");
            double price = scanner.nextDouble();
            scanner.nextLine(); 

            hotel.addRoom(new Room(roomNumber, category, price));

        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Please enter the correct data types for room details.");
            scanner.nextLine(); 
        }
    }
}

