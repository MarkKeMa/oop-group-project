import java.util.ArrayList;
import java.util.List;

public class BookmarkCollection {
    private String name;
    private List<Integer> bookmarkIds;

    public BookmarkCollection(String name) {
        this.name = name;
        this.bookmarkIds = new ArrayList<Integer>();
    }

    public String getName() {
        return name;
    }

    public List<Integer> getBookmarkIds() {
        return new ArrayList<Integer>(bookmarkIds);
    }

    public boolean addBookmarkId(int id) {
        if (bookmarkIds.contains(id)) {
            return false;
        }
        bookmarkIds.add(id);
        return true;
    }

    public boolean removeBookmarkId(int id) {
        return bookmarkIds.remove(Integer.valueOf(id));
    }

    public boolean containsBookmarkId(int id) {
        return bookmarkIds.contains(id);
    }
}
