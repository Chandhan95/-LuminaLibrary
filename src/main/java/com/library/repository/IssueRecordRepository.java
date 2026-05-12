package com.library.repository;

import com.library.model.IssueRecord;
import com.library.model.Member;
import com.library.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface IssueRecordRepository extends JpaRepository<IssueRecord, Long> {
    int countByMemberAndReturnDateIsNull(Member member);
    List<IssueRecord> findByMember(Member member);
    IssueRecord findByBookAndReturnDateIsNull(Book book);
}
