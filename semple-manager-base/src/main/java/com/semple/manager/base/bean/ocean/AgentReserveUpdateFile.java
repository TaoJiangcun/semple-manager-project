package com.semple.manager.base.bean.ocean;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("agent_reserve_update_file")
public class AgentReserveUpdateFile extends BaseEntity{

    @TableId(type= IdType.AUTO)
    private Long id;

    //更新记录id
    private String updateRecordId;

    //文件url
    private String fileUrl;
}
