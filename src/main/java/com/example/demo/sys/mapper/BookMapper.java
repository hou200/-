package com.example.demo.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.sys.entity.Book;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xumj
 * @since 2025-09-02
 */
public interface BookMapper extends BaseMapper<Book> {

    /**
     * 获取所有图书
     */
    @Select("SELECT * FROM book ORDER BY book_uploadtime DESC")
    List<Book> selectAllBooks();

    /**
     * 获取最新上架的5本书
     */
    @Select("SELECT * FROM book WHERE book_status = '0' ORDER BY book_uploadtime DESC LIMIT 5")
    List<Book> selectLatestBooks();

    /**
     * 获取已被借阅的图书
     */
    @Select("SELECT b.*, u.user_name as book_borrower_name FROM book b " +
            "LEFT JOIN user u ON b.book_borrower = u.user_id " +
            "WHERE b.book_status = '1' ORDER BY b.book_uploadtime DESC")
    List<Book> selectBorrowedBooks();

    /**
     * 根据ID获取图书
     */
    @Select("SELECT * FROM book WHERE book_id = #{bookId}")
    Book selectBookById(Integer bookId);

    /**
     * 搜索图书
     */
    @Select("SELECT * FROM book WHERE book_name LIKE CONCAT('%', #{keyword}, '%') OR book_author LIKE CONCAT('%', #{keyword}, '%') OR book_isbn LIKE CONCAT('%', #{keyword}, '%') ORDER BY book_uploadtime DESC")
    List<Book> searchBooks(String keyword);

    /**
     * 更新图书信息
     */
    @Update("UPDATE book SET book_status = #{bookStatus}, book_borrower = #{bookBorrower}, book_borrowtime = #{bookBorrowtime}, book_returntime = #{bookReturntime} WHERE book_id = #{bookId}")
    int updateBookById(Book book);

    /**
     * 添加新图书
     */
    @Insert("INSERT INTO book (book_name, book_isbn, book_press, book_author, book_pagination, book_price, book_uploadtime, book_status, book_image) " +
            "VALUES (#{bookName}, #{bookIsbn}, #{bookPress}, #{bookAuthor}, #{bookPagination}, #{bookPrice}, #{bookUploadtime}, '0', #{bookImage})")
    @Options(useGeneratedKeys = true, keyProperty = "bookId")
    int insertBook(Book book);

    /**
     * 更新图书基本信息（管理员编辑）
     */
    @Update("UPDATE book SET book_name = #{bookName}, book_isbn = #{bookIsbn}, book_press = #{bookPress}, " +
            "book_author = #{bookAuthor}, book_pagination = #{bookPagination}, book_price = #{bookPrice}, book_image = #{bookImage} " +
            "WHERE book_id = #{bookId}")
    int updateBookInfo(Book book);

    /**
     * 删除图书
     */
    @Delete("DELETE FROM book WHERE book_id = #{bookId}")
    int deleteBookById(Integer bookId);

    /**
     * 更新图书封面
     */
    @Update("UPDATE book SET book_image = #{coverUrl} WHERE book_id = #{bookId}")
    int updateBookCover(@Param("bookId") Integer bookId, @Param("coverUrl") String coverUrl);

    /**
     * 添加book_image字段
     */
    @Update("ALTER TABLE book ADD COLUMN book_image TEXT COMMENT '图书封面图片URL'")
    int addBookImageColumn();

}
