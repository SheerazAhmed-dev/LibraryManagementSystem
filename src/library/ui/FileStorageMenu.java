package library.ui;
import library.services.FileStorageService;
import library.services.BookService;
import library.services.MemberService;
import java.io.IOException;
import java.util.Scanner;

public class FileStorageMenu{
    private Scanner scanner;
    private FileStorageService fileStorageService;
    private BookService bookService;
    private MemberService memberService;

    public FileStorageMenu(Scanner scanner,FileStorageService fileStorageService,
                           BookService bookService,MemberService memberService){
        this.scanner = scanner;
        this.fileStorageService = fileStorageService;
        this.bookService = bookService;
        this.memberService = memberService;
    }

    public void showMenu(){
        boolean running = true;
        while(running){
            System.out.println("\n========== FILE STORAGE ==========");
            System.out.println("1. Save Books");
            System.out.println("2. Load Books");
            System.out.println("3. Save Members");
            System.out.println("4. Load Members");
            System.out.println("5. Save All Records");
            System.out.println("6. Load All Records");
            System.out.println("0. Back to Main Menu");
            System.out.println("==================================");
            int choice;
            try{
                choice = Integer.parseInt(scanner.nextLine().trim());
            }
            catch(NumberFormatException e){
                choice = -1;
            }
            try{
                switch(choice){
                    case 1:
                        fileStorageService.saveBooks(bookService);
                        System.out.println("Books saved successfully!");
                        break;
                    case 2:
                        System.out.println("Books loaded: " + fileStorageService.loadBooks(bookService));
                        break;
                    case 3:
                        fileStorageService.saveMembers(memberService);
                        System.out.println("Members saved successfully!");
                        break;
                    case 4:
                        System.out.println("Members loaded: " + fileStorageService.loadMembers(memberService));
                        break;
                    case 5:
                        fileStorageService.saveBooks(bookService);
                        fileStorageService.saveMembers(memberService);
                        System.out.println("All records saved successfully!");
                        break;
                    case 6:
                        int books = fileStorageService.loadBooks(bookService);
                        int members = fileStorageService.loadMembers(memberService);
                        System.out.println("Books loaded: " + books);
                        System.out.println("Members loaded: " + members);
                        break;
                    case 0:
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            }
            catch(IOException e){
                System.out.println("File operation failed: " + e.getMessage());
            }
        }
    }
}