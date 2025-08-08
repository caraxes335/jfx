package bookreview2;

import javafx.beans.property.*;

public class BookReview {
    private final IntegerProperty id;
    private final StringProperty title;
    private final StringProperty author;
    private final IntegerProperty rating;
    private final StringProperty review;

    public BookReview(int id, String title, String author, int rating, String review) {
        this.id = new SimpleIntegerProperty(id);
        this.title = new SimpleStringProperty(title);
        this.author = new SimpleStringProperty(author);
        this.rating = new SimpleIntegerProperty(rating);
        this.review = new SimpleStringProperty(review);
    }

    public int getId() { return id.get(); }
    public String getTitle() { return title.get(); }
    public String getAuthor() { return author.get(); }
    public int getRating() { return rating.get(); }
    public String getReview() { return review.get(); }

    public void setId(int id) { this.id.set(id); }
    public void setTitle(String title) { this.title.set(title); }
    public void setAuthor(String author) { this.author.set(author); }
    public void setRating(int rating) { this.rating.set(rating); }
    public void setReview(String review) { this.review.set(review); }
}