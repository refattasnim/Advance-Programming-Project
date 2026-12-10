// ============================================================================
// FILE : TripStep.java
// ROLE : Step 2 of the booking: destination, date, vehicle, seats, hotel and rooms.
//        It writes the choices into the Booking object and goes to step 3 only when they are valid.
// KEY POINTS:
//   - Live availability: seats / rooms left on the chosen date (BookingDAO.availability)
//   - Live total price on screen (updateTotal) using the same rules as Booking.calculateTotal()
//   - On Next the database is asked ONE MORE TIME, because another PC may have booked in between
// ============================================================================
package travelagency;

// Imports: swing = components, EmptyBorder = empty space around a component, awt = layouts,
// BiConsumer = an action that takes two values (error message, wrong box).
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

// ----------------------------------------------------------------------------
// Step 2 of the booking: destination, date, vehicle, seats, hotel, rooms.
// It writes the choices into the Booking "b" and calls onNext when they are valid.
public class TripStep extends Card {
    // The vehicle and room-type names come from BookingDAO, so every class uses the same order
    // (Bus, Train, Plane / Single, Double, Family).
    private static final String[] VEHICLES = BookingDAO.VEHICLE_ORDER;
    private static final String[] VEHICLE_ICONS = {"bus", "train", "plane"};
    private static final String[] ROOM_TYPES = BookingDAO.ROOM_ORDER;

    // Given by BookingWizard: b = the booking being filled, dao = database access, dests = destination names.
    private final Booking b;
    private final BookingDAO dao;
    private final List<String> dests;
    private final BiConsumer<String, String> onFail;   // shows an error message on the page (message, wrong box)
    private final Runnable onBack;           // goes back to the customer step
    private final Runnable onNext;           // goes to the confirmation step

    // Screen parts of this page:
    // hotels = hotels of the chosen destination, tiles = the Bus / Train / Plane cards,
    // counters = the - 2 + boxes for seats and rooms, labels = small texts that change.
    private List<Hotel> hotels = new ArrayList<>();
    private DatePicker datePicker;
    private JComboBox<String> destBox, hotelBox;
    private final ChoiceTile[] tiles = new ChoiceTile[3];
    private String vehicle;
    private Counter seatsCounter;
    private final Counter[] roomCounters = new Counter[3];
    private final JLabel[] roomInfo = new JLabel[3];
    private JLabel statusLabel, totalLabel, totalNote;
    private RoundButton tripNext;
    private BookingDAO.Availability avail;     // seats and rooms left (null = not loaded yet)
    private boolean loading = false;           // true while the boxes are being filled (ignore their events)

    public TripStep(Booking b, BookingDAO dao, List<String> dests,
                    BiConsumer<String, String> onFail, Runnable onBack, Runnable onNext, String errorBox) {
        super("Trip details", "Choose where and when you travel, how you get there, and where you stay");
        this.b = b;
        this.dao = dao;
        this.dests = dests;
        this.onFail = onFail;
        this.onBack = onBack;
        this.onNext = onNext;

        // "loading" is true while we fill the boxes by code. Their change events are ignored during that time.
        loading = true;
        // Date box: starts at the date chosen before (or today). Earliest = today, latest = today + 2 years.
        LocalDate today = Validator.today();
        LocalDate shown = (b.date != null && !b.date.isBefore(today)) ? b.date : today;
        datePicker = new DatePicker(shown, today, today.plusYears(2));

        // Drop-downs: the first item is a hint ("Select destination"), the real items come after it.
        destBox = UI.comboBox();
        hotelBox = UI.comboBox();
        destBox.addItem("Select destination");
        for (String d : dests) destBox.addItem(d);
        if (b.destination != null) destBox.setSelectedItem(b.destination);
        // Fill the hotel drop-down for the chosen destination.
        loadHotels();
        if (b.hotelName != null) hotelBox.setSelectedItem(b.hotelName);

        // Restore earlier choices (when the person comes back with Back / Edit). Seats start at 1.
        vehicle = b.vehicle;
        seatsCounter = new Counter(b.seats > 0 ? b.seats : 1, 1, 50);
        roomCounters[0] = new Counter(b.singleRooms, 0, 20);
        roomCounters[1] = new Counter(b.doubleRooms, 0, 20);
        roomCounters[2] = new Counter(b.familyRooms, 0, 20);
        // The boxes are ready. From now on, changes must be handled.
        loading = false;

        // Small texts: availability status, total price and the price details.
        statusLabel = UI.label(" ", Font.PLAIN, 13, UI.MUTED);
        totalLabel = UI.heading("0 BDT", 22, UI.PRIMARY);
        totalNote = UI.label(" ", Font.PLAIN, 13, UI.MUTED);

        // Build the page from top to bottom:
        // 1) Destination and date
        body.put(sectionTitle("pin", "Destination and date", "Where do you want to go, and on which day?"), 12);
        body.put(pair(labeled("Destination", destBox), labeled("Travel date", datePicker)), 16);
        body.put(statusLabel, 14);
        body.put(divider(), 16);

        // 2) Transport: three vehicle cards and the number of seats
        body.put(sectionTitle("bus", "Transport", "Pick a vehicle and the number of seats"), 12);
        JPanel tileRow = new JPanel(new GridLayout(1, 3, 12, 0));
        tileRow.setOpaque(false);
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            tiles[i] = new ChoiceTile(VEHICLE_ICONS[i], VEHICLES[i], Booking.seatPrice(VEHICLES[i]) + " BDT / seat");
            tiles[i].addActionListener(e -> chooseVehicle(idx));
            tiles[i].setSelectedTile(VEHICLES[i].equals(vehicle));
            tileRow.add(tiles[i]);
        }
        body.put(tileRow, 12);
        body.put(counterRow("Number of seats", "7 or more seats get 10% off the transport cost", null, seatsCounter), 16);
        body.put(divider(), 16);

        // 3) Hotel and rooms
        body.put(sectionTitle("hotel", "Hotel and rooms", "Choose a hotel, then how many rooms of each type"), 12);
        body.put(labeled("Hotel", hotelBox), 12);
        for (int i = 0; i < 3; i++) {
            roomInfo[i] = UI.label(roomPriceText(i), Font.PLAIN, 13, UI.MUTED);
            body.put(counterRow(ROOM_TYPES[i] + " room", null, roomInfo[i], roomCounters[i]), i < 2 ? 8 : 16);
        }

        // 4) The "Estimated total" box.
        RoundPanel sum = new RoundPanel(UI.LIGHT, null, 14);
        sum.setLayout(new BorderLayout(12, 0));
        sum.setBorder(new EmptyBorder(12, 18, 12, 18));
        Column left = new Column();
        left.put(UI.label("Estimated total", Font.BOLD, 14, UI.DARK), 2);
        left.put(totalNote, 0);
        sum.add(left, BorderLayout.CENTER);
        sum.add(totalLabel, BorderLayout.EAST);
        body.put(sum, 18);

        // 5) Back and Next buttons. Back first remembers the input (keepTripInput), so nothing is lost.
        RoundButton back = UI.lightButtonIcon("Back", "arrow-left");
        back.addActionListener(e -> { keepTripInput(); onBack.run(); });
        tripNext = UI.primaryButtonIconRight("Next", "arrow-right");
        tripNext.addActionListener(e -> submitTrip());
        body.put(UI.row(10, back, tripNext), 0);

        // Connect the events: when something changes, check the availability again or update the total price.
        datePicker.onChange(d -> refreshInfo());
        destBox.addActionListener(e -> { if (!loading) { loadHotels(); refreshInfo(); } });
        hotelBox.addActionListener(e -> { if (!loading) refreshInfo(); });
        seatsCounter.onChange(this::updateTotal);
        for (Counter rc : roomCounters) rc.onChange(this::updateTotal);

        // Show the starting total price and check the availability once.
        updateTotal();
        refreshInfo();
        showErrorBox(errorBox);
    }

    // ============================================================
    // LOGIC: Pointing at the wrong box after an error
    //   "box" is one of: date, destination, vehicle:<Bus|Train|Plane>, seats, hotel, room:<Single|Double|Family>.
    //   That box gets a red border and the cursor (the red goes away when the person fixes it).
    //   Normal open (no error): nothing is marked.
    // ============================================================
    private void showErrorBox(String box) {
        if (box == null) return;
        JComponent mark = null, cursor = null;
        if (box.equals("date")) { mark = datePicker; cursor = datePicker.getFocusTarget(); }
        else if (box.equals("destination")) { mark = destBox; cursor = destBox; }
        else if (box.equals("seats")) { mark = seatsCounter; cursor = seatsCounter; }
        else if (box.equals("hotel")) { mark = hotelBox; cursor = hotelBox; }
        else if (box.startsWith("vehicle:")) {
            int i = indexOf(VEHICLES, box.substring(8));
            if (i >= 0) { mark = tiles[i]; cursor = tiles[i]; }
        } else if (box.startsWith("room:")) {
            int i = indexOf(ROOM_TYPES, box.substring(5));
            if (i >= 0) { mark = roomCounters[i]; cursor = roomCounters[i]; }
        }
        if (mark == null) return;
        UI.markAndFocusLater(mark, cursor);
    }


    // A section heading: icon box on the left, title and a small hint text next to it.
    private JComponent sectionTitle(String icon, String title, String hint) {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        p.add(UI.iconBox(icon, 38), BorderLayout.WEST);
        Column t = new Column();
        t.put(UI.heading(title, 17, UI.DARK), 1);
        t.put(UI.label(hint, Font.PLAIN, 13, UI.MUTED), 0);
        JPanel mid = new JPanel(new GridBagLayout());
        mid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        mid.add(t, g);
        p.add(mid, BorderLayout.CENTER);
        return p;
    }

    // A thin grey line between the sections.
    private JComponent divider() {
        JPanel p = new JPanel();
        p.setBackground(UI.BORDER);
        p.setPreferredSize(new Dimension(10, 1));
        return p;
    }

    // One grey row: title (and help or price text) on the left, the - 2 + counter on the right.
    private JComponent counterRow(String title, String help, JLabel info, Counter counter) {
        RoundPanel p = new RoundPanel(UI.BG, null, 14);
        p.setLayout(new BorderLayout(12, 0));
        p.setBorder(new EmptyBorder(10, 16, 10, 12));
        Column t = new Column();
        t.put(UI.label(title, Font.BOLD, 15, UI.DARK), 2);
        if (info != null) t.put(info, 0);
        else t.put(UI.label(help, Font.PLAIN, 13, UI.MUTED), 0);
        p.add(t, BorderLayout.CENTER);
        JPanel box = new JPanel(new GridBagLayout());
        box.setOpaque(false);
        box.add(counter);
        p.add(box, BorderLayout.EAST);
        return p;
    }

    // Text like "2000 BDT per room".
    private String roomPriceText(int i) {
        return Booking.roomPrice(ROOM_TYPES[i]) + " BDT per room";
    }

    // ============================================================
    // LOGIC: Choosing a vehicle (Bus / Train / Plane)
    //   A sold-out vehicle cannot be selected. Selecting one updates seats limit and total price.
    // ============================================================
    private void chooseVehicle(int idx) {
        if (tiles[idx].isSoldOut()) return;
        vehicle = VEHICLES[idx];
        for (int i = 0; i < 3; i++) {
            tiles[i].setSelectedTile(i == idx);
            UI.setError(tiles[i], false);
        }
        applyAvailability();
        updateTotal();
    }

    // ============================================================
    // LOGIC: Live total price on screen
    //   Builds a temporary Booking with the current choices and shows Booking.calculateTotal().
    //   Runs every time vehicle, seats or rooms change.
    // ============================================================
    private void updateTotal() {
        // A temporary Booking is used only to calculate the price with the SAME rules (Booking.calculateTotal()).
        Booking t = new Booking();
        t.vehicle = vehicle == null ? "" : vehicle;
        t.seats = vehicle == null ? 0 : seatsCounter.getValue();
        t.singleRooms = roomCounters[0].getValue();
        t.doubleRooms = roomCounters[1].getValue();
        t.familyRooms = roomCounters[2].getValue();
        totalLabel.setText(t.calculateTotal() + " BDT");
        String note = "Transport " + (t.transportCost() - t.discount()) + " + Rooms " + t.roomCost();
        if (t.discount() > 0) note += "   (10% transport discount applied)";
        totalNote.setText(note);
    }

    // The selected destination, or null if the hint text is still shown.
    // (Index 0 is the hint, so the real items start at index 1.)
    private String chosenDestination() {
        int index = destBox.getSelectedIndex();
        if (index <= 0) return null;
        return dests.get(index - 1);
    }

    // The selected hotel, or null if no hotel is chosen yet.
    private Hotel chosenHotel() {
        int index = hotelBox.getSelectedIndex();
        if (index <= 0) return null;
        return hotels.get(index - 1);
    }

    // ============================================================
    // LOGIC: Hotels of the chosen destination
    //   Fills the hotel drop-down from the in-memory hotel cache (BookingDAO.getHotels).
    // ============================================================
    private void loadHotels() {
        boolean wasLoading = loading;
        loading = true;
        hotelBox.removeAllItems();
        hotelBox.addItem("Select hotel");
        hotels = new ArrayList<>();
        String dest = chosenDestination();
        if (dest != null) {
            try {
                hotels = dao.getHotels(dest);
                for (Hotel h : hotels) hotelBox.addItem(h.name);
            } catch (SQLException e) {
                hotels = new ArrayList<>();
            }
        }
        loading = wasLoading;
    }

    // ============================================================
    // LOGIC: Live availability check
    //   Runs when date, destination or hotel changes. The database question runs in the background (Async)
    //   and then applyAvailability() updates the screen.
    // ============================================================
    private void refreshInfo() {
        if (loading) return;
        // Read what is selected now.
        final LocalDate date = datePicker.getDate();
        final String dest = chosenDestination();
        final Hotel hotel = chosenHotel();

        // No destination yet -> nothing to check.
        if (dest == null) {
            avail = null;
            statusLabel.setText("Select a destination to see live availability.");
            applyAvailability();
            return;
        }
        statusLabel.setText("Checking availability...");
        // Ask the database in the background. Hotel id 0 = no hotel chosen yet (only the seats are counted).
        Async.run(() -> avail = dao.availability(date, dest, hotel == null ? 0 : hotel.id),
                () -> {
                    statusLabel.setText("Live availability for " + Validator.formatDate(date) + (hotel == null ? " (select a hotel to see rooms)" : ""));
                    applyAvailability();
                },
                message -> statusLabel.setText("Database error: " + message));
    }

    // ============================================================
    // LOGIC: Showing seats left / sold out / room limits
    //   Writes 'x seats left' or 'Sold out' on each vehicle card,
    //   sets the maximum of the seats counter and of each room counter.
    // ============================================================
    private void applyAvailability() {
        for (int i = 0; i < 3; i++) {
            if (avail == null) {
                tiles[i].setInfo("", false);
            } else {
                // Vehicle cards: show "x seats left" or "Sold out". If the chosen vehicle just sold out, unselect it.
                int left = avail.seats[i];
                tiles[i].setInfo(left == 0 ? "Sold out" : left + " seats left", left == 0);
                if (left == 0 && VEHICLES[i].equals(vehicle)) {
                    vehicle = null;
                    tiles[i].setSelectedTile(false);
                    updateTotal();
                }
            }
        }
        // Seats counter: its maximum is the number of seats left for the chosen vehicle (50 if none is chosen yet).
        int vi = indexOf(VEHICLES, vehicle);
        seatsCounter.setMax(avail == null || vi < 0 ? 50 : Math.max(1, avail.seats[vi]));

        // Rooms: show how many rooms are left of each type. The counters cannot go above that number.
        boolean haveHotel = chosenHotel() != null;
        for (int i = 0; i < 3; i++) {
            if (avail == null || !haveHotel) {
                roomInfo[i].setText(roomPriceText(i) + (haveHotel || avail == null ? "" : "  -  select a hotel first"));
                roomCounters[i].setMax(20);
            } else {
                int left = avail.rooms[i];
                roomInfo[i].setText(roomPriceText(i) + "  -  " + (left == 0 ? "none available" : left + " available"));
                roomInfo[i].setForeground(left == 0 ? UI.RED : UI.MUTED);
                roomCounters[i].setMax(left);
            }
        }
    }

    // Position of a value in an array, or -1 if it is not found.
    private static int indexOf(String[] arr, String v) {
        for (int i = 0; i < arr.length; i++) if (arr[i].equals(v)) return i;
        return -1;
    }

    // Copies everything the person chose into the Booking "b", so nothing is lost when the page is left.
    private void keepTripInput() {
        if (datePicker == null) return;
        b.date = datePicker.getDate();
        b.destination = chosenDestination();
        b.vehicle = vehicle;
        b.seats = seatsCounter.getValue();
        b.singleRooms = roomCounters[0].getValue();
        b.doubleRooms = roomCounters[1].getValue();
        b.familyRooms = roomCounters[2].getValue();
        Hotel hotel = chosenHotel();
        if (hotel != null) {
            b.hotelId = hotel.id;
            b.hotelName = hotel.name;
        } else {
            b.hotelId = 0;
            b.hotelName = null;
        }
    }

    // ============================================================
    // LOGIC: Step 2 checks (Next button)
    //   1) date not in the past, destination, vehicle, seats>=1, hotel, rooms>=1 are chosen
    //   2) then the database is asked ONE MORE TIME if seats and rooms are still free
    //   3) if all fine -> onNext.run() goes to Step 3 (confirmation)
    // ============================================================
    private void submitTrip() {
        // STEP 1: save the choices into the booking, then check them one by one (the first problem wins).
        keepTripInput();

        if (b.date == null || b.date.isBefore(Validator.today())) {
            fail("Past dates are not allowed! Please select today or a future date.", "date");
            return;
        }
        if (b.destination == null) { fail("Please select a destination.", "destination"); return; }
        if (b.vehicle == null) { fail("Please choose a vehicle (Bus, Train or Plane).", "vehicle:" + VEHICLES[0]); return; }
        if (b.seats < 1) { fail("Please choose at least 1 seat.", "seats"); return; }
        if (b.hotelId == 0) { fail("Please select a hotel.", "hotel"); return; }
        if (b.roomCount() < 1) { fail("Please book at least one room.", "room:" + ROOM_TYPES[0]); return; }

        // ask the database again before going to Step 3 (runs in background)
        tripNext.setEnabled(false);
        tripNext.setText("Checking...");
        final Booking check = b;
        Async.run(() -> avail = dao.availability(check.date, check.destination, check.hotelId),
                () -> {
                    // STEP 3: compare the wish with what is really left right now.
                    int seatsLeft = avail.seats[indexOf(VEHICLES, check.vehicle)];
                    if (seatsLeft < 1) {
                        fail("No " + check.vehicle + " seats available on " + Validator.formatDate(check.date)
                                + ". Please choose another vehicle or date.", "vehicle:" + check.vehicle);
                        return;
                    }
                    if (check.seats > seatsLeft) { fail("Only " + seatsLeft + " " + check.vehicle + " seats are available.", "seats"); return; }
                    for (int i = 0; i < 3; i++) {
                        if (check.roomsOf(ROOM_TYPES[i]) > avail.rooms[i]) {
                            fail("Only " + avail.rooms[i] + " " + ROOM_TYPES[i] + " rooms are available in " + check.hotelName + ".", "room:" + ROOM_TYPES[i]);
                            return;
                        }
                    }
                    // Everything is fine -> go to step 3 (confirmation).
                    onNext.run();
                },
                message -> fail("Database error: " + message, null));
    }

    // Shortcut: passes the error message and the wrong box to the wizard, which redraws the page.
    private void fail(String message, String box) {
        onFail.accept(message, box);
    }

    // Layout helpers below: a bold label, a label with its input, and two items side by side.
    private JLabel fieldLabel(String text) {
        return UI.label(text, Font.BOLD, 15, UI.DARK);
    }

    private JComponent labeled(String label, JComponent input) {
        Column c = new Column();
        c.put(fieldLabel(label), 6);
        c.put(input, 0);
        return c;
    }

    private JComponent pair(JComponent left, JComponent right) {
        JPanel p = new JPanel(new GridLayout(1, 2, 16, 0));
        p.setOpaque(false);
        p.add(left);
        p.add(right);
        return p;
    }
}
