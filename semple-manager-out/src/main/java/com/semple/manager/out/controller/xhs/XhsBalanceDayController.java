package com.semple.manager.out.controller.xhs;

import com.semple.manager.base.vo.req.xhs.XhsBalanceDayFeignReqVo;
import com.semple.manager.out.service.xhs.XhsBalanceDayAccountService;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2026/1/6 15:05
 * @description:
 */
@RestController
@RequestMapping("/xhs/balanceDay")
@RequiredArgsConstructor
public class XhsBalanceDayController {

    private final XhsBalanceDayAccountService xhsBalanceDayAccountService;


    /**
     * 同步数据
     * @param paramList
     * @return
     */
    @PostMapping("/syncData")
    public Result syncData(@RequestBody List<XhsBalanceDayFeignReqVo> paramList) {
        xhsBalanceDayAccountService.syncData(paramList);
        return Result.success();
    }

}
