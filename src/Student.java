// Keeps a student record without a login.
public final class Student {
    private String studentId;
    private String name;
    private String course;
    private String yearLevel;

    // Initializes Student.
    public Student(String studentId, String name, String course, String yearLevel) {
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

    // Shows identifying details.
    public String displayInfo() {
        return name + " (" + studentId + ") - " + course + " " + yearLevel;
    }
}
