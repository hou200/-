package com.example.demo.sys.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/**
 * <p>
 * 借阅记录实体类
 * </p>
 *
 * @author xumj
 * @since 2025-09-02
 */
@TableName("record")
public class Record implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 借阅记录id
     */
    @TableId(value = "record_id", type = IdType.AUTO)
    private Integer recordId;

    /**
     * 借阅的图书名称
     */
    @TableField("record_bookname")
    private String recordBookname;

    /**
     * 借阅的图书的ISBN编号
     */
    @TableField("record_bookisbn")
    private String recordBookisbn;

    /**
     * 图书借阅人
     */
    @TableField("record_borrower")
    private String recordBorrower;

    /**
     * 图书借阅时间
     */
    @TableField("record_borrowtime")
    private String recordBorrowtime;

    /**
     * 图书归还时间
     */
    @TableField("record_remandtime")
    private String recordRemandtime;

    public Integer getRecordId() {
        return recordId;
    }

    public void setRecordId(Integer recordId) {
        this.recordId = recordId;
    }

    public String getRecordBookname() {
        return recordBookname;
    }

    public void setRecordBookname(String recordBookname) {
        this.recordBookname = recordBookname;
    }

    public String getRecordBookisbn() {
        return recordBookisbn;
    }

    public void setRecordBookisbn(String recordBookisbn) {
        this.recordBookisbn = recordBookisbn;
    }

    public String getRecordBorrower() {
        return recordBorrower;
    }

    public void setRecordBorrower(String recordBorrower) {
        this.recordBorrower = recordBorrower;
    }

    public String getRecordBorrowtime() {
        return recordBorrowtime;
    }

    public void setRecordBorrowtime(String recordBorrowtime) {
        this.recordBorrowtime = recordBorrowtime;
    }

    public String getRecordRemandtime() {
        return recordRemandtime;
    }

    public void setRecordRemandtime(String recordRemandtime) {
        this.recordRemandtime = recordRemandtime;
    }

    @Override
    public String toString() {
        return "Record{" +
            "recordId = " + recordId +
            ", recordBookname = " + recordBookname +
            ", recordBookisbn = " + recordBookisbn +
            ", recordBorrower = " + recordBorrower +
            ", recordBorrowtime = " + recordBorrowtime +
            ", recordRemandtime = " + recordRemandtime +
            "}";
    }
}
