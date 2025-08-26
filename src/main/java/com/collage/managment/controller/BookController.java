package com.collage.managment.controller;

import com.collage.managment.entity.Book;
import com.collage.managment.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class BookController {

    @Autowired
    private BookService bookService;

    @PostMapping("/book")
    public ResponseEntity<String> saveBook(@RequestBody Book book) {
        Book savedBook = bookService.createBook(book);
        return ResponseEntity.ok("Book saved successfully with availability: " + savedBook.isAvailable());
    }

    @GetMapping("/getAllBookList")
    public ResponseEntity<List<Book>> fetchBook(){
        List<Book> list=bookService.getAllBook();
        return ResponseEntity.ok(list);
    }


}
