// ============================================================================
// FILE : Booking.java
// ROLE : Two plain data classes: Booking (one customer booking) and Hotel (one row of the hotels table).
//        Booking also holds ALL the price rules, so the price is calculated in one place only.
// KEY POINTS:
//   - Prices: seat Bus 500 / Train 800 / Plane 3000, room Single 2000 / Double 3500 / Family 5000
//   - Discount: 10% on the transport cost when 7 or more seats are booked
//   - Total = room cost + transport cost - discount
// ============================================================================
package travelagency;

// LocalDate = a date without a time (day, month, year).
import java.time.LocalDate;

// Booking = everything about one booking. It is filled step by step: customer step, trip step, then saved.
public class Booking {
    // Data of one booking. The fields are public, so other classes can read them directly.
    // bookingId = e.g. BK12345 (made when the booking is saved), date = the day of travel.
    public String bookingId;
    public LocalDate date;
    // Customer details (step 1).
    public String name, mobile, email, address;
    // Trip details (step 2).
    public String destination, vehicle, hotelName;
    public int hotelId, seats;
    // Number of rooms booked of each type.
    public int singleRooms, doubleRooms, familyRooms;
    // Final price in BDT (BDT = Bangladeshi Taka).
    public int totalPrice;
    // Date and time the booking was saved, already written as text for the screen.
    public String createdAt;

    // ============================================================
    // LOGIC: Price of one seat
    //   Bus 500, Train 800, Plane 3000 BDT per seat. Used by transportCost().
    // ============================================================
    public static int seatPrice(String vehicle) {
        if (vehicle.equals("Bus"))   return 500;
        if (vehicle.equals("Train")) return 800;
        if (vehicle.equals("Plane")) return 3000;
        return 0;
    }

    // ============================================================
    // LOGIC: Price of one room
    //   Single 2000, Double 3500, Family 5000 BDT per room. Used by roomCost().
    // ============================================================
    public static int roomPrice(String type) {
        if (type.equals("Single")) return 2000;
        if (type.equals("Double")) return 3500;
        if (type.equals("Family")) return 5000;
        return 0;
    }

    // How many rooms of the given type ("Single", "Double" or "Family") this booking has.
    public int roomsOf(String type) {
        if (type.equals("Single")) return singleRooms;
        if (type.equals("Double")) return doubleRooms;
        return familyRooms;
    }

    // Transport cost BEFORE the discount = number of seats x price of one seat.
    public int transportCost() {
        return seats * seatPrice(vehicle);
    }

    // ============================================================
    // LOGIC: Discount
    //   10% off the TRANSPORT cost only when 7 or more seats are booked.
    //   Rooms never get a discount.
    // ============================================================
    public int discount() {
        if (seats >= 7) return transportCost() * 10 / 100;
        return 0;
    }

    // Room cost = rooms of each type x price of that room type, all added together.
    public int roomCost() {
        return singleRooms * roomPrice("Single")
             + doubleRooms * roomPrice("Double")
             + familyRooms * roomPrice("Family");
    }

    // ============================================================
    // LOGIC: Total price
    //   Total = room cost + transport cost - discount.
    //   Same method is used by the live total on screen (TripStep.updateTotal),
    //   the confirm page, the database save and the receipt/voucher.
    // ============================================================
    public int calculateTotal() {
        return roomCost() + transportCost() - discount();
    }

    // Total number of rooms of all types. Step 2 uses it to make sure at least one room is booked.
    public int roomCount() {
        return singleRooms + doubleRooms + familyRooms;
    }

    // The rooms as readable text for the screen and the voucher, e.g. "Single x 1, Double x 2".
    public String roomsText() {
        // Build the text piece by piece. A comma is added only when the text already has something in it.
        String text = "";
        if (singleRooms > 0) text = text + "Single x " + singleRooms;
        if (doubleRooms > 0) {
            if (!text.isEmpty()) text = text + ", ";
            text = text + "Double x " + doubleRooms;
        }
        if (familyRooms > 0) {
            if (!text.isEmpty()) text = text + ", ";
            text = text + "Family x " + familyRooms;
        }
        if (text.isEmpty()) return "none";
        return text;
    }
}

// ----------------------------------------------------------------------------
// Second class in this file: Hotel.
// Hotel: one row of the hotels table (rooms and seats it has).
// Hotel = one row of the hotels table. (Hotel and Booking are plain data classes, no logic.)
class Hotel {
    public int id;
    public String destination;
    public String name;
    // Number of rooms of each type this hotel has.
    // ("double" is a Java keyword, so the field is called doubleRooms.)
    public int single, doubleRooms, family;
    // Transport seats stored in this hotel's row. Seats of a destination = the sum over its hotels.
    public int busSeats, trainSeats, planeSeats;

    // toString() decides how a Hotel is shown as text. Here it returns just the hotel name.
    @Override
    public String toString() {
        return name;
    }
}
