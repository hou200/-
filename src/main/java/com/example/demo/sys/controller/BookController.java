package com.example.demo.sys.controller;

import com.example.demo.sys.common.Result;
import com.example.demo.sys.entity.Book;
import com.example.demo.sys.entity.MyRecord;
import com.example.demo.sys.entity.Record;
import com.example.demo.sys.mapper.BookMapper;
import com.example.demo.sys.mapper.RecordMapper;
import com.example.demo.sys.mapper.MyRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestMethod;
import javax.servlet.http.HttpServletRequest;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;

/**
 * <p>
 *  图书管理前端控制器
 * </p>
 *
 * @author xumj
 * @since 2025-09-02
 */
@RestController
@RequestMapping("/sys/book")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class BookController {

    private static final Logger logger = LoggerFactory.getLogger(BookController.class);

    @Autowired
    private BookMapper bookMapper;

    
    @Autowired
    private RecordMapper recordMapper;
    
    @Autowired
    private MyRecordMapper myRecordMapper;
    
    // 每个用户最大借阅数量限制
    private static final int MAX_BORROW_LIMIT = 5;

    /**
     * 获取最新上架的5本书
     */
    @GetMapping("/latest")
    public Result<List<Book>> getLatestBooks() {
        try {
            // 使用自定义的Mapper方法
            List<Book> books = bookMapper.selectLatestBooks();
            return Result.success(books);
        } catch (Exception e) {
            return Result.error("获取最新图书失败：" + e.getMessage());
        }
    }

    /**
     * 获取所有图书
     */
    @GetMapping("/all")
    public Result<List<Book>> getAllBooks() {
        try {
            // 使用自定义的Mapper方法
            List<Book> books = bookMapper.selectAllBooks();
            return Result.success(books);
        } catch (Exception e) {
            return Result.error("获取所有图书失败：" + e.getMessage());
        }
    }

    /**
     * 获取已被借阅的图书
     */
    @GetMapping("/borrowed")
    public Result<List<Book>> getBorrowedBooks() {
        try {
            // 使用自定义的Mapper方法
            List<Book> books = bookMapper.selectBorrowedBooks();
            return Result.success(books);
        } catch (Exception e) {
            return Result.error("获取已借阅图书失败：" + e.getMessage());
        }
    }

    /**
     * 根据用户ID获取我的借阅记录
     */
    @GetMapping("/my-records/{userId}")
    public Result<List<MyRecord>> getMyRecords(@PathVariable Integer userId, HttpServletRequest request) {
        logger.info("开始获取用户ID {} 的借阅记录", userId);
        try {
            // 安全性验证：确保用户只能查看自己的记录
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                // 这里可以添加JWT验证逻辑，确保token中的用户ID与请求的userId一致
                // 为了简化，这里暂时跳过详细验证
            }
            // 使用自定义的查询方法，只获取借阅中的记录
            List<MyRecord> records = myRecordMapper.selectByUserId(userId);
            logger.info("成功获取到 {} 条借阅记录", records != null ? records.size() : 0);
            
            if (records != null) {
                // 过滤掉已归还的记录，只保留借阅中的记录
                List<MyRecord> activeRecords = records.stream()
                    .filter(record -> "0".equals(record.getStatus()))
                    .collect(java.util.stream.Collectors.toList());
                
                logger.info("过滤后剩余 {} 条借阅中的记录", activeRecords.size());
                
                for (MyRecord record : activeRecords) {
                    logger.debug("借阅记录: ID={}, 用户ID={}, 图书ID={}, 状态={}", 
                        record.getMyrecordId(), record.getUserId(), record.getBookId(), record.getStatus());
                }
                
                return Result.success(activeRecords);
            }
            
            return Result.success(new ArrayList<>());
        } catch (Exception e) {
            logger.error("获取用户ID {} 的借阅记录失败：", userId, e);
            return Result.error("获取我的借阅记录失败：" + e.getMessage());
        }
    }

    /**
     * 根据用户ID获取所有借阅记录（包括已归还的）
     */
    @GetMapping("/all-records/{userId}")
    @CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.OPTIONS})
    public Result<List<MyRecord>> getAllRecords(@PathVariable Integer userId) {
        logger.info("开始获取用户ID {} 的所有借阅记录（包括已归还）", userId);
        try {
            List<MyRecord> allRecords = myRecordMapper.selectByUserId(userId);
            logger.info("成功获取到 {} 条借阅记录", allRecords != null ? allRecords.size() : 0);
            
            if (allRecords != null) {
                // 按借阅时间倒序排列
                allRecords.sort((a, b) -> {
                    try {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        Date dateA = sdf.parse(a.getBorrowTime());
                        Date dateB = sdf.parse(b.getBorrowTime());
                        return dateB.compareTo(dateA);
                    } catch (Exception e) {
                        return 0;
                    }
                });
                
                return Result.success(allRecords);
            }
            
            return Result.success(new ArrayList<>());
        } catch (Exception e) {
            logger.error("获取用户ID {} 的所有借阅记录失败：", userId, e);
            return Result.error("获取借阅记录失败：" + e.getMessage());
        }
    }

    /**
     * 借阅图书
     */
    @PostMapping("/borrow")
    public Result<String> borrowBook(@RequestBody Book book) {
        logger.info("开始借阅图书，图书ID: {}, 借阅人: {}", book.getBookId(), book.getBookBorrower());
        try {
            // 检查用户借阅数量限制
            Integer userId = book.getBookBorrower() != null ? Integer.parseInt(book.getBookBorrower()) : null;
            if (userId != null) {
                List<MyRecord> activeRecords = myRecordMapper.selectActiveRecordsByUserId(userId);
                if (activeRecords != null && activeRecords.size() >= MAX_BORROW_LIMIT) {
                    logger.warn("用户ID {} 已达到最大借阅数量限制: {}", userId, MAX_BORROW_LIMIT);
                    return Result.error("您已达到最大借阅数量限制（" + MAX_BORROW_LIMIT + "本），请先归还部分图书");
                }
            }
            
            // 检查图书是否可借
            Book existingBook = bookMapper.selectBookById(book.getBookId());
            if (existingBook == null) {
                logger.warn("图书不存在，图书ID: {}", book.getBookId());
                return Result.error("图书不存在");
            }
            if (!"0".equals(existingBook.getBookStatus())) {
                logger.warn("图书不可借阅，图书ID: {}, 当前状态: {}", book.getBookId(), existingBook.getBookStatus());
                return Result.error("图书不可借阅");
            }

            logger.info("图书检查通过，开始更新状态，图书ID: {}", book.getBookId());

            // 更新图书状态
            existingBook.setBookStatus("1"); // 已借阅
            existingBook.setBookBorrower(book.getBookBorrower());
            existingBook.setBookBorrowtime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            
            // 设置预计归还时间（30天后）
            Date returnDate = new Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000);
            existingBook.setBookReturntime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(returnDate));
            
            // 使用BookMapper的updateById方法
            int updateResult = bookMapper.updateBookById(existingBook);
            if (updateResult <= 0) {
                logger.error("更新图书状态失败，图书ID: {}", book.getBookId());
                return Result.error("更新图书状态失败");
            }
            logger.info("图书状态更新成功，图书ID: {}", book.getBookId());

            // 添加到借阅记录表
            Record record = new Record();
            record.setRecordBookname(existingBook.getBookName());
            record.setRecordBookisbn(existingBook.getBookIsbn());
            record.setRecordBorrower(book.getBookBorrower());
            record.setRecordBorrowtime(existingBook.getBookBorrowtime());
            
            logger.info("开始创建借阅记录，图书名称: {}", existingBook.getBookName());
            
            // 使用自定义的insert方法
            int recordResult = recordMapper.insertRecord(record);
            if (recordResult <= 0) {
                logger.error("创建借阅记录失败，图书名称: {}", existingBook.getBookName());
                return Result.error("创建借阅记录失败");
            }
            logger.info("借阅记录创建成功，图书名称: {}", existingBook.getBookName());

            // 添加到我的借阅记录表
            MyRecord myRecord = new MyRecord();
            myRecord.setUserId(book.getBookBorrower() != null ? Integer.parseInt(book.getBookBorrower()) : null);
            myRecord.setBookId(existingBook.getBookId());
            myRecord.setBookName(existingBook.getBookName());
            myRecord.setBookIsbn(existingBook.getBookIsbn());
            myRecord.setBorrowTime(existingBook.getBookBorrowtime());
            myRecord.setReturnTime(existingBook.getBookReturntime());
            myRecord.setStatus("0"); // 借阅中
            
            logger.info("开始创建我的借阅记录，用户ID: {}, 图书ID: {}", myRecord.getUserId(), myRecord.getBookId());
            
            // 使用自定义的insert方法
            int myRecordResult = myRecordMapper.insertMyRecord(myRecord);
            if (myRecordResult <= 0) {
                logger.error("创建我的借阅记录失败，用户ID: {}, 图书ID: {}", myRecord.getUserId(), myRecord.getBookId());
                return Result.error("创建我的借阅记录失败");
            }
            logger.info("我的借阅记录创建成功，用户ID: {}, 图书ID: {}", myRecord.getUserId(), myRecord.getBookId());

            logger.info("借阅操作完全成功，图书ID: {}, 借阅人: {}", book.getBookId(), book.getBookBorrower());
            return Result.success("借阅成功");
        } catch (Exception e) {
            logger.error("借阅失败，图书ID: {}, 借阅人: {}, 错误: {}", book.getBookId(), book.getBookBorrower(), e.getMessage(), e);
            return Result.error("借阅失败：" + e.getMessage());
        }
    }

    /**
     * 归还图书
     */
    @PostMapping("/return")
    public Result<String> returnBook(@RequestBody Book book) {
        logger.info("开始归还图书，图书ID: {}", book.getBookId());
        try {
            Book existingBook = bookMapper.selectBookById(book.getBookId());
            if (existingBook == null) {
                logger.warn("图书不存在，图书ID: {}", book.getBookId());
                return Result.error("图书不存在");
            }

            logger.info("图书检查通过，开始更新状态，图书ID: {}", book.getBookId());

            // 更新图书状态
            existingBook.setBookStatus("0"); // 可借阅
            existingBook.setBookBorrower(null);
            existingBook.setBookBorrowtime(null);
            existingBook.setBookReturntime(null);
            
            // 使用BookMapper的updateById方法
            int updateResult = bookMapper.updateBookById(existingBook);
            if (updateResult <= 0) {
                return Result.error("更新图书状态失败");
            }

            // 更新我的借阅记录状态
            logger.info("开始更新我的借阅记录状态，图书ID: {}", book.getBookId());
            
            // 查找对应的我的借阅记录
            MyRecord myRecord = myRecordMapper.selectByBookId(book.getBookId());
            if (myRecord != null) {
                logger.info("找到我的借阅记录，记录ID: {}, 用户ID: {}", myRecord.getMyrecordId(), myRecord.getUserId());
                
                // 更新记录状态为已归还
                String actualReturnTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
                int updateMyRecordResult = myRecordMapper.updateStatus(myRecord.getMyrecordId(), "1", actualReturnTime);
                
                if (updateMyRecordResult > 0) {
                    logger.info("我的借阅记录状态更新成功，记录ID: {}", myRecord.getMyrecordId());
                } else {
                    logger.warn("我的借阅记录状态更新失败，记录ID: {}", myRecord.getMyrecordId());
                }
            } else {
                logger.warn("未找到对应的我的借阅记录，图书ID: {}", book.getBookId());
            }
            
            logger.info("归还操作成功，图书ID: {}", book.getBookId());
            return Result.success("归还成功");
        } catch (Exception e) {
            return Result.error("归还失败：" + e.getMessage());
        }
    }

    /**
     * 搜索图书
     */
    @GetMapping("/search")
    public Result<List<Book>> searchBooks(@RequestParam String keyword) {
        try {
            // 使用自定义的Mapper方法
            List<Book> books = bookMapper.searchBooks(keyword);
            return Result.success(books);
        } catch (Exception e) {
            return Result.error("搜索图书失败：" + e.getMessage());
        }
    }

    /**
     * 获取用户借阅统计信息
     */
    @GetMapping("/borrow-statistics/{userId}")
    public Result<Map<String, Object>> getBorrowStatistics(@PathVariable Integer userId) {
        logger.info("开始获取用户ID {} 的借阅统计信息", userId);
        try {
            // 获取所有借阅记录
            List<MyRecord> allRecords = myRecordMapper.selectByUserId(userId);
            
            // 获取当前借阅中的记录
            List<MyRecord> activeRecords = myRecordMapper.selectActiveRecordsByUserId(userId);
            
            // 获取逾期记录
            List<MyRecord> overdueRecords = myRecordMapper.selectOverdueRecordsByUserId(userId);
            
            // 统计信息
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalBorrowed", allRecords != null ? allRecords.size() : 0);
            statistics.put("currentlyBorrowed", activeRecords != null ? activeRecords.size() : 0);
            statistics.put("overdueCount", overdueRecords != null ? overdueRecords.size() : 0);
            statistics.put("maxBorrowLimit", MAX_BORROW_LIMIT);
            statistics.put("remainingQuota", MAX_BORROW_LIMIT - (activeRecords != null ? activeRecords.size() : 0));
            
            // 如果有逾期记录，自动更新状态
            if (overdueRecords != null && !overdueRecords.isEmpty()) {
                myRecordMapper.updateOverdueStatus(userId);
                statistics.put("overdueUpdated", true);
            }
            
            logger.info("用户ID {} 的借阅统计: 总计={}, 当前借阅={}, 逾期={}", 
                userId, statistics.get("totalBorrowed"), statistics.get("currentlyBorrowed"), statistics.get("overdueCount"));
            
            return Result.success(statistics);
        } catch (Exception e) {
            logger.error("获取用户ID {} 的借阅统计失败：", userId, e);
            return Result.error("获取借阅统计失败：" + e.getMessage());
        }
    }

    /**
     * 获取用户逾期记录
     */
    @GetMapping("/overdue-records/{userId}")
    public Result<List<MyRecord>> getOverdueRecords(@PathVariable Integer userId) {
        logger.info("开始获取用户ID {} 的逾期记录", userId);
        try {
            List<MyRecord> overdueRecords = myRecordMapper.selectOverdueRecordsByUserId(userId);
            logger.info("用户ID {} 有 {} 条逾期记录", userId, overdueRecords != null ? overdueRecords.size() : 0);
            return Result.success(overdueRecords != null ? overdueRecords : new ArrayList<>());
        } catch (Exception e) {
            logger.error("获取用户ID {} 的逾期记录失败：", userId, e);
            return Result.error("获取逾期记录失败：" + e.getMessage());
        }
    }

    /**
     * 测试CORS的简单接口
     */
    @GetMapping("/test-cors")
    public Result<String> testCors() {
        return Result.success("CORS测试成功");
    }

    /**
     * 管理员：添加新图书
     */
    @PostMapping("/admin/add")
    public Result<String> addBook(@RequestBody Book book) {
        logger.info("管理员开始添加新图书: {}", book.getBookName());
        try {
            // 检查必填字段
            if (book.getBookName() == null || book.getBookName().trim().isEmpty()) {
                return Result.error("图书名称不能为空");
            }
            if (book.getBookAuthor() == null || book.getBookAuthor().trim().isEmpty()) {
                return Result.error("作者不能为空");
            }
            if (book.getBookIsbn() == null || book.getBookIsbn().trim().isEmpty()) {
                return Result.error("ISBN不能为空");
            }

            // 检查ISBN是否已存在
            List<Book> existingBooks = bookMapper.searchBooks(book.getBookIsbn());
            if (existingBooks != null && !existingBooks.isEmpty()) {
                for (Book existingBook : existingBooks) {
                    if (book.getBookIsbn().equals(existingBook.getBookIsbn())) {
                        return Result.error("ISBN已存在，请检查后重试");
                    }
                }
            }

            // 设置上架时间
            book.setBookUploadtime(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
            book.setBookStatus("0"); // 可借阅状态

            // 插入新图书
            int result = bookMapper.insertBook(book);
            if (result > 0) {
                logger.info("新图书添加成功: {}, ID: {}", book.getBookName(), book.getBookId());
                return Result.success("图书添加成功");
            } else {
                return Result.error("图书添加失败");
            }
        } catch (Exception e) {
            logger.error("添加图书失败: {}", e.getMessage(), e);
            return Result.error("添加图书失败：" + e.getMessage());
        }
    }

    /**
     * 管理员：更新图书信息
     */
    @PutMapping("/admin/update")
    public Result<String> updateBook(@RequestBody Book book) {
        logger.info("管理员开始更新图书信息: ID={}, 名称={}", book.getBookId(), book.getBookName());
        try {
            // 检查图书是否存在
            Book existingBook = bookMapper.selectBookById(book.getBookId());
            if (existingBook == null) {
                return Result.error("图书不存在");
            }

            // 检查必填字段
            if (book.getBookName() == null || book.getBookName().trim().isEmpty()) {
                return Result.error("图书名称不能为空");
            }
            if (book.getBookAuthor() == null || book.getBookAuthor().trim().isEmpty()) {
                return Result.error("作者不能为空");
            }
            if (book.getBookIsbn() == null || book.getBookIsbn().trim().isEmpty()) {
                return Result.error("ISBN不能为空");
            }

            // 检查ISBN是否与其他图书重复
            List<Book> existingBooks = bookMapper.searchBooks(book.getBookIsbn());
            if (existingBooks != null && !existingBooks.isEmpty()) {
                for (Book existing : existingBooks) {
                    if (book.getBookIsbn().equals(existing.getBookIsbn()) && !book.getBookId().equals(existing.getBookId())) {
                        return Result.error("ISBN已存在，请检查后重试");
                    }
                }
            }

            // 更新图书信息
            int result = bookMapper.updateBookInfo(book);
            if (result > 0) {
                logger.info("图书信息更新成功: ID={}", book.getBookId());
                return Result.success("图书信息更新成功");
            } else {
                return Result.error("图书信息更新失败");
            }
        } catch (Exception e) {
            logger.error("更新图书信息失败: {}", e.getMessage(), e);
            return Result.error("更新图书信息失败：" + e.getMessage());
        }
    }

    /**
     * 管理员：删除图书
     */
    @DeleteMapping("/admin/delete/{bookId}")
    public Result<String> deleteBook(@PathVariable Integer bookId) {
        logger.info("管理员开始删除图书: ID={}", bookId);
        try {
            // 检查图书是否存在
            Book existingBook = bookMapper.selectBookById(bookId);
            if (existingBook == null) {
                return Result.error("图书不存在");
            }

            // 检查图书是否被借阅
            if (!"0".equals(existingBook.getBookStatus())) {
                return Result.error("图书正在被借阅，无法删除");
            }

            // 删除图书
            int result = bookMapper.deleteBookById(bookId);
            if (result > 0) {
                logger.info("图书删除成功: ID={}, 名称={}", bookId, existingBook.getBookName());
                return Result.success("图书删除成功");
            } else {
                return Result.error("图书删除失败");
            }
        } catch (Exception e) {
            logger.error("删除图书失败: {}", e.getMessage(), e);
            return Result.error("删除图书失败：" + e.getMessage());
        }
    }

    /**
     * 测试接口：添加book_image字段（无需认证）
     */
    @PostMapping("/test/add-image-column")
    public Result<String> addBookImageColumn() {
        logger.info("开始添加book_image字段");
        try {
            // 执行SQL添加字段
            int result = bookMapper.addBookImageColumn();
            if (result >= 0) {
                logger.info("book_image字段添加成功");
                return Result.success("book_image字段添加成功");
            } else {
                return Result.error("book_image字段添加失败");
            }
        } catch (Exception e) {
            logger.error("添加book_image字段失败: {}", e.getMessage(), e);
            return Result.error("添加book_image字段失败：" + e.getMessage());
        }
    }


    
}
