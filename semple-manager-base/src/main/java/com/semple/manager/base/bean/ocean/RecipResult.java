package com.semple.manager.base.bean.ocean;

import com.semple.manager.base.utils.enums.RecipExceptionEnum;
import com.semple.manager.utils.util.GlobalConstant;
import lombok.Data;

import java.util.Objects;

@Data
public class RecipResult<T> {
    private Integer code;
    private String msg;
    private T data;

    public static RecipResult<String> success() {
        RecipResult<String> result = new RecipResult<>();
        result.setCode(RecipExceptionEnum.SUCCESS.getCode());
        result.setMsg(RecipExceptionEnum.SUCCESS.getMsg());
        return result;
    }

    public static <T> RecipResult<T> success(T data) {
        RecipResult<T> result = new RecipResult<>();
        result.setCode(RecipExceptionEnum.SUCCESS.getCode());
        result.setMsg(RecipExceptionEnum.SUCCESS.getMsg());
        result.setData(data);
        return result;
    }

    public static <T> RecipResult<T> error(Integer code, String msg) {
        RecipResult<T> result = new RecipResult<>();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }

    public static <T> RecipResult<T> error(String msg) {
        RecipResult<T> result = new RecipResult<>();
        result.setCode(RecipExceptionEnum.INTERNAL_SERVER_ERROR.getCode());
        result.setMsg(msg);
        return result;
    }

    public static <T> RecipResult<T> error() {
        RecipResult<T> result = new RecipResult<>();
        result.setCode(RecipExceptionEnum.INTERNAL_SERVER_ERROR.getCode());
        result.setMsg(RecipExceptionEnum.INTERNAL_SERVER_ERROR.getMsg());
        return result;
    }


    /**
     * 简化调用方判断
     * @return true/false
     * @author liufeihua
     * @date 2022/6/20 17:58
     */
    public boolean successful() {
        return Objects.equals(this.code, GlobalConstant.RESULT_CODE_SUCC);
    }

    /**
     * 简化调用方判断
     * @return true/false
     * @author liufeihua
     * @date 2022/6/20 17:58
     */
    public boolean fail() {
        return !Objects.equals(this.code, GlobalConstant.RESULT_CODE_SUCC);
    }

}
