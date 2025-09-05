package com.example.demo.sys.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;

import java.io.Serializable;

/**
 * <p>
 * 我的借阅记录实体类
 * </p>
 *
 * @author xumj
 * @since 2025-09-02
 */
public class MyRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 记录id
     */
    @TableId(value = "myrecord_id", type = IdType.AUTO)
    private Integer myrecordId;

    /**
     * 用户id
     */
    @TableField("user_id")
    private Integer userId;

    /**
     * 图书id
     */
    @TableField("book_id")
    private Integer bookId;

    /**
     * 图书名称
     */
    @TableField("book_name")
    private String bookName;

    /**
     * 图书ISBN
     */
    @TableField("book_isbn")
    private String bookIsbn;

    /**
     * 借阅时间
     */
    @TableField("borrow_time")
    private String borrowTime;

    /**
     * 预计归还时间
     */
    @TableField("return_time")
    private String returnTime;

    /**
     * 实际归还时间
     */
    @TableField("actual_return_time")
    private String actualReturnTime;

    /**
     * 状态（0：借阅中，1：已归还，2：逾期）
     */
    @TableField("status")
    private String status;

    public Integer getMyrecordId() {
        return myrecordId;
    }

    public void setMyrecordId(Integer myrecordId) {
        this.myrecordId = myrecordId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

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

    public String getBorrowTime() {
        return borrowTime;
    }

    public void setBorrowTime(String borrowTime) {
        this.borrowTime = borrowTime;
    }

    public String getReturnTime() {
        return returnTime;
    }

    public void setReturnTime(String returnTime) {
        this.returnTime = returnTime;
    }

    public String getActualReturnTime() {
        return actualReturnTime;
    }

    public void setActualReturnTime(String actualReturnTime) {
        this.actualReturnTime = actualReturnTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "MyRecord{" +
            "myrecordId = " + myrecordId +
            ", userId = " + userId +
            ", bookId = " + bookId +
            ", bookName = " + bookName +
            ", bookIsbn = " + bookIsbn +
            ", borrowTime = " + borrowTime +
            ", returnTime = " + returnTime +
            ", actualReturnTime = " + actualReturnTime +
            ", status = " + status +
            "}";
    }
}
