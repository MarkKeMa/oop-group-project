import java.text.SimpleDateFormat;
import java.util.Date;

public class Bookmark {
    private int id;
    private String name;
    private String category;
    private String url;
    private String notes;
    private String username;
    private String password;
    private long lastModified;

    public Bookmark(int id, String name, String category, String url,
                    String notes, String username, String password, long lastModified) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.url = url;
        this.notes = notes;
        this.username = username;
        this.password = password;
        this.lastModified = lastModified;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getUrl() {
        return url;
    }

    public String getNotes() {
        return notes;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public long getLastModified() {
        return lastModified;
    }

    public String getFormattedTime() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(lastModified));
    }

    public void update(String name, String category, String url, String notes,
                       String username, String password, long lastModified) {
        this.name = name;
        this.category = category;
        this.url = url;
        this.notes = notes;
        this.username = username;
        this.password = password;
        this.lastModified = lastModified;
    }

    @Override
    public String toString() {
        return name + " [" + category + "]";
    }
}
