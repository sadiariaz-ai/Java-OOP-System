import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 * Q1: University Course Management System
 * Demonstrates inheritance, runtime polymorphism, composition,
 * aggregation, and the Enrollment relationship.
 */
public class UniversityCourseManagementSystem {
    public static void main(String[] args) {
        System.out.println("========== QUESTION 1: UNIVERSITY COURSE MANAGEMENT ==========");

        // Materials are shared with modules through aggregation.
        Material book = new Textbook("Data Structures Textbook",
                "Mark Allen Weiss", "ISBN-DS-101");
        Material video = new VideoLecture("Algorithm Analysis Video",
                "https://university.example/algorithms", 45);
        Material assignment = new Assignment("Big-O Analysis Assignment",
                LocalDate.now().plusDays(7), 20);
        Material extraBook = new Textbook("Introduction to Algorithms",
                "Cormen et al.", "ISBN-ALG-202");

        Module algorithms = new Module("Algorithms");
        algorithms.addMaterial(book);
        algorithms.addMaterial(video);

        Module complexity = new Module("Complexity Analysis");
        complexity.addMaterial(assignment);
        complexity.addMaterial(extraBook);

        Module dataStructures = new Module("Data Structures");
        dataStructures.addMaterial(new VideoLecture(
                "Trees and Graphs Lecture",
                "https://university.example/trees", 35));

        Course course = new Course("CS201", "Data Structures",
                algorithms, complexity, dataStructures);

        Student graduate = new GraduateStudent(
                "S101", "Ayesha", 85, true);
        Student exchange = new ExchangeStudent(
                "S102", "Daniel", 78, true);
        Student undergraduate = new UndergraduateStudent(
                "S103", "Ali", 82);

        // Enrollment connects each student and course in both directions.
        Enrollment e1 = new Enrollment(graduate, course, LocalDate.now(), 85, 90);
        Enrollment e2 = new Enrollment(exchange, course, LocalDate.now(), 78, 88);
        Enrollment e3 = new Enrollment(undergraduate, course, LocalDate.now(), 82, 75);

        System.out.println("\n--- Course and enrolled students ---");
        course.displayEnrolledStudents();

        System.out.println("\n--- Polymorphic grade calculation ---");
        for (Enrollment enrollment : course.getEnrollments()) {
            System.out.println(enrollment.getStudent().getName()
                    + " (" + enrollment.getStudent().getClass().getSimpleName()
                    + ") final grade: "
                    + enrollment.calculateFinalGrade());
        }

        System.out.println("\n--- Student's course list (reverse navigation) ---");
        graduate.displayCourses();

        System.out.println("\n--- Modules and materials (polymorphism) ---");
        course.displayCourseContent();

        System.out.println("\n--- Participation records ---");
        for (Enrollment enrollment : course.getEnrollments()) {
            System.out.println(enrollment.getStudent().getName()
                    + ": " + enrollment.getParticipation() + "% participation");
        }

        System.out.println("\n--- Composition / cascade deletion test ---");
        System.out.println("Modules before deleting course: "
                + course.getModules().size());
        course.deleteCourse();
        System.out.println("Course deleted: " + course.isDeleted());
        System.out.println("Modules remaining after deletion: "
                + course.getModules().size());
        System.out.println("Materials in first module after deletion: "
                + algorithms.getMaterials().size());

        System.out.println("\nQ1 demonstration completed.");
    }
}

abstract class Student {
    private final String studentId;
    private final String name;
    private final double marks;

    public Student(String studentId, String name, double marks) {
        if (studentId == null || studentId.trim().isEmpty()
                || name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID and name are required.");
        }
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }
        this.studentId = studentId;
        this.name = name;
        this.marks = marks;
    }

    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public double getMarks() { return marks; }

    public abstract String calculateGrade();

    public void displayCourses() {
        System.out.println(name + " is enrolled in:");
        if (enrollments.isEmpty()) {
            System.out.println("No courses.");
            return;
        }
        for (Enrollment enrollment : enrollments) {
            System.out.println("- " + enrollment.getCourse().getCourseName());
        }
    }

    private final List<Enrollment> enrollments = new ArrayList<>();

    void addEnrollment(Enrollment enrollment) {
        if (!enrollments.contains(enrollment)) enrollments.add(enrollment);
    }

    void removeEnrollment(Enrollment enrollment) {
        enrollments.remove(enrollment);
    }
}

class UndergraduateStudent extends Student {
    public UndergraduateStudent(String id, String name, double marks) {
        super(id, name, marks);
    }

    @Override
    public String calculateGrade() {
        return letterGrade(getMarks());
    }

    protected String letterGrade(double marks) {
        if (marks >= 85) return "A";
        if (marks >= 75) return "B";
        if (marks >= 65) return "C";
        if (marks >= 50) return "D";
        return "F";
    }
}

class GraduateStudent extends Student {
    private final boolean thesisDefensePassed;

    public GraduateStudent(String id, String name, double marks,
                           boolean thesisDefensePassed) {
        super(id, name, marks);
        this.thesisDefensePassed = thesisDefensePassed;
    }

    @Override
    public String calculateGrade() {
        if (!thesisDefensePassed) return "F (Thesis defense not passed)";
        return new UndergraduateStudent("temporary", "temporary", getMarks())
                .calculateGrade() + " (Thesis defense passed)";
    }
}

class ExchangeStudent extends Student {
    private final boolean coursePassed;

    public ExchangeStudent(String id, String name, double marks,
                           boolean coursePassed) {
        super(id, name, marks);
        this.coursePassed = coursePassed;
    }

    @Override
    public String calculateGrade() {
        return coursePassed ? "Pass" : "Fail";
    }
}

abstract class Material {
    private final String title;

    public Material(String title) {
        if (title == null || title.trim().isEmpty())
            throw new IllegalArgumentException("Material title is required.");
        this.title = title;
    }

    public String getTitle() { return title; }
    public abstract void displayContent();
}

class Textbook extends Material {
    private final String author;
    private final String isbn;

    public Textbook(String title, String author, String isbn) {
        super(title);
        this.author = author;
        this.isbn = isbn;
    }

    @Override
    public void displayContent() {
        System.out.println("Textbook: " + getTitle()
                + " | Author: " + author + " | ISBN: " + isbn);
    }
}

class VideoLecture extends Material {
    private final String videoLink;
    private final int durationMinutes;

    public VideoLecture(String title, String videoLink, int durationMinutes) {
        super(title);
        this.videoLink = videoLink;
        this.durationMinutes = durationMinutes;
    }

    @Override
    public void displayContent() {
        System.out.println("Video lecture: " + getTitle()
                + " | Link: " + videoLink
                + " | Duration: " + durationMinutes + " minutes");
    }
}

class Assignment extends Material {
    private final LocalDate deadline;
    private final int totalMarks;

    public Assignment(String title, LocalDate deadline, int totalMarks) {
        super(title);
        this.deadline = deadline;
        this.totalMarks = totalMarks;
    }

    @Override
    public void displayContent() {
        System.out.println("Assignment: " + getTitle()
                + " | Deadline: " + deadline
                + " | Total marks: " + totalMarks);
    }
}

class Module {
    private final String moduleName;
    private final List<Material> materials = new ArrayList<>();

    public Module(String moduleName) {
        this.moduleName = moduleName;
    }

    public String getModuleName() { return moduleName; }

    public void addMaterial(Material material) {
        if (material == null) throw new IllegalArgumentException("Material cannot be null.");
        materials.add(material);
    }

    public List<Material> getMaterials() {
        return Collections.unmodifiableList(materials);
    }

    public void displayMaterials() {
        System.out.println("Module: " + moduleName);
        for (Material material : materials) {
            material.displayContent();
        }
    }

    // Called by Course during cascade deletion (composition).
    void clearMaterials() {
        materials.clear();
    }
}

class Course {
    private final String courseCode;
    private final String courseName;
    private final List<Module> modules = new ArrayList<>();
    private final List<Enrollment> enrollments = new ArrayList<>();
    private boolean deleted;

    public Course(String courseCode, String courseName, Module... initialModules) {
        this.courseCode = courseCode;
        this.courseName = courseName;
        if (initialModules == null || initialModules.length < 3
                || initialModules.length > 5) {
            throw new IllegalArgumentException(
                    "A course must contain between 3 and 5 modules.");
        }
        for (Module module : initialModules) {
            if (module == null) throw new IllegalArgumentException("Module cannot be null.");
            modules.add(module);
        }
    }

    public String getCourseName() { return courseName; }
    public List<Module> getModules() {
        return Collections.unmodifiableList(modules);
    }
    public List<Enrollment> getEnrollments() {
        return Collections.unmodifiableList(enrollments);
    }

    void addEnrollment(Enrollment enrollment) {
        if (deleted) throw new IllegalStateException("Cannot enroll in a deleted course.");
        enrollments.add(enrollment);
    }

    void removeEnrollment(Enrollment enrollment) {
        enrollments.remove(enrollment);
    }

    public void displayEnrolledStudents() {
        System.out.println(courseName + " (" + courseCode + ")");
        for (Enrollment enrollment : enrollments) {
            System.out.println("- " + enrollment.getStudent().getName());
        }
    }

    public void displayCourseContent() {
        for (Module module : modules) module.displayMaterials();
    }

    public void deleteCourse() {
        if (deleted) return;
        for (Enrollment enrollment : new ArrayList<>(enrollments)) {
            enrollment.remove();
        }
        for (Module module : modules) module.clearMaterials();
        modules.clear();
        deleted = true;
    }

    public boolean isDeleted() { return deleted; }
}

class Enrollment {
    private final Student student;
    private final Course course;
    private final LocalDate enrollmentDate;
    private final double marks;
    private final double participation;

    public Enrollment(Student student, Course course, LocalDate enrollmentDate,
                      double marks, double participation) {
        if (student == null || course == null || enrollmentDate == null)
            throw new IllegalArgumentException("Student, course and date are required.");
        if (marks < 0 || marks > 100 || participation < 0 || participation > 100)
            throw new IllegalArgumentException("Marks and participation must be 0-100.");
        this.student = student;
        this.course = course;
        this.enrollmentDate = enrollmentDate;
        this.marks = marks;
        this.participation = participation;
        course.addEnrollment(this);
        student.addEnrollment(this);
    }

    public Student getStudent() { return student; }
    public Course getCourse() { return course; }
    public LocalDate getEnrollmentDate() { return enrollmentDate; }
    public double getParticipation() { return participation; }

    public String calculateFinalGrade() {
        // The student's own grading rule is selected at runtime.
        return student.calculateGrade() + " | Assessment marks: " + marks;
    }

    public void remove() {
        course.removeEnrollment(this);
        student.removeEnrollment(this);
    }
}
