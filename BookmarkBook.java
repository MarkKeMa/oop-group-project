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

    public List<String> getCollectionNames() {
        List<String> names = new ArrayList<String>();
        for (BookmarkCollection col : collections) {
            names.add(col.getName());
        }
        return names;
    }

    public List<Bookmark> queryBookmarks(String collectionName, String search,
                                         String category, boolean recentFirst) {
        List<Bookmark> source = new ArrayList<Bookmark>();
        if (collectionName == null || collectionName.equals("All Bookmarks")) {
            source.addAll(bookmarks);
        } else {
            BookmarkCollection col = findCollection(collectionName);
            if (col != null) {
                for (Integer id : col.getBookmarkIds()) {
                    Bookmark b = getBookmarkById(id);
                    if (b != null) {
                        source.add(b);
                    }
                }
            }
        }

        String q = search == null ? "" : search.trim().toLowerCase();
        boolean useCat = category != null && !category.isEmpty() && !category.equals("All");
        List<Bookmark> result = new ArrayList<Bookmark>();
        for (Bookmark b : source) {
            boolean okName = q.isEmpty() || b.getName().toLowerCase().contains(q);
            boolean okCat = !useCat || b.getCategory().equals(category);
            if (okName && okCat) {
                result.add(b);
            }
        }

        if (recentFirst) {
            Collections.sort(result, new Comparator<Bookmark>() {
                @Override
                public int compare(Bookmark a, Bookmark b) {
                    return Long.compare(b.getLastModified(), a.getLastModified());
                }
            });
        }
        return result;
    }

    public boolean createCollection(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        String trimmed = name.trim();
        if (trimmed.equalsIgnoreCase("All Bookmarks")) {
            return false;
        }
        for (BookmarkCollection col : collections) {
            if (col.getName().equalsIgnoreCase(trimmed)) {
                return false;
            }
        }
        collections.add(new BookmarkCollection(trimmed));
        store.saveAll(bookmarks, collections);
        return true;
    }

    public boolean deleteCollection(String name) {
        BookmarkCollection col = findCollection(name);
        if (col == null) {
            return false;
        }
        collections.remove(col);
        store.saveAll(bookmarks, collections);
        return true;
    }

    public boolean addBookmarkToCollection(String collectionName, int bookmarkId) {
        BookmarkCollection col = findCollection(collectionName);
        if (col == null || getBookmarkById(bookmarkId) == null) {
            return false;
        }
        if (col.addBookmarkId(bookmarkId)) {
            store.saveAll(bookmarks, collections);
            return true;
        }
        return false;
    }

    public boolean removeBookmarkFromCollection(String collectionName, int bookmarkId) {
        BookmarkCollection col = findCollection(collectionName);
        if (col == null) {
            return false;
        }
        if (col.removeBookmarkId(bookmarkId)) {
            store.saveAll(bookmarks, collections);
            return true;
        }
        return false;
    }

    public BookmarkCollection findCollection(String name) {
        if (name == null) {
            return null;
        }
        for (BookmarkCollection col : collections) {
            if (col.getName().equals(name)) {
                return col;
            }
        }
        return null;
    }
}
