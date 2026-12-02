package com.semple.manager.base.service.tx.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.tx.TxAdvertiserAcctEditRecord;
import com.semple.manager.base.mapper.tx.TxAdvertiserAcctEditRecordMapper;
import com.semple.manager.base.service.tx.TxAdvertiserAcctEditRecordService;
import com.semple.manager.base.vo.resp.QueryAdvertiserAcctEditRecordRespVo;
import org.springframework.stereotype.Service;

/**
 * @author feilong
 * @date 2025年12月25日 18:40
 * @description
 */
@Service
public class TxAdvertiserAcctEditRecordServiceImpl extends ServiceImpl<TxAdvertiserAcctEditRecordMapper, TxAdvertiserAcctEditRecord> implements TxAdvertiserAcctEditRecordService {
    @Override
    public Page<QueryAdvertiserAcctEditRecordRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize) {
        Page<QueryAdvertiserAcctEditRecordRespVo> page = baseMapper.findPage(new Page<>(pageIndex, pageSize),corporateId);
        if (CollectionUtil.isEmpty(page.getRecords())){
            return page;
        }
        page.getRecords().forEach(x -> {
            x.setEditContent(this.removeOuterBracesSafely(x.getEditContent()));
        });
        return page;
    }
    private String removeOuterBracesSafely(String jsonString) {
        if (jsonString == null || jsonString.isEmpty()) {
            return jsonString;
        }

        // 去除首尾空格
        jsonString = jsonString.trim();

        // 检查是否以{开头并以}结尾
        if (jsonString.startsWith("{") && jsonString.endsWith("}")) {
            // 确保不是空的{}对象
            if (jsonString.length() > 2) {
                return jsonString.substring(1, jsonString.length() - 1);
            } else {
                // 如果是{}，返回空字符串
                return "";
            }
        }
        return jsonString;
    }

}
