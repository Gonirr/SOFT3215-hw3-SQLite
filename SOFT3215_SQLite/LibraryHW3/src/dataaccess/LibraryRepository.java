package dataaccess;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import storage.Database;

public final class LibraryRepository {
    public record Book(String isbn, String title, String author) {}
    public record Loan(String isbn, String memberId) {}

    private interface RowMapper<T> { T map(ResultSet rs) throws SQLException; }

    private static final RowMapper<Book> BOOK =
            rs -> new Book(rs.getString("isbn"), rs.getString("title"), rs.getString("author"));
    private static final RowMapper<Loan> LOAN =
            rs -> new Loan(rs.getString("isbn"), rs.getString("member_id"));

    private final Connection conn = Database.open("library.db");

    private void update(String sql, Object... args) {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
            ps.executeUpdate();
        } catch (SQLException e) { throw new IllegalStateException(e); }
    }

    private <T> List<T> query(String sql, RowMapper<T> mapper, Object... args) {
        List<T> out = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(mapper.map(rs));
            }
        } catch (SQLException e) { throw new IllegalStateException(e); }
        return out;
    }

    private static <T> T first(List<T> list) { return list.isEmpty() ? null : list.get(0); }

    public Book book(String isbn) {
        return first(query("SELECT * FROM books WHERE isbn = ?", BOOK, isbn));
    }
    public List<Book> books() { return query("SELECT * FROM books ORDER BY rowid", BOOK); }
    public void saveBook(Book b) {
        update("INSERT INTO books(isbn,title,author) VALUES(?,?,?) "
             + "ON CONFLICT(isbn) DO UPDATE SET title=excluded.title, author=excluded.author",
             b.isbn(), b.title(), b.author());
    }
    public void deleteBook(String isbn) { update("DELETE FROM books WHERE isbn = ?", isbn); }

    public String memberName(String id) {
        return first(query("SELECT name FROM members WHERE id = ?", rs -> rs.getString(1), id));
    }
    public void saveMember(String id, String name) {
        update("INSERT INTO members(id,name) VALUES(?,?) "
             + "ON CONFLICT(id) DO UPDATE SET name=excluded.name", id, name);
    }

    public Loan loan(String isbn) {
        return first(query("SELECT * FROM loans WHERE isbn = ?", LOAN, isbn));
    }
    public List<Loan> loans() { return query("SELECT * FROM loans ORDER BY rowid", LOAN); }
    public void saveLoan(String isbn, String id) {
        update("INSERT INTO loans(isbn,member_id) VALUES(?,?) "
             + "ON CONFLICT(isbn) DO UPDATE SET member_id=excluded.member_id", isbn, id);
    }
    public void deleteLoan(String isbn) { update("DELETE FROM loans WHERE isbn = ?", isbn); }
}