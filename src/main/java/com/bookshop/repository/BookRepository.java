package com.bookshop.repository;

import com.bookshop.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    @Query("""
            select b from Book b
            where (:keyword = '' or lower(b.title) like lower(concat('%', :keyword, '%'))
                   or lower(b.author) like lower(concat('%', :keyword, '%')))
              and (:category = '' or b.category = :category)
            """)
    Page<Book> search(@Param("keyword") String keyword,
                      @Param("category") String category,
                      Pageable pageable);

    @Query("select distinct b.category from Book b order by b.category asc")
    List<String> findDistinctCategories();

    Optional<Book> findFirstByCategoryAndIdNotOrderByIdAsc(String category, Long id);

    @Query("select coalesce(sum(b.stock), 0) from Book b")
    long totalStock();
}
