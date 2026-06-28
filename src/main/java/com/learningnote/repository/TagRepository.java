package com.learningnote.repository;

import com.learningnote.domain.Tag;
import com.learningnote.domain.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Long> {
    @Query("""
            select t from Tag t
            where t.user = :user
              and (coalesce(trim(:keyword), '') = '' or lower(t.name) like lower(concat('%', trim(:keyword), '%')))
            """)
    Page<Tag> search(User user, String keyword, Pageable pageable);

    Optional<Tag> findByIdAndUser(Long id, User user);
    Optional<Tag> findByUserAndName(User user, String name);
    List<Tag> findByUserAndNameIn(User user, Collection<String> names);
    boolean existsByUserAndName(User user, String name);
}
