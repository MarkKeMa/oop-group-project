import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class TextFileStore implements BookmarkStore {
    private String filePath;

    public TextFileStore(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public List<Bookmark> loadBookmarks() {
        List<Bookmark> list = new ArrayList<Bookmark>();
        File file = new File(filePath);
        if (!file.exists()) {
            return list;
        }
        try {
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("B|")) {
                    String[] p = line.split("\\|", -1);
                    if (p.length == 9) {
                        list.add(new Bookmark(
                                Integer.parseInt(p[1]),
                                unescape(p[2]),
                                unescape(p[3]),
                                unescape(p[4]),
                                unescape(p[5]),
                                unescape(p[6]),
                                unescape(p[7]),
                                Long.parseLong(p[8])
                        ));
                    }
                }
            }
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<BookmarkCollection> loadCollections() {
        List<BookmarkCollection> list = new ArrayList<BookmarkCollection>();
        File file = new File(filePath);
        if (!file.exists()) {
            return list;
        }
        try {
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("C|")) {
                    String[] p = line.split("\\|", -1);
                    if (p.length == 3) {
                        BookmarkCollection col = new BookmarkCollection(unescape(p[1]));
                        if (!p[2].trim().isEmpty()) {
                            for (String token : p[2].split(",")) {
                                col.addBookmarkId(Integer.parseInt(token.trim()));
                            }
                        }
                        list.add(col);
                    }
                }
            }
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public void saveAll(List<Bookmark> bookmarks, List<BookmarkCollection> collections) {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(filePath));
            for (Bookmark b : bookmarks) {
                writer.write("B|" + b.getId()
                        + "|" + escape(b.getName())
                        + "|" + escape(b.getCategory())
                        + "|" + escape(b.getUrl())
                        + "|" + escape(b.getNotes())
                        + "|" + escape(b.getUsername())
                        + "|" + escape(b.getPassword())
                        + "|" + b.getLastModified());
                writer.newLine();
            }
            for (BookmarkCollection col : collections) {
                List<Integer> ids = col.getBookmarkIds();
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < ids.size(); i++) {
                    if (i > 0) {
                        sb.append(",");
                    }
                    sb.append(ids.get(i));
                }
                writer.write("C|" + escape(col.getName()) + "|" + sb.toString());
                writer.newLine();
            }
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String escape(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\') {
                sb.append("\\\\");
            } else if (c == '|') {
                sb.append("\\p");
            } else if (c == '\n') {
                sb.append("\\n");
            } else if (c != '\r') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private String unescape(String text) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\' && i + 1 < text.length()) {
                char next = text.charAt(i + 1);
                if (next == 'n') {
                    sb.append('\n');
                    i++;
                } else if (next == 'p') {
                    sb.append('|');
                    i++;
                } else if (next == '\\') {
                    sb.append('\\');
                    i++;
                } else {
                    sb.append(c);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
