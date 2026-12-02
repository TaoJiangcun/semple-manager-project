package com.semple.manager.base.advice;

import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import javax.validation.UnexpectedTypeException;
import java.util.List;


/**
 * 描述：异常统一拦截
 * 作者：aofaming
 * 日期：2023/2/22 14:00
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	/**
	 * 处理自定义的业务异常
	 *
	 * @param req HttpServletRequest
	 * @param e 自定义的业务异常
	 * @return Result<String>
	 * @author aofaming
	 * @date: 2023/2/22 14:28
	 */
	@ExceptionHandler(value = BaseServiceException.class)
	@ResponseBody
	public Result<String> assetManagerExceptionHandler(HttpServletRequest req, BaseServiceException e) {
		return Result.error(e.getCode(), e.getMessage());
	}

	/**
	 * 处理其他异常
	 *
	 * @param req HttpServletRequest
	 * @param e 自定义的业务异常
	 * @return Result<String>
	 * @author aofaming
	 * @date: 2023/2/22 14:28
	 */
	@ExceptionHandler(value = Exception.class)
	@ResponseBody
	public Result<String> exceptionHandler(HttpServletRequest req, Exception e) {
		log.error("系统异常:{}", ExceptionUtils.getStackTrace(e));
		return Result.error(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), 		ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getMsg());
	}

	/**
	 * 捕捉全局异常-统一参数校验异常
	 * @param e 统一异常类
	 * @return Result<String>
	 * @author aofaming
	 * @date: 2023/2/22 14:47
	 */
	@ExceptionHandler(value = MethodArgumentNotValidException.class)
	@ResponseBody
	public Result<String> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
		BindingResult bindingResult = e.getBindingResult();
		return buildResult(bindingResult);
	}

	/**
	 * 处理 Spring 方法参数校验异常
	 *
	 * @param e 方法参数校验异常
	 * @return Result<String>
	 */
	@ExceptionHandler(value = HandlerMethodValidationException.class)
	@ResponseBody
	public Result<String> handleHandlerMethodValidationException(HandlerMethodValidationException e) {
		return buildResult(e.getAllErrors());
	}

	/**
	 * 构建参数异常返回
	 *
	 * @param bindingResult 异常
	 * @return Result<String>
	 * @author aofaming
	 * @date: 2023/3/29 9:10
	 */
	private static Result<String> buildResult(BindingResult bindingResult) {
		StringBuilder errorMessage = new StringBuilder();
		for (FieldError fieldError : bindingResult.getFieldErrors()) {
			errorMessage.append(fieldError.getDefaultMessage()).append("!, ");
		}
		log.error(errorMessage.toString());
		return Result.error(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), errorMessage.toString());
	}

	/**
	 * 构建方法参数校验异常返回
	 *
	 * @param errors 参数校验错误列表
	 * @return Result<String>
	 */
	private static Result<String> buildResult(List<? extends MessageSourceResolvable> errors) {
		StringBuilder errorMessage = new StringBuilder();
		for (MessageSourceResolvable error : errors) {
			errorMessage.append(error.getDefaultMessage()).append("!, ");
		}
		log.error(errorMessage.toString());
		return Result.error(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), errorMessage.toString());
	}

	/**
	 * 统一参数校验-Hibernate
	 * @param e 异常信息
	 * @return Result<String>
	 * @author aofaming
	 * @date: 2023/2/22 14:48
	 */
	@ResponseBody
	@ExceptionHandler(value = BindException.class)
	public Result<String> handleBindException(BindException e) {
		BindingResult bindingResult = e.getBindingResult();
		return buildResult(bindingResult);
	}

	/**
	 * 处理UnexpectedTypeException
	 * @param e 异常信息
	 * @return Result<String>
	 * @author aofaming
	 * @date: 2023/2/22 14:48
	 */
	@ResponseBody
	@ExceptionHandler(value = UnexpectedTypeException.class)
	public Result<String> handleUnexpectedTypeException(UnexpectedTypeException e) {
		log.error(e.getMessage());
		return Result.error(ResponseExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), e.getMessage());
	}
}
