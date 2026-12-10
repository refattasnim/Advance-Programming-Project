==============================================================
  TRAVEL AGENCY - BOOKING SYSTEM
  Java Swing Desktop Application with MySQL Database
==============================================================
  Advanced Programming Lab Project  |  Course Code: CSE 342
  Department of CSE, Bangladesh University of Business and
  Technology (BUBT)
  Submitted to: M. A. Nur Quraishi, Lecturer
==============================================================


1. PROJECT OVERVIEW
--------------------------------------------------------------
This is a desktop application for a travel agency. It lets the
agency book tours for customers, track seat and room availability,
look up old bookings, and print a booking voucher.

Destinations: Cox Bazar, Sundarban, Saint Martin, Sajek, Sylhet
(5 hotels per destination, 25 hotels in total).


2. MAIN FEATURES
--------------------------------------------------------------
  * Dashboard   - number of destinations, hotels and bookings + the main menu.
  * Book Travel - a simple booking form in only 3 steps (Edit is possible
                  on the confirmation page):
                    Step 1  Customer details  (name, mobile, Gmail, address)
                    Step 2  Trip details      (date, destination, vehicle,
                                               seats, hotel, rooms)
                    Step 3  Confirmation      (check everything, then confirm)
  * View Booking - search a booking by its Booking ID and see all details.
  * Voucher     - prints the booking voucher on A4 paper.
  * Input validation (see Validator.java, PhoneInput.java):
                  - Mobile : "+880" label + a text box. Paste "+8801712345678",
                             "01712345678" or "1712-345678" and it becomes
                             "1712 345678". Only digits are accepted.
                             When Next is pressed, a message tells what is wrong
                             (1st digit 1, 2nd digit 3-9 = operator 013..019,
                             10 digits in total).
                  - Email  : lowercase letters and numbers only, must end
                             with @gmail.com (capital letters are changed
                             to small letters automatically).
                  - Date   : a date box with up/down arrows (dd-mm-yyyy);
                             past days cannot be chosen.
                  - Seats and rooms are chosen with  - 2 +  buttons and are
                             limited to what is still available.
  * Live availability - seats and rooms are counted per date, so a
                  vehicle or hotel cannot be overbooked on the same day.
  * Safe saving - a booking is saved with a database transaction
                  (commit / rollback) and gets a unique ID like BK45821.
  * Speed       - database connections are kept open and reused (DBConnection),
                  and every database call runs in the background (Async.java),
                  so the window never freezes.
  * Database Settings - if MySQL cannot be reached, a settings window
                  opens so the connection can be corrected without
                  changing any code.


3. PRICES AND DISCOUNT
--------------------------------------------------------------
  Vehicle   Price per seat        Room type   Price per room
  Bus         500 BDT             Single        2000 BDT
  Train       800 BDT             Double        3500 BDT
  Plane      3000 BDT             Family        5000 BDT

  7 or more seats = 10% discount on the TRANSPORT cost only.
  Total = Rooms + Transport - Discount

  Example: Train x 10 seats (8000) - 10% (800) + Double x 1 (3500)
           + Family x 2 (10000) = 20700 BDT


4. TECHNOLOGIES USED
--------------------------------------------------------------
  Language   : Java 17 or newer
  GUI        : Java Swing (ocean blue + sunset orange theme, colors are in UI.java)
  Database   : MySQL (JDBC, mysql-connector-j 8.4.0)
  Build tool : Apache Maven (maven-shade-plugin builds one runnable jar)
  Packaging  : jpackage (Windows .exe with Java included)


5. DATABASE DESIGN
--------------------------------------------------------------
Database name: travel_agency

  hotels         - destination, hotel name, number of single / double /
                   family rooms, and bus / train / plane seats
  bookings       - booking id, date, customer details (name, mobile,
                   email, address), destination, vehicle, seats,
                   hotel, total price
  booking_rooms  - rooms taken in each booking (type and quantity)

Tables are linked with foreign keys; deleting a booking also deletes
its rooms (ON DELETE CASCADE).


6. PROJECT STRUCTURE
--------------------------------------------------------------
  src/travelagency/     all Java source code (package "travelagency")
  src/db.properties     default database settings
  database/             schema.sql          (tables + 25 hotels, for local MySQL / XAMPP)
                        schema-online.sql   (same, for a hosted MySQL database)
  pom.xml               Maven configuration
  make-exe.bat          NO Maven needed: makes the jar AND dist\TravelAgency\TravelAgency.exe
  build.bat             builds target\travelJ.jar with Maven (optional way)
  run.bat               runs target\travelJ.jar
  lib\                  the MySQL driver (mysql-connector-j-8.4.0.jar)
  build\, dist\         created by make-exe.bat (not uploaded to GitHub)
  HOW_IT_WORKS.txt      the big picture and the flow of one booking
  LOGIC_INDEX.txt       table: topic -> file -> method


7. REQUIREMENTS
--------------------------------------------------------------
To RUN the application:
  - Java 17 or newer (or use the .exe, which has Java inside)
  - MySQL running (XAMPP is fine)

To BUILD from source, additionally:
  - JDK 17+ (check with:  javac -version)  -> then run make-exe.bat
  - (Maven is optional, only if you prefer build.bat)


8. HOW TO RUN
--------------------------------------------------------------
STEP 1 - Database
  Start MySQL (XAMPP) and import  database/schema.sql
  (it creates the database "travel_agency", the 3 tables and 25 hotels).
  For a hosted database import  database/schema-online.sql  instead.

STEP 2 - Connection settings
  Default settings are in src/db.properties:
      db.host=localhost
      db.port=3306
      db.name=travel_agency
      db.user=root
      db.pass=
      db.ssl=PREFERRED
  To use another database, change them in the app: open
  "Database Settings", enter host, port, database, user and
  password, click "Test connection", then OK. The settings are saved in
  ~/.travelJ/db.properties (on your PC only).

STEP 3 - Make the program (needed once)
  Windows : double-click make-exe.bat   (needs only a JDK 17+ and internet)
            -> dist\TravelAgency\TravelAgency.exe   (double-click to run, Java is inside)
            -> build\travelJ.jar                     (java -jar build\travelJ.jar)
  With Maven instead:  mvn clean package   -> target/travelJ.jar
  With IntelliJ: run the main method of travelagency.Application

STEP 4 - Run
  Double-click dist\TravelAgency\TravelAgency.exe
  To give it to someone: zip the folder dist\TravelAgency (their PC needs no Java).

If the database cannot be reached, the "Database Settings" window opens
automatically. It can also be opened later from the link at the bottom
of the app.


9. COMMENTS IN THE CODE (how to read the source for the presentation)
--------------------------------------------------------------
Every file has comments, so the code can be explained step by step:
  * The top of EVERY .java file has a box with  FILE / ROLE / KEY POINTS.
  * "LOGIC:" boxes mark the business rules (prices, discount, validation,
    availability, saving a booking). Search  LOGIC:  to jump to them.
  * "DESIGN" marks code that is only about the look (colors, drawing).
  * "STEP 1, STEP 2 ..." inside a method shows the order in which it works.
  * Short comments above lines and blocks explain what they do.
Read these files next:
  LOGIC_INDEX.txt   - table: topic -> file -> method (quick answers while presenting)
  HOW_IT_WORKS.txt  - the big picture, the flow of one booking, short answers to questions


10. TEAM CONTRIBUTION
--------------------------------------------------------------
The code was divided equally among three members (about 1,370 lines
each), and one member prepared the project report.

  Refat Tasnim (20255103075)   Database and Backend
    Database design and connection, booking save with transaction,
    price and discount calculation, input validation, dashboard,
    booking search, printable voucher, program start, database
    settings window, background tasks.
    Files: Application, BookingDAO, DBConnection, DbSettingsDialog,
           Async, Booking, Validator, DashboardPage, ViewPage,
           VoucherPrinter, schema.sql

  Marzia Islam Mim (20255103066)   Booking Flow
    3-step booking form, live seat and room availability, live total
    price, date selection, receipt.
    Files: BookingWizard, CustomerStep, TripStep, Counter, DatePicker,
           PhoneInput, ReceiptPanel

  Md. Adnan Sami (20255103068)   User Interface and Design
    Main window, navigation bar, footer, colour theme, icons, reusable
    components, step indicator, screen fitting.
    Files: MainFrame, UI, Widgets, Icons, Stepper, ChoiceTile,
           GradientPanel

  Sayem All Imam (20255103051)   Documentation
    Prepared the complete project report.

Source code: https://github.com/refattasnim/Advance-Programming-Project