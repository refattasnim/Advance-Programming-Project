# ✈️ Travel Agency Booking System

A desktop Travel Agency Booking System built with **Java Swing** and **MySQL** as an Advanced Programming Lab project. Users can book travel packages (transport + hotel rooms), check live availability, get a receipt and printable voucher, and look up old bookings by a unique Booking ID.

> **Advanced Programming Lab Project** · Course Code: CSE 342
> Department of Computer Science and Engineering, Bangladesh University of Business and Technology (BUBT)

| | |
|---|---|
| **Presented by** | Sayem All Imam (ID: 20255103051), Marzia Islam Mim (ID: 20255103066), Md. Adnan Sami (ID: 20255103068), Refat Tasnim (ID: 20255103075) |
| **Submitted to** | M. A. Nur Quraishi, Lecturer, Department of CSE, BUBT |

---

## 📌 Project Overview

The system has two main features:

1. **Book Travel:** enter customer details, choose trip details, confirm the booking, and get a receipt with a printable voucher.
2. **View Booking:** find a previous booking by its Booking ID and print the voucher again.

## ✨ Features

- Dashboard with the number of destinations, hotels and bookings
- Five travel destinations, each with five hotels (25 hotels in total)
- Three transport options (Bus, Train, Plane) and three room types (Single, Double, Family)
- 3-step booking form: Customer → Trip → Confirmation
- Mobile number, email and date validation (wrong input shows a message, no crash)
- Real-time seat and room availability, counted per date and destination
- Overbooking prevention: availability is checked again just before saving
- 10% transport discount for 7 or more seats
- Automatic live price calculation
- Confirmation screen with edit customer, edit trip and cancel options
- Unique Booking ID (`BK` + 5 digits, example: `BK67365`)
- Safe saving with a database transaction (commit / rollback)
- Receipt on screen and printable A4 voucher
- Background database tasks, so the window never freezes
- Confirm button is disabled after one click to stop double submission
- Database Settings window to fix the connection without changing code

## 🛠️ Technologies Used

- Java 27
- Java Swing (GUI)
- MySQL
- JDBC (`mysql-connector-j` 8.4.0)
- Apache Maven (`maven-shade-plugin` builds one runnable jar)
- `jpackage` (Windows `.exe` with Java included)
- IntelliJ IDEA (IDE)
- Git and GitHub (version control)

## 📍 Available Destinations

Cox Bazar · Sundarban · Saint Martin · Sajek · Sylhet

## 💰 Pricing

| Transport | Price per Seat |
|-----------|---------------:|
| Bus       | 500 BDT |
| Train     | 800 BDT |
| Plane     | 3000 BDT |

| Room Type | Price per Room |
|-----------|---------------:|
| Single    | 2000 BDT |
| Double    | 3500 BDT |
| Family    | 5000 BDT |

**Discount policy:** booking 7 or more seats gives a 10% discount on the transport cost only (rooms get no discount).

**Total Price = Room Cost + Transport Cost − Discount**

**Example:** 10 train seats + 1 Double room + 2 Family rooms

```
Train x 10 @ 800             8000 BDT
Transport discount (10%)    - 800 BDT
Double room x 1 @ 3500       3500 BDT
Family room x 2 @ 5000      10000 BDT
TOTAL                       20700 BDT
```

## 📂 Project Structure

```
Advance-Programming-Project/
│
├── lib/
│   └── mysql-connector-j.jar
│
├── src/
│   ├── db.properties
│   └── travelagency/              # All Java source files
│       ├── Application.java
│       ├── Async.java
│       ├── Booking.java
│       ├── BookingDAO.java
│           ├── Booking.java
│           └── Hotel.java
│       ├── BookingWizard.java
│       ├── ChoiceTile.java
│       ├── Counter.java
│       ├── CustomerStep.java
│       ├── DashboardPage.java
│       ├── DatePicker.java
│       ├── DBConnection.java
│       ├── DbSettingsDialog.java
│       ├── GradientPanel.java
│       ├── Icons.java
│       ├── MainFrame.java
│       ├── PhoneInput.java
│       ├── ReceiptPanel.java
│       ├── Stepper.java
│       ├── TripStep.java
│       ├── UI.java
│       ├── Validator.java
│       ├── ViewPage.java
│       ├── VoucherPrinter.java
│       └── Widgets.java
│           ├── Card.java
│           ├── Column.java
│           ├── RoundButton.java
│           ├── RoundPanel.java
│           └── TileButton.java
│
├── database/
│   ├── schema.sql                 # Local MySQL / XAMPP database
│   └── schema-online.sql          # Hosted MySQL database
│
├── pom.xml                        # Maven configuration
├── build.bat                      # Build project using Maven
├── run.bat                        # Run the built JAR
├── make-exe.bat                   # Build JAR + Windows EXE
│
├── HOW_IT_WORKS.txt               # Booking workflow explanation
├── LOGIC_INDEX.txt                # Topic → File → Method index
├── .gitignore
│
├── Project Report.pdf                        # project report 
├── Travel Agency Booking System.pptx         # presentation (PowerPoint)
├── Travel Agency Booking System.pdf          # presentation (PDF)
├── Travel Agency Booking System Script.pdf   # presentation script
│
└── README.md
```

## 🚀 How to Run

**Requirements:** JDK 17 or newer (check with `javac -version`) and MySQL (XAMPP or any MySQL server). Maven is optional.

```bash
# 1. Clone the repository
git clone https://github.com/refattasnim/Advance-Programming-Project.git

# 2. Open the project folder
cd Advance-Programming-Project
```

**3. Create the database**

Start MySQL (XAMPP), then import the schema:

```bash
mysql -u root -p < database/schema.sql
```

For a hosted database, import `database/schema-online.sql` instead.

**4. Check the connection settings** in `src/db.properties`:

```properties
db.host=localhost
db.port=3306
db.name=travel_agency
db.user=root
db.pass=
db.ssl=PREFERRED
```

I can also change them later in the app from the **Database Settings** window. They are saved in `~/.travelJ/db.properties`.

**5. Build and run**

Option A: Windows, no Maven needed

```bat
make-exe.bat
```

This creates `build\travelJ.jar` and `dist\TravelAgency\TravelAgency.exe` (Java is included, so it runs on a PC without Java).

Option B: Maven

```bash
mvn clean package
java -jar target/travelJ.jar
```

Option C: IntelliJ IDEA

Open the project and run the `main` method of `travelagency.Application`.

## 🖥️ Application Screens

1. **Dashboard:** counts of destinations, hotels and bookings, plus **Book Travel** and **View Booking** buttons.
2. **Book Travel:** the 3-step booking wizard.
3. **Receipt:** the final receipt with the Booking ID and a **Print Voucher** button.
4. **View Booking:** type a Booking ID to see the same receipt again. A wrong ID shows `Booking ID not found !`.

## 📸 Application Workflow

1. Enter customer information (name, mobile, email, address).
2. Select travel date and destination.
3. Choose transport and number of seats.
4. Select a hotel and room types.
5. Review the booking summary, then choose:
   - **Confirm** to save
   - **Edit** customer details
   - **Edit** trip details
   - **Cancel**
6. Receive a Booking ID and receipt.
7. Print the voucher.

To see an old booking, open **View Booking** and type the ID.

## ✅ Input Validation

| Field | Rule |
|-------|------|
| Name / Address | Cannot be empty |
| Mobile | Bangladesh format, `+880` label shown, 10 digits after it. First digit 1, second digit 3 to 9 (operator code 013 to 019). Pasted `+8801712345678` or `01712345678` is cleaned automatically |
| Email | Small letters and numbers only, must end with `@gmail.com` (capital letters are changed to small letters) |
| Date | `dd-mm-yyyy` date picker, past days cannot be chosen |
| Seats / Rooms | Chosen with `-  2  +` buttons, limited to what is still available |

## 🗂️ Database

Database name: `travel_agency`

| Table | Purpose |
|-------|---------|
| `hotels` | One row per hotel: single / double / family rooms and bus / train / plane seats. The seats of a destination are the sum of its hotels' rows |
| `bookings` | One row per booking: Booking ID, date, customer details, destination, vehicle, seats, hotel, total price |
| `booking_rooms` | Room type and quantity for each booking |

The tables are linked with foreign keys. Deleting a booking also deletes its rooms (`ON DELETE CASCADE`). To add a hotel or destination, insert a new row in `hotels`.

## 🧠 How the Code Works

| Area | Files | What they do |
|------|-------|--------------|
| Start and connection | `Application`, `DBConnection`, `DbSettingsDialog` | Starts the app, tests the database, opens settings if the connection fails |
| Data and price | `Booking` | Booking data, `transportCost`, `discount`, `roomCost`, `calculateTotal` |
| Database work | `BookingDAO` | Availability, save (transaction), unique ID, find booking by ID |
| Validation | `Validator`, `PhoneInput` | Mobile, email and date checks |
| Background tasks | `Async` | Runs slow database work off the screen thread (`SwingWorker`) |
| Booking flow | `BookingWizard`, `CustomerStep`, `TripStep`, `Counter`, `DatePicker`, `ReceiptPanel` | The 3-step form, live availability and total, receipt |
| Pages and printing | `DashboardPage`, `ViewPage`, `VoucherPrinter` | Dashboard, View Booking, printable voucher |
| User interface | `MainFrame`, `UI`, `Widgets`, `Icons`, `Stepper`, `ChoiceTile`, `GradientPanel` | Main window, navigation, colours, icons, reusable components |

Every important rule has a boxed comment starting with `LOGIC:`. Search for `LOGIC:` in your IDE to jump straight to it, or read `LOGIC_INDEX.txt`.

**Concepts practiced:** object-oriented design, Java Swing, JDBC and `PreparedStatement`, SQL joins and `GROUP BY`, database transactions, multithreading with `SwingWorker`, input validation, file and printer output.

## 🧾 Sample Output

**Receipt (shown on screen after confirming, and by View Booking):**

```
================================================
    TRAVEL AGENCY  -  Booking Confirmation
             BOOKING ID : BK67365
================================================
  CUSTOMER
  Name        : Refat Tasnim
  Mobile      : 01401609554
  Email       : refat@gmail.com
  Address     : Mirpur, Dhaka
------------------------------------------------
  TRIP DETAILS
  Travel date : 13-12-2026
  Destination : Cox Bazar
  Vehicle     : Train (10 seats)
  Hotel       : Sayeman Beach Resort
  Rooms       : Double x 1, Family x 2
------------------------------------------------
  PAYMENT
  Train x 10 @ 800                     8000 BDT
  Transport discount (10%)            - 800 BDT
  Double room x 1 @ 3500               3500 BDT
  Family room x 2 @ 5000              10000 BDT
------------------------------------------------
  TOTAL                               20700 BDT
================================================
  Booked on 09-12-2026 10:56 PM
  Please keep this voucher and show your Booking ID at check-in.
================================================
```

**Printable voucher (A4):**

```
Travel Agency
Booking Voucher
Booking ID: BK67365
------------------------------------------------
CUSTOMER
  Name          Refat Tasnim
  Mobile        01401609554
  Email         refat@gmail.com
  Address       Mirpur, Dhaka

TRIP
  Travel date   13-12-2026
  Destination   Cox Bazar
  Vehicle       Train (10 seats)
  Hotel         Sayeman Beach Resort
  Rooms         Double x 1, Family x 2

PAYMENT
  Transport     8000 BDT
  Discount (10%)  - 800 BDT
  Rooms         13500 BDT
------------------------------------------------
  TOTAL         20700 BDT

Booked on 09-12-2026 10:56 PM. Please show your Booking ID at check-in.
```

## 👥 Team Contribution

The code was divided equally among three members (about 1,370 lines each), and one member prepared the project report.

| Member | Area | Responsibilities | Main Files |
|--------|------|------------------|------------|
| **Refat Tasnim** | Database and Backend | Database design and connection, booking save with transaction (commit/rollback), price and discount calculation, input validation, dashboard, booking search, printable voucher, program start, database settings window, background tasks | `Application`, `BookingDAO`, `DBConnection`, `DbSettingsDialog`, `Async`, `Booking`, `Validator`, `DashboardPage`, `ViewPage`, `VoucherPrinter`, `schema.sql` |
| **Marzia Islam Mim** | Booking Flow | 3-step booking form (customer details, trip details, confirmation), live seat and room availability, live total price, date selection, receipt | `BookingWizard`, `CustomerStep`, `TripStep`, `Counter`, `DatePicker`, `PhoneInput`, `ReceiptPanel` |
| **Md. Adnan Sami** | User Interface and Design | Main window, navigation bar, footer, colour theme, icons, reusable components, step indicator, screen fitting | `MainFrame`, `UI`, `Widgets`, `Icons`, `Stepper`, `ChoiceTile`, `GradientPanel` |
| **Sayem All Imam** | Documentation | Prepared the complete project report | Project report |

## 🔮 Possible Future Improvements

- Cancel or edit a booking after it is saved
- Search bookings by name or mobile number
- Support more email providers (not only `@gmail.com`)
- Admin screen to add hotels and change prices without editing the database

## 📚 Academic Information

- **Project Title:** Travel Agency Booking System
- **Project Type:** Advanced Programming Lab Project
- **Course:** Advanced Programming Lab (Course Code: CSE 342)
- **Department:** Computer Science and Engineering
- **Institution:** Bangladesh University of Business and Technology (BUBT)

## 👨‍💻 Authors

Sayem All Imam · Marzia Islam Mim · Md. Adnan Sami · Refat Tasnim
Department of Computer Science and Engineering, BUBT

GitHub: [@refattasnim](https://github.com/refattasnim)

⭐ If you find this project useful, feel free to explore the source code.
