package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * packageName com.semple.manager.out.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className FeiShuUserInfoRespVo
 * @date 2024/7/17
 * @description TODO
 */
@Data
public class FeiShuUserInfoRespVo implements Serializable {
    private String openID;
    private String name;
    private String email;
    private String mobile;
    private String avatarUrl;
    private String gender;
    private List<String> deptIdList;
    private String leaderOpenID;
}
