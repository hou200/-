package com.example.demo.sys.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/**
 * <p>
 * 图书实体类
 * </p>
 *
 * @author xumj
 * @since 2025-09-02
 */
@TableName("book")
public class Book implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 图书编号
     */
    @TableId(value = "book_id", type = IdType.AUTO)
    private Integer bookId;

    /**
     * 图书名称
     */
    @TableField("book_name")
    private String bookName;

    /**
     * 图书标准ISBN编号
     */
    @TableField("book_isbn")
    private String bookIsbn;

    /**
     * 图书出版社
     */
    @TableField("book_press")
    private String bookPress;

    /**
     * 图书作者
     */
    @TableField("book_author")
    private String bookAuthor;

    /**
     * 图书页数
     */
    @TableField("book_pagination")
    private Integer bookPagination;

    /**
     * 图书价格
     */
    @TableField("book_price")
    private Double bookPrice;

    /**
     * 图书上架时间
     */
    @TableField("book_uploadtime")
    private String bookUploadtime;

    /**
     * 图书状态（0：可借阅，1:已借阅，2：归还中，3：已下架）
     */
    @TableField("book_status")
    private String bookStatus;

    /**
     * 图书借阅人
     */
    @TableField("book_borrower")
    private String bookBorrower;

    /**
     * 图书借阅时间
     */
    @TableField("book_borrowtime")
    private String bookBorrowtime;

    /**
     * 图书预计归还时间
     */
    @TableField("book_returntime")
    private String bookReturntime;

    /**
     * 图书封面图片（Base64格式）
     */
    @TableField("book_image")
    private String bookImage;

    /**
     * 借阅人姓名（非数据库字段，用于显示）
     */
    @TableField(exist = false)
    private String bookBorrowerName;

    public Integer getBookId() {
        return bookId;
    }

    public void setBookId(Integer bookId) {
        this.bookId = bookId;
    }

    public String getBookName() {
        return bookName;
    }

    public void setBookName(String bookName) {
        this.bookName = bookName;
    }

    public String getBookIsbn() {
        return bookIsbn;
    }

    public void setBookIsbn(String bookIsbn) {
        this.bookIsbn = bookIsbn;
    }

    public String getBookPress() {
        return bookPress;
    }

    public void setBookPress(String bookPress) {
        this.bookPress = bookPress;
    }

    public String getBookAuthor() {
        return bookAuthor;
    }

    public void setBookAuthor(String bookAuthor) {
        this.bookAuthor = bookAuthor;
    }

    public Integer getBookPagination() {
        return bookPagination;
    }

    public void setBookPagination(Integer bookPagination) {
        this.bookPagination = bookPagination;
    }

    public Double getBookPrice() {
        return bookPrice;
    }

    public void setBookPrice(Double bookPrice) {
        this.bookPrice = bookPrice;
    }

    public String getBookUploadtime() {
        return bookUploadtime;
    }

    public void setBookUploadtime(String bookUploadtime) {
        this.bookUploadtime = bookUploadtime;
    }

    public String getBookStatus() {
        return bookStatus;
    }

    public void setBookStatus(String bookStatus) {
        this.bookStatus = bookStatus;
    }

    public String getBookBorrower() {
        return bookBorrower;
    }

    public void setBookBorrower(String bookBorrower) {
        this.bookBorrower = bookBorrower;
    }

    public String getBookBorrowtime() {
        return bookBorrowtime;
    }

    public void setBookBorrowtime(String bookBorrowtime) {
        this.bookBorrowtime = bookBorrowtime;
    }

    public String getBookReturntime() {
        return bookReturntime;
    }

    public void setBookReturntime(String bookReturntime) {
        this.bookReturntime = bookReturntime;
    }

    public String getBookImage() {
        return bookImage;
    }

    public void setBookImage(String bookImage) {
        this.bookImage = bookImage;
    }

    public String getBookBorrowerName() {
        return bookBorrowerName;
    }

    public void setBookBorrowerName(String bookBorrowerName) {
        this.bookBorrowerName = bookBorrowerName;
    }

    @Override
    public String toString() {
        return "Book{" +
            "bookId = " + bookId +
            ", bookName = " + bookName +
            ", bookIsbn = " + bookIsbn +
            ", bookPress = " + bookPress +
            ", bookAuthor = " + bookAuthor +
            ", bookPagination = " + bookPagination +
            ", bookPrice = " + bookPrice +
            ", bookUploadtime = " + bookUploadtime +
            ", bookStatus = " + bookStatus +
            ", bookBorrower = " + bookBorrower +
            ", bookBorrowtime = " + bookBorrowtime +
            ", bookReturntime = " + bookReturntime +
            ", bookImage = " + (bookImage != null ? "[Base64 Image]" : "null") +
            "}";
    }
}
