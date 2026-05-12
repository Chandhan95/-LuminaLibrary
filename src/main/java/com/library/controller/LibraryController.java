package com.library.controller;
import com.library.model.Book;
import com.library.model.Member;
import com.library.model.IssueRecord;
import com.library.service.LibraryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api")
public class LibraryController {
    private final LibraryService libraryService;

    public LibraryController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @PostMapping("/books")
    public ResponseEntity<Book> addBook(@Valid @RequestBody Book book) {

        return ResponseEntity.ok(libraryService.addBook(book));
    }

    @GetMapping("/books")
    public ResponseEntity<List<Book>> getAllBooks() {
        return ResponseEntity.ok(libraryService.getAllBooks());
    }

    @GetMapping("/books/available")
    public ResponseEntity<List<Book>> getAvailableBooks() {
        return ResponseEntity.ok(libraryService.getAvailableBooks());
    }

    @GetMapping("/books/search")
    public ResponseEntity<List<Book>> searchBooks(@RequestParam String query) {
        return ResponseEntity.ok(libraryService.searchBooks(query));
    }

    @PostMapping("/members")
    public ResponseEntity<Member> registerMember(@Valid @RequestBody Member member) {

        return ResponseEntity.ok(libraryService.registerMember(member));
    }

    @GetMapping("/members")
    public ResponseEntity<List<Member>> getAllMembers() {
        return ResponseEntity.ok(libraryService.getAllMembers());
    }

    @GetMapping("/members/{id}")
    public ResponseEntity<Member> getMemberDetails(@PathVariable Long id) {
        return libraryService.getMember(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/members/{id}/books")
    public ResponseEntity<List<IssueRecord>> getMemberBooks(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(libraryService.getMemberBooks(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/issues/issue")
    public ResponseEntity<?> issueBook(@RequestBody Map<String, Long> request) {
        try {
            Long bookId = request.get("bookId");
            Long memberId = request.get("memberId");
            return ResponseEntity.ok(libraryService.issueBook(bookId, memberId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/issues/return/{issueId}")
    public ResponseEntity<?> returnBook(@PathVariable Long issueId) {
        try {
            return ResponseEntity.ok(libraryService.returnBook(issueId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @ControllerAdvice
    public static class GlobalExceptionHandler {
        @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
        public ResponseEntity<?> handleValidationExceptions(org.springframework.web.bind.MethodArgumentNotValidException ex) {
            Map<String, String> errors = new java.util.HashMap<>();
            ex.getBindingResult().getAllErrors().forEach((error) -> {
                String fieldName = ((org.springframework.validation.FieldError) error).getField();
                String errorMessage = error.getDefaultMessage();
                errors.put(fieldName, errorMessage);
            });
            return ResponseEntity.badRequest().body(errors);
        }
    }
}

