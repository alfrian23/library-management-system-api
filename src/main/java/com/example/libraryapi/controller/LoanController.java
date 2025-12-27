package com.example.libraryapi.controller;

import com.example.libraryapi.dto.LoanRequest;
import com.example.libraryapi.entity.Book;
import com.example.libraryapi.entity.Loan;
import com.example.libraryapi.entity.User;
import com.example.libraryapi.repository.BookRepository;
import com.example.libraryapi.repository.LoanRepository;
import com.example.libraryapi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    
    // POST - BORROW BOOK
    
    @PostMapping
    public Loan borrowBook(@RequestBody LoanRequest request) {

        User user = userRepository.findById(request.getUserId()).orElseThrow();
        Book book = bookRepository.findById(request.getBookId()).orElseThrow();

        if (book.getStock() <= 0) {
            throw new RuntimeException("Book out of stock");
        }

        book.setStock(book.getStock() - 1);
        bookRepository.save(book);

        Loan loan = new Loan(
                book,
                user,
                LocalDate.now(),
                LocalDate.now().plusWeeks(2),
                "BORROWED"
        );

        return loanRepository.save(loan);
    }

    
    // PUT - RETURN BOOK
   
    @PutMapping("/{id}")
    public Loan returnBook(@PathVariable Long id) {

        Loan loan = loanRepository.findById(id).orElseThrow();

        if ("RETURNED".equals(loan.getStatus())) {
            return loan;
        }

        loan.setStatus("RETURNED");
        loan.setReturnDate(LocalDate.now());

        Book book = loan.getBook();
        book.setStock(book.getStock() + 1);
        bookRepository.save(book);

        return loanRepository.save(loan);
    }

    
    // GET ALL LOANS
    
    @GetMapping
    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    
    // GET LOAN BY USER
    
    @GetMapping("/user/{userId}")
    public List<Loan> getLoansByUser(@PathVariable Long userId) {
        return loanRepository.findByUserId(userId);
    }

    
    // GET LOAN BY BOOK
    
    @GetMapping("/book/{bookId}")
    public List<Loan> getLoansByBook(@PathVariable Long bookId) {
        return loanRepository.findByBookId(bookId);
    }


    // DELETE LOAN
   
    @DeleteMapping("/{id}")
    public String deleteLoan(@PathVariable Long id) {
        loanRepository.deleteById(id);
        return "Loan deleted";
    }
}
