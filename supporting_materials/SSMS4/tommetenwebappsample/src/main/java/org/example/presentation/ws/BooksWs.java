package org.example.presentation.ws;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import jakarta.xml.bind.annotation.XmlSeeAlso;
import org.example.entities.Book;
import org.example.presentation.ws.model.BookNotFoundException;

import java.util.List;


@WebService
@XmlSeeAlso({Book.class, BookNotFoundException.class})
public interface BooksWs {
    @WebMethod
    @WebResult(name = "book")
    Book getBook(@WebParam(name = "title") String title) throws BookNotFoundException;

    @WebMethod
    @WebResult(name = "books")
    List<Book> getAllBooks();
}
