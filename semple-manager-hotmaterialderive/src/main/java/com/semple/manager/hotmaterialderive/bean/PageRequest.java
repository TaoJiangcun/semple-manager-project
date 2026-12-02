package com.semple.manager.hotmaterialderive.bean;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.domain
 *
 * @author feilong
 * @version JDK 8
 * @className PageRequest
 * @date 2024/7/10
 * @description TODO
 */
@AllArgsConstructor
@Data
public class PageRequest implements Serializable {
    private Integer pageIndex;
    private Integer pageSize;
}
