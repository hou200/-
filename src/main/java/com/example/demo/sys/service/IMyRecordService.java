package com.example.demo.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.sys.entity.MyRecord;

import java.util.List;

/**
 * <p>
 * 我的借阅记录 服务类
 * </p>
 *
 * @author xumj
 * @since 2025-09-02
 */
public interface IMyRecordService extends IService<MyRecord> {

    /**
     * 根据用户ID查询借阅记录
     * @param userId 用户ID
     * @return 借阅记录列表
     */
    List<MyRecord> getMyRecordsByUserId(Integer userId);

    /**
     * 添加借阅记录
     * @param myRecord 借阅记录
     * @return 是否成功
     */
    boolean addMyRecord(MyRecord myRecord);

    /**
     * 更新借阅记录状态
     * @param myRecord 借阅记录
     * @return 是否成功
     */
    boolean updateMyRecordStatus(MyRecord myRecord);
}
