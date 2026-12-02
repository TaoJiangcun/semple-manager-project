package com.semple.manager.base.vo.req;

import com.semple.manager.out.vo.req.GetApprovalInstanceStatusReqVo;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName GetApprovalInstanceStatusReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/12/2 11:26
 * @Version 1.0
 */
@Data
public class GetApprovalStatusReqVo implements Serializable {


    List<GetApprovalInstanceStatusReqVo> getApprovalList;
}
