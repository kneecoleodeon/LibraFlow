// Represents one catalog entry and its availability.
public class Book {
    private String isbn;
    private String title;
    private String author;
    private boolean available;

    // Initializes Book.
    public Book(String isbn, String title, String author) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.available = true;
    }

    // Returns the isbn.
    public String getIsbn() { return isbn; }

    // Returns the title.
    public String getTitle() { return title; }

    // Returns the author.
    public String getAuthor() { return author; }

    // Checks whether the book can be issued.
    public boolean isAvailable() { return available; }

    // Changes whether this book can be issued.
    public void setAvailable(boolean available) { this.available = available; }

    // Returns the status.
    public String getStatus() {
        return available ? "Available" : "Book is not available";
    }

    // Edits the title or both title and author.
    public void updateDetails(String title) {
        LibraryData.require(title, "Title");
        this.title = title.trim();
    }

    // Edits the title or both title and author.
    public void updateDetails(String title, String author) {
        LibraryData.require(author, "Author");
        updateDetails(title);
        this.author = author.trim();
    }

    // Formats the details for display.
    @Override
    public String toString() {
        return isbn + " - " + title + " by " + author + " - " + getStatus();
    }
}
