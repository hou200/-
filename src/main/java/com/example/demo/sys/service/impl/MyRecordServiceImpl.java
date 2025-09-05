package com.example.demo.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.sys.entity.MyRecord;
import com.example.demo.sys.mapper.MyRecordMapper;
import com.example.demo.sys.service.IMyRecordService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 我的借阅记录 服务实现类
 * </p>
 *
 * @author xumj
 * @since 2025-09-02
 */
@Service
public class MyRecordServiceImpl extends ServiceImpl<MyRecordMapper, MyRecord> implements IMyRecordService {

    @Override
    public List<MyRecord> getMyRecordsByUserId(Integer userId) {
        QueryWrapper<MyRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("borrow_time");
        return this.list(queryWrapper);
    }

    @Override
    public boolean addMyRecord(MyRecord myRecord) {
        return this.save(myRecord);
    }

    @Override
    public boolean updateMyRecordStatus(MyRecord myRecord) {
        return this.updateById(myRecord);
    }
}
