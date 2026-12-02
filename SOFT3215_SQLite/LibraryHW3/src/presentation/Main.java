package presentation;

import business.LibraryService;
import business.LibraryService.BookInfo;
import business.LibraryService.SearchBy;
import java.util.NoSuchElementException;
import java.util.Scanner;

public final class Main {
    private final Scanner input = new Scanner(System.in);
    private final LibraryService library = new LibraryService();

    public static void main(String[] args) { new Main().run(); }

    private String ask(String prompt) {
        System.out.print(prompt + "> ");
        System.out.flush();
        return input.nextLine().strip();
    }

    private String describe(BookInfo book) {
        return book.isbn() + " | " + book.title() + " | " + book.author();
    }

    private void search() {
        SearchBy field = switch (ask("Search by 1 Title, 2 Author, 3 ISBN")) {
            case "1" -> SearchBy.TITLE;
            case "2" -> SearchBy.AUTHOR;
            case "3" -> SearchBy.ISBN;
            default -> throw new IllegalArgumentException("Choose 1, 2 or 3.");
        };
        var books = library.search(field, ask("Search term"));
        if (books.isEmpty()) System.out.println("No matching books.");
        for (var book : books) System.out.println(describe(book));
    }

    private void run() {
        while (true) {
            System.out.println("\n1 Add book   2 Remove book   3 Search   4 Register member");
            System.out.println("5 Borrow     6 Return        7 List borrowed books   0 Exit");
            try {
                switch (ask("Choice")) {
                    case "0" -> { return; }
                    case "1" -> {
                        library.addBook(ask("ISBN"), ask("Title"), ask("Author"));
                        System.out.println("Book added.");
                    }
                    case "2" -> {
                        library.removeBook(ask("ISBN"));
                        System.out.println("Book removed.");
                    }
                    case "3" -> search();
                    case "4" -> {
                        library.register(ask("Member ID"), ask("Full name"));
                        System.out.println("Member registered.");
                    }
                    case "5" -> {
                        library.borrow(ask("Member ID"), ask("ISBN"));
                        System.out.println("Book borrowed.");
                    }
                    case "6" -> {
                        library.returnBook(ask("Member ID"), ask("ISBN"));
                        System.out.println("Book returned.");
                    }
                    case "7" -> {
                        var loans = library.borrowedBooks();
                        if (loans.isEmpty()) System.out.println("No borrowed books.");
                        for (var loan : loans) System.out.println(describe(loan.book())
                                + " | " + loan.memberId() + " | " + loan.name());
                    }
                    default -> System.out.println("Choose a menu number from 0 to 7.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (NoSuchElementException endOfInput) {
                return;
            }
        }
    }
}
