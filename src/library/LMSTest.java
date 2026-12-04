/*
 * Test Harness Developed with Assistance from ChatGPT (OpenAI).
 * Test case design, implementation, and integration were assisted by ChatGPT
 * to provide automated testing of the Library Management System's core
 * functionality while preserving the existing project architecture.
 */
package library;

import library.datastructures.DynamicArray;
import library.exceptions.BorrowLimitExceededException;
import library.models.Book;
import library.models.Member;
import library.models.Reservation;
import library.models.Transaction;
import library.services.BookService;
import library.services.BorrowService;
import library.services.HistoryService;
import library.services.MemberService;
import library.services.ReservationService;
import library.services.TransactionService;
import library.services.UndoService;
import java.time.LocalDate;

/**
 * Standalone test harness for the Library Management System.
 *
 * Compile with the normal project sources and this file:
 * javac -d out src/library/datastructures/*.java src/library/models/*.java src/library/services/*.java src/library/utilities/*.java src/library/interfaces/*.java src/library/exceptions/*.java src/library/ui/*.java src/library/Main.java src/library/LMSTest.java
 *
 * Run:
 * java -cp out library.LMSTest
 *
 * Tests use fresh in-memory services and do not change the application's data files.
 */
public class LMSTest{
    private static int passed;
    private static int failed;

    private interface TestAction{
        void run() throws Exception;
    }

    private static class TestEnvironment{
        HistoryService historyService = new HistoryService();
        BookService bookService = new BookService(historyService);
        MemberService memberService = new MemberService(historyService);
        ReservationService reservationService = new ReservationService(historyService);
        TransactionService transactionService = new TransactionService();
        BorrowService borrowService = new BorrowService(
            bookService,memberService,transactionService,reservationService,100.0,historyService
        );
    }

    public static void main(String[] args){
        System.out.println("========== LMS TEST RESULTS ==========");

        runTest("Add and search book",() -> {
            TestEnvironment env = new TestEnvironment();
            Book book = new Book("ISBN-101","Data Structures","Mark Allen","Tech Press","Education",2022,3);
            env.bookService.addBook(book);
            check(env.bookService.searchByISBN("ISBN-101")==book,"Book search returned the wrong result");
            check(env.bookService.getBookCount()==1,"Book count should be one");
        });

        runTest("Reject duplicate ISBN",() -> {
            TestEnvironment env = new TestEnvironment();
            env.bookService.addBook(new Book("ISBN-102","Algorithms","A. Author","Tech Press","Education",2021,2));
            expectThrows(IllegalArgumentException.class,() ->
                env.bookService.addBook(new Book("ISBN-102","Another Book","B. Author","Press","Education",2020,1))
            );
            check(env.bookService.getBookCount()==1,"Duplicate book was added");
        });

        runTest("Register and search member",() -> {
            TestEnvironment env = new TestEnvironment();
            Member member = new Member("MEM-101","Test Member","test@example.com","03000000000");
            env.memberService.registerMember(member);
            check(env.memberService.searchById("MEM-101")==member,"Member search returned the wrong result");
            check(env.memberService.getMemberCount()==1,"Member count should be one");
        });

        runTest("Sort books by title",() -> {
            TestEnvironment env = new TestEnvironment();
            env.bookService.addBook(new Book("ISBN-103","Zebra","Author A","Press","General",2020,1));
            env.bookService.addBook(new Book("ISBN-104","Algorithms","Author B","Press","General",2021,1));
            DynamicArray<Book> sorted = env.bookService.sortByTitle();
            check(sorted.get(0).getTitle().equals("Algorithms"),"Books are not sorted alphabetically");
            check(env.bookService.getAllBooks().get(0).getTitle().equals("Zebra"),"Sorting changed the original catalog order");
        });

        runTest("Borrow book and calculate due date",() -> {
            TestEnvironment env = new TestEnvironment();
            Book book = new Book("ISBN-105","Networks","Author","Press","CS",2023,2);
            Member member = new Member("MEM-102","Borrower","borrower@example.com","03000000001");
            env.bookService.addBook(book);
            env.memberService.registerMember(member);
            Transaction transaction = env.borrowService.borrowBook(
                "TX-101","MEM-102","ISBN-105",LocalDate.of(2026,1,1)
            );
            check(transaction.getDueDate().equals(LocalDate.of(2026,1,8)),"Due date should be seven days after borrowing");
            check(book.getAvailableCopies()==1,"Available copies were not decreased");
        });

        runTest("Enforce one active borrowing per member",() -> {
            TestEnvironment env = new TestEnvironment();
            env.bookService.addBook(new Book("ISBN-106","Book One","Author","Press","CS",2023,1));
            env.bookService.addBook(new Book("ISBN-107","Book Two","Author","Press","CS",2023,1));
            env.memberService.registerMember(new Member("MEM-103","Borrower","borrower2@example.com","03000000002"));
            env.borrowService.borrowBook("TX-102","MEM-103","ISBN-106",LocalDate.of(2026,1,1));
            expectThrows(BorrowLimitExceededException.class,() ->
                env.borrowService.borrowBook("TX-103","MEM-103","ISBN-107",LocalDate.of(2026,1,2))
            );
            check(env.bookService.searchByISBN("ISBN-107").getAvailableCopies()==1,"Rejected borrowing changed book availability");
        });

        runTest("Return book and calculate overdue fine",() -> {
            TestEnvironment env = new TestEnvironment();
            Book book = new Book("ISBN-108","Programming","Author","Press","CS",2023,1);
            env.bookService.addBook(book);
            env.memberService.registerMember(new Member("MEM-104","Returner","returner@example.com","03000000003"));
            env.borrowService.borrowBook("TX-104","MEM-104","ISBN-108",LocalDate.of(2026,1,1));
            Transaction returned = env.borrowService.returnBook("TX-104",LocalDate.of(2026,1,10));
            check(returned.isReturned(),"Transaction was not marked as returned");
            check(returned.getFine()==200.0,"Expected a fine of PKR 200 for two overdue days");
            check(book.getAvailableCopies()==1,"Returning the book did not restore availability");
        });

        runTest("Process the next reservation",() -> {
            TestEnvironment env = new TestEnvironment();
            Book book = new Book("ISBN-109","Operating Systems","Author","Press","CS",2023,1);
            Member firstMember = new Member("MEM-105","First Member","first@example.com","03000000004");
            Member waitingMember = new Member("MEM-106","Waiting Member","waiting@example.com","03000000005");
            env.bookService.addBook(book);
            env.memberService.registerMember(firstMember);
            env.memberService.registerMember(waitingMember);
            env.borrowService.borrowBook("TX-105","MEM-105","ISBN-109",LocalDate.of(2026,1,1));
            Reservation reservation = env.reservationService.reserveBook("RES-101",waitingMember,book);
            check(env.reservationService.getNextReservation("ISBN-109")==reservation,"Reservation queue returned the wrong member");
            env.borrowService.returnBook("TX-105",LocalDate.of(2026,1,5));
            Transaction reservedTransaction = env.borrowService.borrowReservedBook(
                "TX-106","RES-101",LocalDate.of(2026,1,5)
            );
            check(reservedTransaction.getMember()==waitingMember,"Reserved book was borrowed by the wrong member");
            check(reservation.isFulfilled(),"Reservation was not marked as fulfilled");
            check(book.getAvailableCopies()==0,"Reserved borrowing did not update available copies");
        });

        runTest("Undo book addition",() -> {
            TestEnvironment env = new TestEnvironment();
            UndoService undoService = new UndoService(env.bookService);
            Book book = new Book("ISBN-110","Undo Test","Author","Press","General",2024,1);
            undoService.addBook(book);
            check(env.bookService.searchByISBN("ISBN-110")!=null,"Book was not added");
            check(undoService.undo(),"Undo operation did not report success");
            check(env.bookService.searchByISBN("ISBN-110")==null,"Undo did not remove the added book");
        });

        runTest("Record search and activity history",() -> {
            TestEnvironment env = new TestEnvironment();
            env.bookService.addBook(new Book("ISBN-111","History Test","Author","Press","General",2024,1));
            env.bookService.searchByISBN("ISBN-111");
            check(env.historyService.getActivityCount()>0,"Activity history was not recorded");
            check(env.historyService.getSearchCount()>0,"Search history was not recorded");
        });

        System.out.println("======================================");
        System.out.println("Tests Passed: " + passed);
        System.out.println("Tests Failed: " + failed);
        System.out.println("======================================");
        if(failed>0){
            System.exit(1);
        }
    }

    private static void runTest(String name,TestAction action){
        try{
            action.run();
            passed++;
            System.out.println("[PASS] " + name);
        }
        catch(Throwable error){
            failed++;
            System.out.println("[FAIL] " + name + " - " + error.getMessage());
        }
    }

    private static void check(boolean condition,String message){
        if(!condition){
            throw new AssertionError(message);
        }
    }

    private static void expectThrows(Class<? extends Throwable> expected,TestAction action) throws Exception{
        try{
            action.run();
        }
        catch(Throwable error){
            if(expected.isInstance(error)){
                return;
            }
            throw new AssertionError("Expected " + expected.getSimpleName() + " but received " +
                error.getClass().getSimpleName());
        }
        throw new AssertionError("Expected " + expected.getSimpleName() + " but no exception was thrown");
    }
}
