package org.example.presentation.ws;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.jws.WebService;
import org.example.application.BookService;
import org.example.entities.Book;
import org.example.presentation.ws.model.BookNotFoundException;

import java.util.List;
import java.util.Optional;

@Stateless
@WebService(endpointInterface = "org.example.presentation.ws.BooksWs", name = "BookService", targetNamespace = "http://com.kobil.ssms/services/Books/wsdl")
public class Books implements BooksWs {

    @Inject
    BookService bookService;

    @Override
    public Book getBook(String title) throws BookNotFoundException {
        List<Book> allBooks = bookService.getAllBooks();
        Optional<Book> found = allBooks.stream().filter(b -> title.equals(b.getBookTitle())).findFirst();
        if (found.isEmpty()) {
            throw new BookNotFoundException(title);
        } else {
            return found.get();
        }
    }

    @Override
    public List<Book> getAllBooks() {
        return bookService.getAllBooks();
    }
}
