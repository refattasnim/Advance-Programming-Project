// ============================================================================
// FILE : BookingDAO.java
// ROLE : DAO = Data Access Object. This is the ONLY class that writes SQL.
//        All other classes just call its methods and never see SQL.
// KEY POINTS:
//   - Hotels are read once and kept in memory (hotelMap) = faster
//   - availability() = seats / rooms left on a date (stops overbooking)
//   - saveBooking() = one transaction: all inserts succeed, or nothing is saved
//   - Every query uses PreparedStatement with ? placeholders = protection from SQL injection
// ============================================================================
package travelagency;

// Imports: java.sql.* = the JDBC classes (Connection, PreparedStatement, ResultSet),
// java.time = dates, java.util = lists, maps and the random number generator.
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

// One BookingDAO object is created wherever database access is needed (it keeps no connection itself;
// the shared connection comes from DBConnection).
public class BookingDAO {
    // Fixed order of vehicles and room types. The arrays in Availability use the same order:
    // index 0 = Bus / Single, 1 = Train / Double, 2 = Plane / Family.
    public static final String[] VEHICLE_ORDER = {"Bus", "Train", "Plane"};
    public static final String[] ROOM_ORDER = {"Single", "Double", "Family"};

    // Finds the position of a value in an array, or -1 if it is not there.
    // (Written by hand, no library needed.)
    private static int indexOf(String[] list, String value) {
        for (int i = 0; i < list.length; i++) {
            if (list[i].equals(value)) return i;
        }
        return -1;
    }

    // ============================================================
    // LOGIC: PreparedStatement (SQL injection protection)
    //   All SQL in this project uses ? placeholders + PreparedStatement,
    //   so user text is never glued into the SQL string. This helper runs a query that returns one number.
    // ============================================================
    private int queryInt(Connection con, String sql, Object... params) throws SQLException {
        // "try (...)" closes the statement automatically when the block ends, even after an error.
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            // Put each value into its ? placeholder (placeholder numbers start at 1).
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            // Run the query. A ResultSet is the table of rows that comes back.
            try (ResultSet rs = ps.executeQuery()) {
                // Move to the first (and only) row, then read column 1 as a number.
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // ============================================================
    // LOGIC: Hotel cache (speed)
    //   Hotels never change, so they are read from the database only ONCE
    //   and kept in memory (hotelMap). getDestinations()/getHotels() use this map.
    // ============================================================
    // Key = destination name, value = the list of its hotels.
    // "static" = shared by all BookingDAO objects, "volatile" = every thread always sees the newest value.
    // null means: not loaded yet.
    private static volatile Map<String, List<Hotel>> hotelMap = null;

    // Forget the cached hotels. Done when the database settings change, so they are loaded again from the new database.
    public static void clearCache() {
        hotelMap = null;
    }

    // true when the hotels are already in memory (the Book Travel page uses it to decide if it must show "Loading...").
    public static boolean isCached() {
        return hotelMap != null;
    }

    // Reads the hotels table ONE time and fills hotelMap. If it is already filled, this method returns at once.
    private void loadHotels() throws SQLException {
        // Already loaded -> nothing to do.
        if (hotelMap != null) return;
        // Fill a new map first and publish it at the end, so no other thread ever sees a half-filled map.
        // (LinkedHashMap keeps the destinations in the order of the database.)
        Map<String, List<Hotel>> map = new LinkedHashMap<>();
        // Get the shared database connection.
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement("SELECT * FROM hotels ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            // Each loop = one row of the hotels table = one Hotel object.
            while (rs.next()) {
                Hotel h = new Hotel();
                h.id = rs.getInt("id");
                h.destination = rs.getString("destination");
                h.name = rs.getString("hotel");
                h.single = rs.getInt("single_rooms");
                h.doubleRooms = rs.getInt("double_rooms");
                h.family = rs.getInt("family_rooms");
                h.busSeats = rs.getInt("bus_seats");
                h.trainSeats = rs.getInt("train_seats");
                h.planeSeats = rs.getInt("plane_seats");

                // Group the hotels by destination: create the list the first time a destination appears,
                // then add the hotel to its list.
                if (!map.containsKey(h.destination)) {
                    map.put(h.destination, new ArrayList<>());
                }
                map.get(h.destination).add(h);
            }
        }
        // Publish the finished map.
        hotelMap = map;
    }

    // Names of all destinations (for the Destination drop-down).
    public List<String> getDestinations() throws SQLException {
        loadHotels();
        return new ArrayList<>(hotelMap.keySet());
    }

    // Hotels of one destination (for the Hotel drop-down).
    // A copy of the list is returned, so the cache cannot be changed by mistake.
    public List<Hotel> getHotels(String destination) throws SQLException {
        loadHotels();
        List<Hotel> list = hotelMap.get(destination);
        if (list == null) return new ArrayList<>();
        return new ArrayList<>(list);
    }

    // The answer of availability(): how many seats and rooms are still free.
    // Index 0 = Bus / Single, 1 = Train / Double, 2 = Plane / Family.
    public static class Availability {
        public int[] seats = new int[3];
        public int[] rooms = new int[3];
    }

    // ============================================================
    // LOGIC: Live availability (seats and rooms left on a date)
    //   seats left  = total seats of the destination's hotels - seats already booked on that date (per vehicle)
    //   rooms left  = rooms of the chosen hotel - rooms already booked on that date (per room type)
    //   Only 2 SQL queries are used. This stops overbooking on the same day.
    // ============================================================
    public Availability availability(LocalDate date, String destination, int hotelId) throws SQLException {
        // "a" collects the answer.
        Availability a = new Availability();
        Connection con = DBConnection.getConnection();

        // STEP 1: seats = total seats of all hotels of this destination (taken from memory, no SQL needed).
        for (Hotel h : getHotels(destination)) {
            a.seats[0] += h.busSeats;
            a.seats[1] += h.trainSeats;
            a.seats[2] += h.planeSeats;
        }
        // STEP 2: subtract the seats that are already booked on this date (SQL query number 1).
        // The query adds up the seats per vehicle for this destination (GROUP BY vehicle).
        String sqlSeats = "SELECT vehicle, SUM(seats) FROM bookings WHERE booking_date = ? AND destination = ? GROUP BY vehicle";
        try (PreparedStatement ps = con.prepareStatement(sqlSeats)) {
            ps.setDate(1, Date.valueOf(date));
            ps.setString(2, destination);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Which vehicle is this row about? Then subtract its booked seats from the total.
                    int i = indexOf(VEHICLE_ORDER, rs.getString(1));
                    if (i >= 0) a.seats[i] = a.seats[i] - rs.getInt(2);
                }
            }
        }

        // STEP 3: rooms are counted only when a hotel is chosen (hotelId > 0).
        // Start with the number of rooms the hotel has.
        if (hotelId > 0) {
            for (Hotel h : getHotels(destination)) {
                if (h.id == hotelId) {
                    a.rooms[0] = h.single;
                    a.rooms[1] = h.doubleRooms;
                    a.rooms[2] = h.family;
                }
            }
            // STEP 4: subtract the rooms that are already booked on this date in this hotel (SQL query number 2).
            // JOIN = connect booking_rooms with bookings to know the date and the hotel; GROUP BY room type.
            String sqlRooms = "SELECT r.room_type, SUM(r.qty) FROM booking_rooms r "
                    + "JOIN bookings b ON b.booking_id = r.booking_id "
                    + "WHERE b.booking_date = ? AND b.hotel_id = ? GROUP BY r.room_type";
            try (PreparedStatement ps = con.prepareStatement(sqlRooms)) {
                ps.setDate(1, Date.valueOf(date));
                ps.setInt(2, hotelId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int i = indexOf(ROOM_ORDER, rs.getString(1));
                        if (i >= 0) a.rooms[i] = a.rooms[i] - rs.getInt(2);
                    }
                }
            }
        }

        // STEP 5: clean-up.
        for (int i = 0; i < 3; i++) {
            // never show a negative number
            a.seats[i] = Math.max(0, a.seats[i]);
            a.rooms[i] = Math.max(0, a.rooms[i]);
        }
        return a;
    }

    // ============================================================
    // LOGIC: Saving a booking (TRANSACTION)
    //   1) setAutoCommit(false)  - start a transaction
    //   2) availability() again   - check seats/rooms are STILL free (another PC may have booked)
    //   3) make a unique Booking ID (BK + 5 digits)
    //   4) INSERT into bookings, then INSERT into booking_rooms
    //   5) commit() if all is fine, rollback() if anything fails -> a booking is never saved half-way
    // ============================================================
    public String saveBooking(Booking b) throws Exception {
        Connection con = DBConnection.getConnection();
        try {
            // START of transaction
            con.setAutoCommit(false);

            // check once more that seats and rooms are still free
            Availability left = availability(b.date, b.destination, b.hotelId);
            if (b.seats > left.seats[indexOf(VEHICLE_ORDER, b.vehicle)]) {
                throw new Exception("Sorry! The seats were just taken by another booking. Booking cancelled.");
            }
            // Check each room type: the rooms asked for must not be more than the rooms left.
            String[] types = ROOM_ORDER;
            for (int i = 0; i < types.length; i++) {
                if (b.roomsOf(types[i]) > left.rooms[i]) {
                    throw new Exception("Sorry! The rooms were just taken by another booking. Booking cancelled.");
                }
            }

            // random Booking ID like BK45821; repeat until no booking has this ID
            Random random = new Random();
            String id;
            do {
                id = "BK" + (10000 + random.nextInt(90000));
            } while (queryInt(con, "SELECT COUNT(*) FROM bookings WHERE booking_id = ?", id) > 0);

            // main booking row (customer, trip, total price)
            String insertBooking =
                    "INSERT INTO bookings (booking_id, booking_date, name, mobile, email, address, " +
                            "destination, vehicle, seats, hotel_id, total_price) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
            try (PreparedStatement ps = con.prepareStatement(insertBooking)) {
                // Fill the ? placeholders in order: 1 = booking id, 2 = date, 3 = name ... 11 = total price.
                ps.setString(1, id);
                ps.setDate(2, Date.valueOf(b.date));
                ps.setString(3, b.name);
                ps.setString(4, b.mobile);
                ps.setString(5, b.email);
                ps.setString(6, b.address);
                ps.setString(7, b.destination);
                ps.setString(8, b.vehicle);
                ps.setInt(9, b.seats);
                ps.setInt(10, b.hotelId);
                ps.setInt(11, b.calculateTotal());
                ps.executeUpdate();
            }

            // Second INSERT: one row in booking_rooms for each room type that was booked.
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO booking_rooms (booking_id, room_type, qty) VALUES (?,?,?)")) {
                for (int i = 0; i < types.length; i++) {
                    // only room types with qty > 0 are saved in booking_rooms
                    int qty = b.roomsOf(types[i]);
                    if (qty > 0) {
                        ps.setString(1, id);
                        ps.setString(2, types[i]);
                        ps.setInt(3, qty);
                        ps.executeUpdate();
                    }
                }
            }

            // everything worked -> make it permanent
            con.commit();
            return id;
        } catch (Exception e) {
            // something failed -> undo all inserts of this booking
            con.rollback();
            throw e;
        } finally {
            // Always switch auto-commit back on, whether the booking was saved or not.
            con.setAutoCommit(true);
        }
    }

    // ============================================================
    // LOGIC: Find booking by ID (View Booking page)
    //   Joins bookings with hotels to get the hotel name, then reads the rooms from booking_rooms.
    //   Returns null if the ID does not exist.
    // ============================================================
    public Booking findBooking(String bookingId) throws SQLException {
        String sql = "SELECT b.*, h.hotel FROM bookings b JOIN hotels h ON h.id = b.hotel_id WHERE b.booking_id = ?";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                // No row found = no booking with this ID.
                if (!rs.next()) return null;

                // Copy every column of the row into a Booking object.
                Booking b = new Booking();
                b.bookingId = rs.getString("booking_id");
                b.date = rs.getDate("booking_date").toLocalDate();
                b.name = rs.getString("name");
                b.mobile = rs.getString("mobile");
                b.email = rs.getString("email");
                b.address = rs.getString("address");
                b.destination = rs.getString("destination");
                b.vehicle = rs.getString("vehicle");
                b.seats = rs.getInt("seats");
                b.hotelId = rs.getInt("hotel_id");
                b.hotelName = rs.getString("hotel");
                b.totalPrice = rs.getInt("total_price");
                // Turn the saved time into text like 05-12-2026 10:30 AM.
                b.createdAt = rs.getTimestamp("created_at").toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a", Locale.ENGLISH));

                // Second query: read the rooms of this booking from booking_rooms (one row per room type).
                try (PreparedStatement ps2 = con.prepareStatement(
                        "SELECT room_type, qty FROM booking_rooms WHERE booking_id = ?")) {
                    ps2.setString(1, bookingId);
                    try (ResultSet rs2 = ps2.executeQuery()) {
                        while (rs2.next()) {
                            String type = rs2.getString("room_type");
                            int qty = rs2.getInt("qty");
                            // Put the quantity into the matching room field.
                            if (type.equals("Single")) b.singleRooms = qty;
                            if (type.equals("Double")) b.doubleRooms = qty;
                            if (type.equals("Family")) b.familyRooms = qty;
                        }
                    }
                }
                return b;
            }
        }
    }

    // ============================================================
    // LOGIC: Dashboard numbers
    //   Counts destinations, hotels and bookings for the 3 boxes on the Dashboard.
    // ============================================================
    public int[] getCounts() throws SQLException {
        Connection con = DBConnection.getConnection();
        // Three counts in one array: [0] destinations, [1] hotels, [2] bookings.
        return new int[] {
                queryInt(con, "SELECT COUNT(DISTINCT destination) FROM hotels"),
                queryInt(con, "SELECT COUNT(*) FROM hotels"),
                queryInt(con, "SELECT COUNT(*) FROM bookings")
        };
    }
}
