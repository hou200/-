package com.example.demo.sys.service.impl;

import com.example.demo.sys.entity.Book;
import com.example.demo.sys.mapper.BookMapper;
import com.example.demo.sys.service.IBookService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xumj
 * @since 2025-09-02
 */
@Service
public class BookServiceImpl extends ServiceImpl<BookMapper, Book> implements IBookService {

}
