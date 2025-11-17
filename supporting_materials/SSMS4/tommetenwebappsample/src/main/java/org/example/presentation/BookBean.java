/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 *  contributor license agreements.  See the NOTICE file distributed with
 *  this work for additional information regarding copyright ownership.
 *  The ASF licenses this file to You under the Apache License, Version 2.0
 *  (the "License"); you may not use this file except in compliance with
 *  the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 *   Unless required by applicable law or agreed to in writing, software
 *   distributed under the License is distributed on an "AS IS" BASIS,
 *   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *   See the License for the specific language governing permissions and
 *   limitations under the License.
 */
package org.example.presentation;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.Setter;
import org.example.application.BookService;
import org.example.entities.Book;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Named
@SessionScoped
class BookBean implements Serializable {

    @Serial
    private static final long serialVersionUID = -1086985313032212891L;

    @Inject
    BookService bookService;

    @Setter
    @Getter
    private List<Book> booksAvailable;

    @Getter
    @Setter
    private String bookTitle;

    @PostConstruct
    public void loadBooks() {
        fetchBooks();
    }

    public String fetchBooks() {
        booksAvailable = bookService.getAllBooks();
        return "success";
    }

    public String add() {
        Book book = new Book();
        book.setBookTitle(bookTitle);
        bookService.addBook(book);
        return "success";
    }
}
