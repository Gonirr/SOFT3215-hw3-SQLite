package business;

import dataaccess.LibraryRepository;
import dataaccess.LibraryRepository.Book;
import java.util.List;
import java.util.Locale;

public final class LibraryService {
    public enum SearchBy { TITLE, AUTHOR, ISBN }
    public record BookInfo(String isbn, String title, String author) {}
    public record LoanInfo(BookInfo book, String memberId, String name) {}

    private static final int LOAN_LIMIT = 5;
    private final LibraryRepository repo = new LibraryRepository();

    private static String required(String value, String label) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(label + " is required.");
        return value.strip();
    }

    private static BookInfo info(Book b) {
        return new BookInfo(b.isbn(), b.title(), b.author());
    }

    public void addBook(String isbn, String title, String author) {
        isbn = required(isbn, "ISBN");
        if (repo.book(isbn) != null) throw new IllegalArgumentException("ISBN already exists.");
        repo.saveBook(new Book(isbn, required(title, "Title"), required(author, "Author")));
    }

    private String existingBook(String isbn) {
        isbn = required(isbn, "ISBN");
        if (repo.book(isbn) == null) throw new IllegalArgumentException("Unknown ISBN.");
        return isbn;
    }

    public void removeBook(String isbn) {
        isbn = existingBook(isbn);
        if (repo.loan(isbn) != null) throw new IllegalArgumentException("Return this book before removing it.");
        repo.deleteBook(isbn);
    }

    public List<BookInfo> search(SearchBy field, String query) {
        String term = required(query, "Search term");
        String lower = term.toLowerCase(Locale.ROOT);
        return repo.books().stream().filter(book -> switch (field) {
            case ISBN -> book.isbn().equals(term);
            case TITLE -> book.title().toLowerCase(Locale.ROOT).contains(lower);
            case AUTHOR -> book.author().toLowerCase(Locale.ROOT).contains(lower);
        }).map(LibraryService::info).toList();
    }

    public void register(String id, String name) {
        id = required(id, "Member ID");
        if (repo.memberName(id) != null) throw new IllegalArgumentException("Member ID already exists.");
        repo.saveMember(id, required(name, "Name"));
    }

    private String existingMember(String id) {
        id = required(id, "Member ID");
        if (repo.memberName(id) == null) throw new IllegalArgumentException("Unknown member.");
        return id;
    }

    public void borrow(String id, String isbn) {
        String member = existingMember(id);
        isbn = existingBook(isbn);
        if (repo.loan(isbn) != null) throw new IllegalArgumentException("Book is already borrowed.");
        long count = repo.loans().stream().filter(loan -> loan.memberId().equals(member)).count();
        if (count >= LOAN_LIMIT) throw new IllegalArgumentException("Five-book limit reached.");
        repo.saveLoan(isbn, member);
    }

    public void returnBook(String id, String isbn) {
        id = existingMember(id);
        isbn = existingBook(isbn);
        var loan = repo.loan(isbn);
        if (loan == null || !loan.memberId().equals(id))
            throw new IllegalArgumentException("This member has no loan for that book.");
        repo.deleteLoan(isbn);
    }

    public List<LoanInfo> borrowedBooks() {
        return repo.loans().stream().map(loan -> new LoanInfo(info(repo.book(loan.isbn())),
                loan.memberId(), repo.memberName(loan.memberId()))).toList();
    }
}
