package com.example.demo.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.sys.entity.Record;
import org.apache.ibatis.annotations.Insert;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xumj
 * @since 2025-09-02
 */
public interface RecordMapper extends BaseMapper<Record> {

    /**
     * 插入借阅记录
     */
    @Insert("INSERT INTO record (record_bookname, record_bookisbn, record_borrower, record_borrowtime) VALUES (#{recordBookname}, #{recordBookisbn}, #{recordBorrower}, #{recordBorrowtime})")
    int insertRecord(Record record);
}
