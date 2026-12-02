package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.util.List;

/**
 * @author feilong
 * @date 2025年12月01日 16:09
 * @description
 */
@Data
public class TxGetIllegalComplaintPageRespVo {

  List<TxGetIllegalComplaintRespVo> list;
  private Boolean hasMore;
}
