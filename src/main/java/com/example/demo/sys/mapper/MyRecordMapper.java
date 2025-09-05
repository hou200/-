package com.example.demo.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.sys.entity.MyRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * <p>
 * 我的借阅记录 Mapper 接口
 * </p>
 * 
 * 
 *
 * @author xumj
 * @since 2025-09-02
 */
@Mapper
public interface MyRecordMapper extends BaseMapper<MyRecord> {

    /**
     * 插入我的借阅记录
     */
    @Insert("INSERT INTO myrecord (user_id, book_id, book_name, book_isbn, borrow_time, return_time, status) VALUES (#{userId}, #{bookId}, #{bookName}, #{bookIsbn}, #{borrowTime}, #{returnTime}, #{status})")
    int insertMyRecord(MyRecord myRecord);

    /**
     * 根据用户ID获取我的借阅记录
     */
    @Select("SELECT * FROM myrecord WHERE user_id = #{userId} ORDER BY borrow_time DESC")
    List<MyRecord> selectByUserId(@Param("userId") Integer userId);

    /**
     * 根据用户ID获取借阅中的记录（状态为0）
     */
    @Select("SELECT * FROM myrecord WHERE user_id = #{userId} AND status = '0' ORDER BY borrow_time DESC")
    List<MyRecord> selectActiveRecordsByUserId(@Param("userId") Integer userId);

    /**
     * 根据图书ID查找我的借阅记录
     */
    @Select("SELECT * FROM myrecord WHERE book_id = #{bookId} AND status = '0' LIMIT 1")
    MyRecord selectByBookId(@Param("bookId") Integer bookId);

    /**
     * 更新我的借阅记录状态
     */
    @Update("UPDATE myrecord SET status = #{status}, actual_return_time = #{actualReturnTime} WHERE myrecord_id = #{myrecordId}")
    int updateStatus(@Param("myrecordId") Integer myrecordId, @Param("status") String status, @Param("actualReturnTime") String actualReturnTime);

    /**
     * 根据用户ID获取逾期记录
     */
    @Select("SELECT * FROM myrecord WHERE user_id = #{userId} AND status = '0' AND return_time < NOW() ORDER BY return_time ASC")
    List<MyRecord> selectOverdueRecordsByUserId(@Param("userId") Integer userId);

    /**
     * 更新逾期状态
     */
    @Update("UPDATE myrecord SET status = '2' WHERE user_id = #{userId} AND status = '0' AND return_time < NOW()")
    int updateOverdueStatus(@Param("userId") Integer userId);
}
