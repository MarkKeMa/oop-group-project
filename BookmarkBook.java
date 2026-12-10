import java.util.*;

public class BookmarkBook {
    private List<Bookmark> bookmarks;
    private List<BookmarkCollection> collections;
    private BookmarkStore store;
    private int nextId;

    public BookmarkBook(BookmarkStore store) {
        this.store = store;
        this.bookmarks = store.loadBookmarks();
        this.collections = store.loadCollections();
        int maxId = 0;
        for (Bookmark b : bookmarks) {
            if (b.getId() > maxId) {
                maxId = b.getId();
            }
        }
        this.nextId = maxId + 1;
    }

    public Bookmark addBookmark(String name, String category, String url,
                                String notes, String username, String password) {
        if (name == null || name.trim().isEmpty() || category == null || category.trim().isEmpty()) {
            return null;
        }
        Bookmark b = new Bookmark(
                nextId++,
                name.trim(),
                category.trim(),
                url == null ? "" : url.trim(),
                notes == null ? "" : notes,
                username == null ? "" : username.trim(),
                password == null ? "" : password,
                System.currentTimeMillis()
        );
        bookmarks.add(b);
        store.saveAll(bookmarks, collections);
        return b;
    }

    public boolean updateBookmark(int id, String name, String category, String url,
                                  String notes, String username, String password) {
        if (name == null || name.trim().isEmpty() || category == null || category.trim().isEmpty()) {
            return false;
        }
        Bookmark b = getBookmarkById(id);
        if (b == null) {
            return false;
        }
        b.update(
                name.trim(),
                category.trim(),
                url == null ? "" : url.trim(),
                notes == null ? "" : notes,
                username == null ? "" : username.trim(),
                password == null ? "" : password,
                System.currentTimeMillis()
        );
        store.saveAll(bookmarks, collections);
        return true;
    }

    public boolean deleteBookmark(int id) {
        Bookmark b = getBookmarkById(id);
        if (b == null) {
            return false;
        }
        for (BookmarkCollection col : collections) {
            col.removeBookmarkId(id);
        }
        bookmarks.remove(b);
        store.saveAll(bookmarks, collections);
        return true;
    }

    public Bookmark getBookmarkById(int id) {
        for (Bookmark b : bookmarks) {
            if (b.getId() == id) {
                return b;
            }
        }
        return null;
    }

    public List<Bookmark> getAllBookmarks() {
        return new ArrayList<Bookmark>(bookmarks);
    }

    public List<String> getCategories() {
        List<String> cats = new ArrayList<String>();
        for (Bookmark b : bookmarks) {
            if (!cats.contains(b.getCategory())) {
                cats.add(b.getCategory());
            }
        }
        Collections.sort(cats, String.CASE_INSENSITIVE_ORDER);
        return cats;
    }
}
