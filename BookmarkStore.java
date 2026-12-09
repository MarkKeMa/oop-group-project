import java.util.List;

public interface BookmarkStore {
    List<Bookmark> loadBookmarks();
    List<BookmarkCollection> loadCollections();
    void saveAll(List<Bookmark> bookmarks, List<BookmarkCollection> collections);
}
