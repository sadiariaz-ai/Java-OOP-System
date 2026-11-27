import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

/*
 * Q2: Library Management System
 * Uses interfaces, inheritance, collections and in-memory records.
 */
public class LibraryManagementSystem {
    public static void main(String[] args) {
        System.out.println("========== QUESTION 2: LIBRARY MANAGEMENT ==========");

        Library library = new Library();

        LibraryMaterial book = new Book("Clean Code", "Robert C. Martin",
                "9780132350884", "Prentice Hall", "1st", 2010,
                "English", "Programming", true);
        LibraryMaterial ebook = new EBook("Java Fundamentals", "James Gosling",
                "E-100", "https://library.example/java", "Kindle, tablet, computer",
                2022, "English", "Programming", false);
        LibraryMaterial audiobook = new AudioBook("The Pragmatic Programmer",
                "Andrew Hunt", "A-200", "John Doe", 600,
                2019, "English", "Technology", false);
        LibraryMaterial dvd = new DVD("Planet Earth", "David Attenborough",
                "D-300", "BBC", "Various", 90,
                "English, Urdu", 2020, "English", "Documentary", false);
        LibraryMaterial childrenBook = new Book("Picture Book", "Jane Author",
                "9780000000001", "Kids Press", "1st", 2021,
                "English", "Children", true);

        library.addMaterial(book);
        library.addMaterial(ebook);
        library.addMaterial(audiobook);
        library.addMaterial(dvd);
        library.addMaterial(childrenBook);

        Patron student = new StudentPatron("P101", "Sara");
        Patron faculty = new FacultyPatron("P102", "Professor Smith");
        Patron senior = new SeniorCitizenPatron("P103", "Mr. Ahmed");
        Patron child = new ChildPatron("P104", "Ali");

        library.addPatron(student);
        library.addPatron(faculty);
        library.addPatron(senior);
        library.addPatron(child);

        LocalDate today = LocalDate.now();

        System.out.println("\n--- Faculty member checks out DVD ---");
        library.checkOut("P102", "D-300", today);
        Loan facultyLoan = library.findActiveLoan("D-300");
        if (facultyLoan != null) {
            System.out.println("Due date (42 days): " + facultyLoan.getDueDate());
            System.out.println("Renewal allowed: " + library.renew("P102", "D-300", today));
        }

        System.out.println("\n--- Student returns a book five days late ---");
        library.checkOut("P101", "9780132350884", today.minusDays(26));
        double fine = library.checkIn("P101", "9780132350884", today, false);
        System.out.printf(Locale.US, "Fine for 5 late days: %.2f%n", fine);
        System.out.println("Fine payment status before payment: "
                + library.hasOutstandingFine("P101"));
        library.payFine("P101", fine);
        System.out.println("Fine payment status after payment: "
                + library.hasOutstandingFine("P101"));

        System.out.println("\n--- Child borrows children's book ---");
        library.checkOut("P104", "9780000000001", today.minusDays(20));
        Loan childLoan = library.findActiveLoan("9780000000001");
        if (childLoan != null) {
            System.out.println("Child loan due date: " + childLoan.getDueDate());
            System.out.println("Child fine for 6 late days: "
                    + childLoan.calculateFine(today));
        }

        System.out.println("\n--- Senior citizen fine reduction ---");
        library.checkOut("P103", "A-200", today.minusDays(31));
        Loan seniorLoan = library.findActiveLoan("A-200");
        if (seniorLoan != null) {
            System.out.printf(Locale.US, "Senior fine after 50%% reduction: %.2f%n",
                    seniorLoan.calculateFine(today));
        }

        System.out.println("\n--- Reservation queue ---");
        // Faculty holds a checked-out DVD; student joins behind faculty.
        library.placeReservation("P101", "D-300", today);
        library.placeReservation("P103", "D-300", today);
        System.out.println("Reservation count for DVD: "
                + library.getReservationCount("D-300"));

        System.out.println("\n--- Search examples ---");
        System.out.println("Search title 'Clean': "
                + library.searchByTitle("Clean").size() + " result(s)");
        System.out.println("Search author 'Robert': "
                + library.searchByAuthor("Robert").size() + " result(s)");
        System.out.println("Search ISBN '9780132350884': "
                + library.searchByISBN("9780132350884").size() + " result(s)");
        System.out.println("Available materials: "
                + library.filterByAvailability(true).size());
        System.out.println("Children category materials: "
                + library.search(new SearchCriteria(null, null, null,
                        null, null, "Children", null)).size());

        System.out.println("\n--- Overdue notices and account status ---");
        library.generateOverdueReport(today);
        library.processNotifications(today);

        System.out.println("\n--- Interlibrary loan ---");
        InterlibraryLoan interlibraryLoan =
                library.requestInterlibraryLoan("P101", "Partner Library",
                        "Rare History Book", today, 5.00);
        System.out.println("Interlibrary loan due date (6 weeks): "
                + interlibraryLoan.getDueDate());
        System.out.printf(Locale.US, "Special handling fee: %.2f%n",
                interlibraryLoan.getHandlingFee());

        System.out.println("\n--- Reports ---");
        library.generatePopularItemsReport();
        library.generateUsageStatistics();

        System.out.println("\nQ2 demonstration completed.");
    }
}

interface Loanable {
    boolean checkOut(Patron patron, LocalDate checkoutDate);
    double checkIn(LocalDate returnDate);
    boolean isOverdue(LocalDate currentDate);
    boolean renew(LocalDate currentDate, boolean hasReservation);
}

interface FineCalculatable {
    double calculateFine(long overdueDays);
    double getFineRate();
    double getMaxFine();
}

interface Searchable {
    List<LibraryMaterial> searchByTitle(String title);
    List<LibraryMaterial> searchByAuthor(String author);
    List<LibraryMaterial> filterByAvailability(boolean available);
}

interface Reportable {
    void generateOverdueReport(LocalDate date);
    void generatePopularItemsReport();
    void generateUsageStatistics();
}

abstract class LibraryMaterial implements Loanable, FineCalculatable {
    private final String barcode;
    private final String title;
    private final String author;
    private final int publicationYear;
    private final String language;
    private final String category;
    private final double fineRate;
    private final double maxFine;
    private boolean available = true;
    private Patron borrowedBy;
    private LocalDate checkoutDate;
    private LocalDate dueDate;
    private int borrowCount;

    public LibraryMaterial(String barcode, String title, String author,
                           int publicationYear, String language, String category,
                           double fineRate, double maxFine) {
        this.barcode = barcode;
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.language = language;
        this.category = category;
        this.fineRate = fineRate;
        this.maxFine = maxFine;
    }

    public String getBarcode() { return barcode; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getPublicationYear() { return publicationYear; }
    public String getLanguage() { return language; }
    public String getCategory() { return category; }
    public boolean isAvailable() { return available; }
    public Patron getBorrowedBy() { return borrowedBy; }
    public LocalDate getDueDate() { return dueDate; }
    public int getBorrowCount() { return borrowCount; }

    public boolean isChildrenMaterial() {
        return "Children".equalsIgnoreCase(category)
                || category.toLowerCase().contains("children");
    }

    @Override
    public boolean checkOut(Patron patron, LocalDate date) {
        if (!available || patron == null) return false;
        available = false;
        borrowedBy = patron;
        checkoutDate = date;
        dueDate = date.plusDays(patron.getLoanPeriodDays());
        borrowCount++;
        return true;
    }

    @Override
    public double checkIn(LocalDate returnDate) {
        if (available || dueDate == null) return 0;
        double fine = calculateFine(Math.max(0,
                ChronoUnit.DAYS.between(dueDate, returnDate)));
        available = true;
        borrowedBy = null;
        checkoutDate = null;
        dueDate = null;
        return fine;
    }

    @Override
    public boolean isOverdue(LocalDate date) {
        return !available && dueDate != null && date.isAfter(dueDate);
    }

    @Override
    public boolean renew(LocalDate currentDate, boolean hasReservation) {
        if (available || dueDate == null || hasReservation
                || currentDate.isAfter(dueDate)) return false;
        dueDate = dueDate.plusDays(borrowedBy.getLoanPeriodDays());
        return true;
    }

    @Override
    public double calculateFine(long overdueDays) {
        return Math.min(Math.max(0, overdueDays) * fineRate, maxFine);
    }

    @Override
    public double getFineRate() { return fineRate; }

    @Override
    public double getMaxFine() { return maxFine; }

    public double fineFor(Patron patron, long days) {
        if (patron == null || patron.isFineExempt()) return 0;
        double fine = calculateFine(days);
        return fine * patron.getFineMultiplier();
    }

    public String getType() { return getClass().getSimpleName(); }
}

class Book extends LibraryMaterial {
    private final String isbn;
    private final String publisher;
    private final String edition;

    public Book(String title, String author, String isbn, String publisher,
                String edition, int year, String language, String category,
                boolean printBook) {
        super(isbn, title, author, year, language, category, 0.25, 10.00);
        this.isbn = isbn;
        this.publisher = publisher;
        this.edition = edition;
    }

    public String getIsbn() { return isbn; }
    public String getPublisher() { return publisher; }
    public String getEdition() { return edition; }
}

class EBook extends LibraryMaterial {
    private final String downloadLink;
    private final String compatibleDevices;

    public EBook(String title, String author, String barcode, String link,
                 String devices, int year, String language, String category,
                 boolean unused) {
        super(barcode, title, author, year, language, category, 0, 0);
        this.downloadLink = link;
        this.compatibleDevices = devices;
    }

    public String getDownloadLink() { return downloadLink; }
    public String getCompatibleDevices() { return compatibleDevices; }

    @Override
    public boolean isOverdue(LocalDate date) {
        // E-books are treated as automatically returned at the due date.
        if (!isAvailable() && getDueDate() != null && date.isAfter(getDueDate())) {
            checkIn(getDueDate());
        }
        return false;
    }
}

class AudioBook extends LibraryMaterial {
    private final String narrator;
    private final int playbackMinutes;

    public AudioBook(String title, String author, String barcode, String narrator,
                     int playbackMinutes, int year, String language, String category,
                     boolean unused) {
        super(barcode, title, author, year, language, category, 0.50, 15.00);
        this.narrator = narrator;
        this.playbackMinutes = playbackMinutes;
    }

    public String getNarrator() { return narrator; }
    public int getPlaybackMinutes() { return playbackMinutes; }
}

class DVD extends LibraryMaterial {
    private final String director;
    private final String actors;
    private final int runtimeMinutes;
    private final String subtitleOptions;

    public DVD(String title, String director, String barcode, String publisher,
               String actors, int runtimeMinutes, String subtitles, int year,
               String language, String category, boolean unused) {
        super(barcode, title, director, year, language, category, 1.00, 20.00);
        this.director = director;
        this.actors = actors;
        this.runtimeMinutes = runtimeMinutes;
        this.subtitleOptions = subtitles;
    }

    public String getDirector() { return director; }
    public String getActors() { return actors; }
    public int getRuntimeMinutes() { return runtimeMinutes; }
    public String getSubtitleOptions() { return subtitleOptions; }
}

abstract class Patron {
    private final String patronId;
    private final String name;
    private double outstandingFine;
    private boolean suspended;

    public Patron(String patronId, String name) {
        this.patronId = patronId;
        this.name = name;
    }

    public String getPatronId() { return patronId; }
    public String getName() { return name; }
    public abstract int getItemLimit();
    public abstract int getLoanPeriodDays();

    public double getFineMultiplier() { return 1.0; }
    public boolean isFineExempt() { return false; }
    public boolean canBorrow(LibraryMaterial material) {
        return material != null;
    }

    public double getOutstandingFine() { return outstandingFine; }
    public boolean isSuspended() { return suspended; }

    public void addFine(double amount) {
        outstandingFine += Math.max(0, amount);
    }

    public void payFine(double amount) {
        outstandingFine = Math.max(0, outstandingFine - Math.max(0, amount));
    }

    public void setSuspended(boolean suspended) {
        this.suspended = suspended;
    }
}

class StudentPatron extends Patron {
    public StudentPatron(String id, String name) { super(id, name); }
    public int getItemLimit() { return 10; }
    public int getLoanPeriodDays() { return 21; }
}

class FacultyPatron extends Patron {
    public FacultyPatron(String id, String name) { super(id, name); }
    public int getItemLimit() { return 20; }
    public int getLoanPeriodDays() { return 42; }
    @Override public double getFineMultiplier() { return 0.5; }
}

class SeniorCitizenPatron extends Patron {
    public SeniorCitizenPatron(String id, String name) { super(id, name); }
    public int getItemLimit() { return 15; }
    public int getLoanPeriodDays() { return 21; }
    @Override public double getFineMultiplier() { return 0.5; }
}

class ChildPatron extends Patron {
    public ChildPatron(String id, String name) { super(id, name); }
    public int getItemLimit() { return 5; }
    public int getLoanPeriodDays() { return 14; }
    @Override public boolean isFineExempt() { return true; }
    @Override public boolean canBorrow(LibraryMaterial material) {
        return material != null && material.isChildrenMaterial();
    }
}

class Loan {
    private final Patron patron;
    private final LibraryMaterial material;
    private final LocalDate checkoutDate;
    private LocalDate dueDate;
    private LocalDate returnDate;

    public Loan(Patron patron, LibraryMaterial material, LocalDate checkoutDate) {
        this.patron = patron;
        this.material = material;
        this.checkoutDate = checkoutDate;
        this.dueDate = material.getDueDate();
    }

    public Patron getPatron() { return patron; }
    public LibraryMaterial getMaterial() { return material; }
    public LocalDate getCheckoutDate() { return checkoutDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public boolean isActive() { return returnDate == null; }

    public double calculateFine(LocalDate date) {
        long days = Math.max(0, ChronoUnit.DAYS.between(dueDate, date));
        return material.fineFor(patron, days);
    }

    public void renewDueDate() {
        dueDate = material.getDueDate();
    }

    public void markReturned(LocalDate date) { returnDate = date; }
}

class Reservation {
    private final Patron patron;
    private final String barcode;
    private final LocalDate requestDate;
    private LocalDate pickupDeadline;
    private boolean ready;

    public Reservation(Patron patron, String barcode, LocalDate date) {
        this.patron = patron;
        this.barcode = barcode;
        this.requestDate = date;
    }

    public Patron getPatron() { return patron; }
    public String getBarcode() { return barcode; }
    public LocalDate getRequestDate() { return requestDate; }
    public LocalDate getPickupDeadline() { return pickupDeadline; }
    public boolean isReady() { return ready; }

    public void markReady(LocalDate date) {
        ready = true;
        pickupDeadline = date.plusDays(2); // 48-hour pickup window
    }
}

class InterlibraryLoan {
    private final String patronId;
    private final String partnerLibrary;
    private final String requestedTitle;
    private final LocalDate requestDate;
    private final LocalDate dueDate;
    private final double handlingFee;

    public InterlibraryLoan(String patronId, String partnerLibrary, String title,
                            LocalDate date, double handlingFee) {
        this.patronId = patronId;
        this.partnerLibrary = partnerLibrary;
        this.requestedTitle = title;
        this.requestDate = date;
        this.dueDate = date.plusWeeks(6);
        this.handlingFee = handlingFee;
    }

    public LocalDate getDueDate() { return dueDate; }
    public double getHandlingFee() { return handlingFee; }
}

class FinePayment {
    private final String patronId;
    private final double amount;
    private final LocalDate paymentDate;

    public FinePayment(String patronId, double amount, LocalDate date) {
        this.patronId = patronId;
        this.amount = amount;
        this.paymentDate = date;
    }
}

class SearchCriteria {
    final String title, author, type, language, genre;
    final Integer fromYear, toYear;
    final Boolean available;

    public SearchCriteria(String title, String author, String type,
                          Integer fromYear, Integer toYear, String genre,
                          Boolean available) {
        this(title, author, type, null, genre, fromYear, toYear, available);
    }

    public SearchCriteria(String title, String author, String type,
                          String language, String genre, Integer fromYear,
                          Integer toYear, Boolean available) {
        this.title = title;
        this.author = author;
        this.type = type;
        this.language = language;
        this.genre = genre;
        this.fromYear = fromYear;
        this.toYear = toYear;
        this.available = available;
    }
}

class Library implements Searchable, Reportable {
    private final Map<String, LibraryMaterial> catalog = new LinkedHashMap<>();
    private final Map<String, Patron> patrons = new LinkedHashMap<>();
    private final List<Loan> loans = new ArrayList<>();
    private final Map<String, Queue<Reservation>> reservationQueues = new HashMap<>();
    private final List<InterlibraryLoan> interlibraryLoans = new ArrayList<>();
    private final List<FinePayment> payments = new ArrayList<>();
    private static final double ACCOUNT_FINE_LIMIT = 50.00;

    public void addMaterial(LibraryMaterial material) {
        if (catalog.containsKey(material.getBarcode()))
            throw new IllegalArgumentException("Duplicate barcode.");
        catalog.put(material.getBarcode(), material);
    }

    public void addPatron(Patron patron) {
        patrons.put(patron.getPatronId(), patron);
    }

    public boolean checkOut(String patronId, String barcode, LocalDate date) {
        Patron patron = patrons.get(patronId);
        LibraryMaterial material = catalog.get(barcode);
        if (patron == null || material == null) {
            System.out.println("Checkout failed: patron or material not found.");
            return false;
        }
        if (patron.isSuspended() || patron.getOutstandingFine() >= ACCOUNT_FINE_LIMIT) {
            System.out.println("Checkout denied: account has excessive fines or is suspended.");
            return false;
        }
        if (activeLoanCount(patronId) >= patron.getItemLimit()) {
            System.out.println("Checkout denied: borrowing limit reached.");
            return false;
        }
        if (!patron.canBorrow(material)) {
            System.out.println("Checkout denied: this patron cannot borrow this material type.");
            return false;
        }
        if (!material.isAvailable()) {
            System.out.println("Checkout denied: item is not available.");
            return false;
        }

        Queue<Reservation> queue = reservationQueues.get(barcode);
        if (queue != null && !queue.isEmpty()
                && !queue.peek().getPatron().getPatronId().equals(patronId)) {
            System.out.println("Checkout denied: item is reserved for another patron.");
            return false;
        }
        if (!material.checkOut(patron, date)) return false;
        loans.add(new Loan(patron, material, date));
        if (queue != null && !queue.isEmpty()
                && queue.peek().getPatron().getPatronId().equals(patronId)) {
            queue.poll();
        }
        System.out.println(patron.getName() + " checked out " + material.getTitle()
                + ". Due date: " + material.getDueDate());
        return true;
    }

    public double checkIn(String patronId, String barcode, LocalDate date,
                          boolean damaged) {
        Loan loan = findActiveLoanForPatron(patronId, barcode);
        if (loan == null) {
            System.out.println("Return failed: no active loan found.");
            return 0;
        }
        LibraryMaterial material = loan.getMaterial();
        double fine = loan.calculateFine(date);
        material.checkIn(date);
        loan.markReturned(date);
        loan.getPatron().addFine(fine);
        System.out.printf(Locale.US, "Returned %s. Fine: %.2f%n",
                material.getTitle(), fine);
        if (damaged) System.out.println("Item flagged for repair workflow.");
        notifyNextReservation(barcode, date);
        return fine;
    }

    public boolean renew(String patronId, String barcode, LocalDate date) {
        Loan loan = findActiveLoanForPatron(patronId, barcode);
        if (loan == null) return false;
        Queue<Reservation> queue = reservationQueues.get(barcode);
        boolean hasReservation = queue != null && !queue.isEmpty();
        boolean success = loan.getMaterial().renew(date, hasReservation);
        if (success) {
            loan.renewDueDate();
            System.out.println("Renewal successful. New due date: "
                    + loan.getMaterial().getDueDate());
        } else {
            System.out.println("Renewal not allowed (overdue or item has a hold).");
        }
        return success;
    }

    public void placeReservation(String patronId, String barcode, LocalDate date) {
        Patron patron = patrons.get(patronId);
        LibraryMaterial material = catalog.get(barcode);
        if (patron == null || material == null) {
            System.out.println("Reservation failed: patron or item not found.");
            return;
        }
        Queue<Reservation> queue = reservationQueues.computeIfAbsent(
                barcode, key -> new LinkedList<>());
        for (Reservation existing : queue) {
            if (existing.getPatron().getPatronId().equals(patronId)) {
                System.out.println("This patron already has a reservation.");
                return;
            }
        }
        if (material.isAvailable() && queue.isEmpty()) {
            Reservation reservation = new Reservation(patron, barcode, date);
            reservation.markReady(date);
            queue.add(reservation);
            System.out.println("Item is available; reservation ready for pickup until "
                    + reservation.getPickupDeadline());
        } else {
            queue.add(new Reservation(patron, barcode, date));
            System.out.println("Reservation placed in queue.");
        }
    }

    private void notifyNextReservation(String barcode, LocalDate date) {
        Queue<Reservation> queue = reservationQueues.get(barcode);
        if (queue == null || queue.isEmpty()) return;
        Reservation next = queue.peek();
        next.markReady(date);
        System.out.println("Notification: " + next.getPatron().getName()
                + ", your reserved item is ready. Collect within 48 hours (by "
                + next.getPickupDeadline() + ").");
    }

    public void expireReservations(LocalDate date) {
        for (Map.Entry<String, Queue<Reservation>> entry
                : reservationQueues.entrySet()) {
            String barcode = entry.getKey();
            Queue<Reservation> queue = entry.getValue();
            boolean removedExpiredReservation = false;

            while (!queue.isEmpty() && queue.peek().isReady()
                    && date.isAfter(queue.peek().getPickupDeadline())) {
                System.out.println("Pickup window expired for "
                        + queue.peek().getPatron().getName());
                queue.poll();
                removedExpiredReservation = true;
            }

            // When the first hold expires, the next person in line gets 48 hours.
            LibraryMaterial item = catalog.get(barcode);
            if (removedExpiredReservation && item != null && item.isAvailable()
                    && !queue.isEmpty() && !queue.peek().isReady()) {
                Reservation next = queue.peek();
                next.markReady(date);
                System.out.println("Notification: " + next.getPatron().getName()
                        + ", the reserved item is now available. Collect by "
                        + next.getPickupDeadline() + ".");
            }
        }
    }

    public InterlibraryLoan requestInterlibraryLoan(String patronId,
            String partnerLibrary, String title, LocalDate date, double fee) {
        if (!patrons.containsKey(patronId))
            throw new IllegalArgumentException("Unknown patron.");
        InterlibraryLoan request = new InterlibraryLoan(
                patronId, partnerLibrary, title, date, fee);
        interlibraryLoans.add(request);
        System.out.println("Interlibrary loan request recorded for " + title
                + " from " + partnerLibrary + ".");
        return request;
    }

    public void payFine(String patronId, double amount) {
        Patron patron = patrons.get(patronId);
        if (patron == null || amount <= 0) return;
        double payment = Math.min(amount, patron.getOutstandingFine());
        patron.payFine(payment);
        payments.add(new FinePayment(patronId, payment, LocalDate.now()));
        System.out.printf(Locale.US, "Payment recorded: %.2f%n", payment);
    }

    public boolean hasOutstandingFine(String patronId) {
        Patron patron = patrons.get(patronId);
        return patron != null && patron.getOutstandingFine() > 0;
    }

    public Loan findActiveLoan(String barcode) {
        for (int i = loans.size() - 1; i >= 0; i--) {
            Loan loan = loans.get(i);
            if (loan.isActive() && loan.getMaterial().getBarcode().equals(barcode))
                return loan;
        }
        return null;
    }

    private Loan findActiveLoanForPatron(String patronId, String barcode) {
        for (int i = loans.size() - 1; i >= 0; i--) {
            Loan loan = loans.get(i);
            if (loan.isActive()
                    && loan.getPatron().getPatronId().equals(patronId)
                    && loan.getMaterial().getBarcode().equals(barcode))
                return loan;
        }
        return null;
    }

    private int activeLoanCount(String patronId) {
        int count = 0;
        for (Loan loan : loans) {
            if (loan.isActive()
                    && loan.getPatron().getPatronId().equals(patronId)) count++;
        }
        return count;
    }

    public int getReservationCount(String barcode) {
        Queue<Reservation> queue = reservationQueues.get(barcode);
        return queue == null ? 0 : queue.size();
    }

    @Override
    public List<LibraryMaterial> searchByTitle(String title) {
        List<LibraryMaterial> result = new ArrayList<>();
        for (LibraryMaterial material : catalog.values()) {
            if (material.getTitle().toLowerCase().contains(title.toLowerCase()))
                result.add(material);
        }
        return result;
    }

    public List<LibraryMaterial> searchByISBN(String isbn) {
        List<LibraryMaterial> result = new ArrayList<>();
        for (LibraryMaterial material : catalog.values()) {
            if (material instanceof Book
                    && ((Book) material).getIsbn().equalsIgnoreCase(isbn)) {
                result.add(material);
            }
        }
        return result;
    }

    @Override
    public List<LibraryMaterial> searchByAuthor(String author) {
        List<LibraryMaterial> result = new ArrayList<>();
        for (LibraryMaterial material : catalog.values()) {
            if (material.getAuthor().toLowerCase().contains(author.toLowerCase()))
                result.add(material);
        }
        return result;
    }

    @Override
    public List<LibraryMaterial> filterByAvailability(boolean available) {
        List<LibraryMaterial> result = new ArrayList<>();
        for (LibraryMaterial material : catalog.values()) {
            if (material.isAvailable() == available) result.add(material);
        }
        return result;
    }

    public List<LibraryMaterial> search(SearchCriteria criteria) {
        List<LibraryMaterial> result = new ArrayList<>();
        for (LibraryMaterial item : catalog.values()) {
            if (criteria.title != null && !item.getTitle().toLowerCase()
                    .contains(criteria.title.toLowerCase())) continue;
            if (criteria.author != null && !item.getAuthor().toLowerCase()
                    .contains(criteria.author.toLowerCase())) continue;
            if (criteria.type != null && !item.getType().equalsIgnoreCase(criteria.type))
                continue;
            if (criteria.language != null && !item.getLanguage().equalsIgnoreCase(criteria.language))
                continue;
            if (criteria.genre != null && !item.getCategory().equalsIgnoreCase(criteria.genre))
                continue;
            if (criteria.fromYear != null && item.getPublicationYear() < criteria.fromYear)
                continue;
            if (criteria.toYear != null && item.getPublicationYear() > criteria.toYear)
                continue;
            if (criteria.available != null && item.isAvailable() != criteria.available)
                continue;
            result.add(item);
        }
        return result;
    }

    @Override
    public void generateOverdueReport(LocalDate date) {
        System.out.println("Overdue items:");
        int count = 0;
        for (Loan loan : loans) {
            if (loan.isActive() && loan.getMaterial().isOverdue(date)) {
                long days = ChronoUnit.DAYS.between(loan.getDueDate(), date);
                System.out.println("- " + loan.getMaterial().getTitle()
                        + " | Patron: " + loan.getPatron().getName()
                        + " | Days late: " + days);
                count++;
            }
        }
        System.out.println("Total overdue items: " + count);
    }

    public void processNotifications(LocalDate date) {
        for (Loan loan : loans) {
            if (!loan.isActive()) continue;
            long daysUntilDue = ChronoUnit.DAYS.between(date, loan.getDueDate());
            long daysLate = ChronoUnit.DAYS.between(loan.getDueDate(), date);
            if (daysUntilDue == 3) {
                System.out.println("Reminder: " + loan.getPatron().getName()
                        + ", item is due in 3 days.");
            }
            if (daysLate == 1) {
                System.out.println("First overdue notice sent to "
                        + loan.getPatron().getName());
            }
            if (daysLate >= 14) {
                loan.getPatron().setSuspended(true);
                if (daysLate == 14)
                    System.out.println("Account suspended: "
                            + loan.getPatron().getName());
            }
            if (daysLate >= 30 && daysLate == 30) {
                System.out.println("Collections referral: "
                        + loan.getMaterial().getTitle());
            }
        }
        expireReservations(date);
    }

    @Override
    public void generatePopularItemsReport() {
        System.out.println("Popular items (highest checkout count first):");
        List<LibraryMaterial> items = new ArrayList<>(catalog.values());
        items.sort((a, b) -> Integer.compare(b.getBorrowCount(), a.getBorrowCount()));
        for (LibraryMaterial item : items) {
            System.out.println("- " + item.getTitle()
                    + " | Checkouts: " + item.getBorrowCount());
        }
    }

    @Override
    public void generateUsageStatistics() {
        System.out.println("Catalog materials: " + catalog.size());
        System.out.println("Patron records: " + patrons.size());
        System.out.println("Loan transactions: " + loans.size());
        System.out.println("Reservation queues: " + reservationQueues.size());
        System.out.println("Interlibrary loan requests: " + interlibraryLoans.size());
        System.out.println("Fine payment records: " + payments.size());
    }
}
