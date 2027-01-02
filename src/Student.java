// Keeps a student record without a login.
public final class Student {
    private String studentId;
    private String name;
    private String course;
    private String yearLevel;
    private final Librarian registeredBy;

    // Initializes Student.
    public Student(String studentId, String name, String course, String yearLevel, Librarian registeredBy) {
        if (registeredBy == null) throw new IllegalArgumentException("A librarian must register the student.");
        this.registeredBy = registeredBy;
        this.studentId = studentId;
        update(name, course, yearLevel);
    }

    // Validates and replaces student details.
    public void update(String name, String course, String yearLevel) {
        LibraryData.require(name, "Name");
        LibraryData.require(course, "Course");
        int year = LibraryData.number(yearLevel, "Year level");
        this.name = name.trim();
        this.course = course.trim();
        this.yearLevel = String.valueOf(year);
    }

    // Returns the student id.
    public String getStudentId() { return studentId; }

    // Returns the student's name.
    public String getName() { return name; }

    // Returns the student's course.
    public String getCourse() { return course; }

    // Returns the student's year level.
    public String getYearLevel() { return yearLevel; }

    public Librarian getRegisteredBy() { return registeredBy; }

    // Shows identifying details.
    public String displayInfo() {
        return name + " (" + studentId + ") - " + course + " " + yearLevel;
    }
}
