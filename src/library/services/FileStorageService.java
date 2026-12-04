package library.services;
import library.models.Book;
import library.models.Member;
import library.datastructures.DynamicArray;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;

public class FileStorageService{
    private final Path directory = Path.of("data");
    private final Path booksFile = directory.resolve("books.txt");
    private final Path membersFile = directory.resolve("members.txt");

    // Writes book fields to a pipe-delimited UTF-8 file; text fields are Base64-encoded to protect delimiters.
    public void saveBooks(BookService bookService) throws IOException{
        Files.createDirectories(directory);
        StringBuilder data = new StringBuilder();
        DynamicArray<Book> books = bookService.getAllBooks();
        for(int i=0;i<books.size();i++){
            Book book = books.get(i);
            data.append(encode(book.getIsbn())).append("|")
                .append(encode(book.getTitle())).append("|")
                .append(encode(book.getAuthor())).append("|")
                .append(encode(book.getPublisher())).append("|")
                .append(encode(book.getCategory())).append("|")
                .append(book.getPublicationYear()).append("|")
                .append(book.getTotalCopies()).append("|")
                .append(book.getAvailableCopies()).append(System.lineSeparator());
        }
        Files.writeString(booksFile,data.toString(),StandardCharsets.UTF_8);
    }

    // Writes member fields to a pipe-delimited UTF-8 file with encoded text fields.
    public void saveMembers(MemberService memberService) throws IOException{
        Files.createDirectories(directory);
        StringBuilder data = new StringBuilder();
        DynamicArray<Member> members = memberService.getAllMembers();
        for(int i=0;i<members.size();i++){
            Member member = members.get(i);
            data.append(encode(member.getId())).append("|")
                .append(encode(member.getName())).append("|")
                .append(encode(member.getEmail())).append("|")
                .append(encode(member.getPhone())).append("|")
                .append(member.isActive()).append(System.lineSeparator());
        }
        Files.writeString(membersFile,data.toString(),StandardCharsets.UTF_8);
    }

    // Reads book records, skips malformed or duplicate entries, and rebuilds the catalog through BookService.
    public int loadBooks(BookService bookService) throws IOException{
        if(!Files.exists(booksFile)){
            return 0;
        }
        List<String> lines = Files.readAllLines(booksFile,StandardCharsets.UTF_8);
        int loaded = 0;
        for(String line:lines){
            try{
                String[] fields = line.split("\\|",-1);
                if(fields.length!=8){
                    continue;
                }
                String isbn = decode(fields[0]);
                if(bookService.searchByISBN(isbn)!=null){
                    continue;
                }
                Book book = new Book(isbn,decode(fields[1]),decode(fields[2]),
                    decode(fields[3]),decode(fields[4]),Integer.parseInt(fields[5]),
                    Integer.parseInt(fields[6]));
                book.setAvailableCopies(Integer.parseInt(fields[7]));
                bookService.addBook(book);
                loaded++;
            }
            catch(RuntimeException e){
            }
        }
        return loaded;
    }

    // Reads member records and registers valid members while skipping duplicates and malformed rows.
    public int loadMembers(MemberService memberService) throws IOException{
        if(!Files.exists(membersFile)){
            return 0;
        }
        List<String> lines = Files.readAllLines(membersFile,StandardCharsets.UTF_8);
        int loaded = 0;
        for(String line:lines){
            try{
                String[] fields = line.split("\\|",-1);
                if(fields.length!=5){
                    continue;
                }
                String id = decode(fields[0]);
                if(memberService.searchById(id)!=null){
                    continue;
                }
                Member member = new Member(id,decode(fields[1]),decode(fields[2]),decode(fields[3]));
                member.setActiveStatus(Boolean.parseBoolean(fields[4]));
                memberService.registerMember(member);
                loaded++;
            }
            catch(RuntimeException e){
            }
        }
        return loaded;
    }

    private String encode(String value){
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String value){
        return new String(Base64.getDecoder().decode(value),StandardCharsets.UTF_8);
    }
}