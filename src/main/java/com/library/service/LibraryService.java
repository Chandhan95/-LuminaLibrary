package com.library.service;

import com.library.model.Book;
import com.library.model.Member;
import com.library.model.IssueRecord;
import com.library.repository.BookRepository;
import com.library.repository.MemberRepository;
import com.library.repository.IssueRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class LibraryService {
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final IssueRecordRepository issueRecordRepository;

    public LibraryService(BookRepository bookRepository, MemberRepository memberRepository, IssueRecordRepository issueRecordRepository) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.issueRecordRepository = issueRecordRepository;
    }

    public Book addBook(Book book) {
        book.setAvailability(true);
        return bookRepository.save(book);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public List<Book> getAvailableBooks() {
        return bookRepository.findByAvailability(true);
    }

    public List<Book> searchBooks(String query) {
        return bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(query, query);
    }

    public Member registerMember(Member member) {
        memberRepository.findByEmail(member.getEmail()).ifPresent(existing -> {
            throw new RuntimeException("Email is already registered");
        });
        return memberRepository.save(member);
    }

    public Optional<Member> getMember(Long id) {
        return memberRepository.findById(id);
    }

    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    public List<IssueRecord> getMemberBooks(Long memberId) {
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new RuntimeException("Member not found"));
        return issueRecordRepository.findByMember(member);
    }

    @Transactional
    public IssueRecord issueBook(Long bookId, Long memberId) {
        Book book = bookRepository.findById(bookId).orElseThrow(() -> new RuntimeException("Book not found"));
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new RuntimeException("Member not found"));

        if (!book.isAvailability()) {
            throw new RuntimeException("Book is not available");
        }

        if (issueRecordRepository.countByMemberAndReturnDateIsNull(member) >= 3) {
            throw new RuntimeException("Member cannot issue more than 3 books");
        }

        book.setAvailability(false);
        bookRepository.save(book);

        IssueRecord record = new IssueRecord();
        record.setBook(book);
        record.setMember(member);
        record.setIssueDate(LocalDate.now());

        return issueRecordRepository.save(record);
    }

    @Transactional
    public IssueRecord returnBook(Long issueId) {
        IssueRecord record = issueRecordRepository.findById(issueId).orElseThrow(() -> new RuntimeException("Issue Record not found"));
        
        if (record.getReturnDate() != null) {
            throw new RuntimeException("Book already returned");
        }

        record.setReturnDate(LocalDate.now());
        
        Book book = record.getBook();
        book.setAvailability(true);
        bookRepository.save(book);

        return issueRecordRepository.save(record);
    }
}
