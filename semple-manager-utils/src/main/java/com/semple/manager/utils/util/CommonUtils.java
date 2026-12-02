package com.semple.manager.utils.util;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * @author zengzhewen
 * @date 2025/8/5 14:38
 * @description: 公共工具包
 */
@Slf4j
public class CommonUtils {

    /**
     * 校验对象属性为空
     * @param objList
     * @param skipFields 跳过检测字段
     * @return true：存在为空  false:不存在为空
     * @throws IllegalAccessException
     */
    public static <T> boolean hasNullFields(List<T> objList, List<String> skipFields) {
        if (CollectionUtil.isEmpty(objList)) {
            return true;
        }

        try {

            for (Object obj : objList) {
                Class<?> clazz = obj.getClass();
                Field[] fields = clazz.getDeclaredFields();
                for (Field field : fields) {

                    // 跳过指定字段
                    if (CollectionUtil.isNotEmpty(skipFields) && skipFields.contains(field.getName())) {
                        continue;
                    }

                    field.setAccessible(true); // 允许访问私有字段

                    Object value = field.get(obj);

                    if (value == null) {
                        return true;
                    }

                    // 额外检查字符串是否为空
                    if (value instanceof String && ((String) value).isEmpty()) {
                        return true;
                    }
                }

            }
        } catch (IllegalAccessException e) {
            return true;
        }
        return false;
    }


    /**
     * 对齐字符串，使其与固定字符串"复算总额:"长度一致（不考虑符号宽度）
     * @param fixedLength 最大长度 str.length()
     * @param text 需要对齐的文本
     * @return 对齐后的字符串
     */
    public static String alignWithFixedText(int fixedLength, String text) {

        // 计算文本的视觉长度（中文算2，英文算1）
        int visualLength = calculateVisualLength(text);

        // 计算需要补充的视觉空格数量
        int visualSpacesToAdd = fixedLength * 2 - visualLength;

        // 如果已经足够或更长，直接返回原文本
        if (visualSpacesToAdd <= 0) {
            return text;
        }

        // 生成全角空格（视觉宽度为2）
        return text + StringUtils.repeat("　", visualSpacesToAdd / 2)
                + (visualSpacesToAdd % 2 == 1 ? " " : "");
    }

    /**
     * 计算字符串的视觉长度（中文算2，英文算1）
     */
    private static int calculateVisualLength(String text) {
        int length = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            // 判断是否为中文字符
            if (c >= '\u4e00' && c <= '\u9fa5') {
                length += 2;
            } else {
                length += 1;
            }
        }
        return length;
    }

    /**
     * 计算两个BigDecimal数值的百分比
     * @param numerator 分子
     * @param denominator 分母
     * @param scale 保留小数位数
     * @return 百分比值（以100为基数）
     */
    public static BigDecimal calculatePercentage(BigDecimal numerator, BigDecimal denominator, int scale) {
        if (numerator == null || denominator == null) {
            return BigDecimal.ZERO;
        }

        //分母为0
        if (denominator.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        // 计算百分比: (分子 / 分母) * 100
        return numerator.divide(denominator, scale + 2, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(scale, RoundingMode.HALF_UP);
    }

    /**
     * 计算两个日期之间的天数，包括起始和结束日期
     *
     * @param startDate 起始日期字符串
     * @param endDate   结束日期字符串
     * @param pattern   日期格式，默认为 "yyyy-MM-dd"
     * @return 包含起始和结束日期的总天数
     */
    public static long calculateDaysBetween(String startDate, String endDate, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern != null ? pattern : "yyyy-MM-dd");

        LocalDate start = LocalDate.parse(startDate, formatter);
        LocalDate end = LocalDate.parse(endDate, formatter);

        // 计算两个日期之间的天数差，并加上1以包含起始和结束日期
        return ChronoUnit.DAYS.between(start, end) + 1;
    }


    /**
     * 获取指定页的数据
     *
     * @param list 要分页的列表
     * @param page 页码（从1开始）
     * @param size 每页的大小
     * @return 指定页的数据
     */
    public static <T> List<T> pageByList(List<T> list, int page, int size) {
        if (CollectionUtil.isEmpty(list) || size <= 0 || page <= 0) {
            return Collections.EMPTY_LIST;
        }

        int totalSize = list.size();
        int totalPages = (int) Math.ceil((double) totalSize / size);

        if (page > totalPages) {
            return Collections.EMPTY_LIST;
        }

        int start = (page - 1) * size;
        int end = Math.min(start + size, totalSize);

        return list.subList(start, end);

//        int pageSize = 5000;
//
//        int totalPages = (int) Math.ceil((double) list.size() / pageSize);
//        List<PlatformTransferDetaillBean> pageList = null;
//        for (int i = 1; i <= totalPages; i++) {
//            pageList = pageByList(list, i, pageSize);
//            platformTransferDetailMapper.saveBatchs(pageList);
//        }

    }


    /**
     * 分批读取和处理Excel数据
     * @param reader Excel读取器
     * @param clazz 数据类
     * @param consumer 处理函数
     * @param <T> 数据类型
     */
    public static <T> void readAndProcessInBatches(ExcelReader reader, Class<T> clazz, java.util.function.Consumer<List<T>> consumer) {
        int batchSize = 3000; // 每批处理1000条记录
        int startRow = 0;

        while (true) {
            List<T> batchData = reader.read(0, startRow, startRow + batchSize, clazz);
            if (CollectionUtil.isEmpty(batchData)) {
                break;
            }

            try {
                // 处理这一批数据
                consumer.accept(batchData);

                // 释放内存
                batchData.clear();

                // 强制垃圾回收（可选）
                if (startRow % batchSize == 0) {
                    System.gc();
                }

            } catch (Exception e) {
                log.error("处理第{}到{}行数据时发生错误", startRow, startRow + batchSize, e);
                throw e;
            }

            startRow += batchSize + 1;
        }
    }


    /**
     * 分批读取大型Excel文件
     * @param filePath 文件路径
     * @param sheetIndex sheet索引
     * @param clazz 数据类
     * @param consumer 处理函数
     * @param <T> 数据类型
     */
    public static <T> void readLargeExcelFile(String filePath, int sheetIndex, Class<T> clazz,
                                              java.util.function.Consumer<List<T>> consumer) {
        int batchSize = 5000;
        List<List<Object>> batchData = new ArrayList<>(batchSize);

        ExcelUtil.readBySax(filePath, sheetIndex, (sheet, rowIndex, rowList) -> {
            if (rowIndex > 0) { // 跳过标题行
                try {
                    batchData.add(rowList);

                    // 达到批次大小时处理
                    if (batchData.size() >= batchSize) {
                        List<T> convertedData = convertRowListToEntityList(batchData, clazz);
                        consumer.accept(convertedData);
                        batchData.clear();
                        // 可选的垃圾回收调用
                        if (rowIndex % 10000 == 0) {
                            System.gc();
                        }
                    }
                } catch (Exception e) {
                    log.error("解析第{}行数据时出错", rowIndex, e);
                }
            }
        });

        // 处理剩余数据
        if (!batchData.isEmpty()) {
            List<T> convertedData = convertRowListToEntityList(batchData, clazz);
            consumer.accept(convertedData);
            batchData.clear();
        }
    }

    /**
     * 将行数据列表转换为实体对象列表
     * @param rowList 行数据列表
     * @param clazz 实体类
     * @param <T> 实体类型
     * @return 实体对象列表
     */
    private static <T> List<T> convertRowListToEntityList(List<List<Object>> rowList, Class<T> clazz) {
        List<T> result = new ArrayList<>();
        try {
            for (List<Object> rowData : rowList) {
                T entity = convertRowDataToEntity(rowData, clazz);
                if (entity != null) {
                    result.add(entity);
                }
            }
        } catch (Exception e) {
            log.error("行数据转换为实体对象失败", e);
        }
        return result;
    }

    /**
     * 将单行数据转换为实体对象
     * @param rowData 行数据
     * @param clazz 实体类
     * @param <T> 实体类型
     * @return 实体对象
     */
    private static <T> T convertRowDataToEntity(List<Object> rowData, Class<T> clazz) {
        try {
            T instance = clazz.newInstance();
            Field[] fields = clazz.getDeclaredFields();

            for (int i = 0; i < Math.min(fields.length, rowData.size()); i++) {
                Field field = fields[i];
                field.setAccessible(true);

                Object cellValue = rowData.get(i);
                if (cellValue != null) {
                    // 类型转换
                    if (field.getType() == String.class) {
                        field.set(instance, String.valueOf(cellValue));
                    } else if (field.getType() == BigDecimal.class) {
                        field.set(instance, new BigDecimal(String.valueOf(cellValue)));
                    }
                    // 可根据需要添加更多类型转换
                }
            }
            return instance;
        } catch (Exception e) {
            log.error("行数据转换为实体对象失败", e);
            return null;
        }
    }


    /**
     * 压缩字符串
     */
    public static byte[] compressString(String str) throws IOException {
        if (str == null || str.length() == 0) {
            return null;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(out)) {
            gzip.write(str.getBytes("UTF-8"));
        }
        return out.toByteArray();
    }

    /**
     * 解压字符串
     */
    public static String decompressString(byte[] compressed) throws IOException {
        if (compressed == null || compressed.length == 0) {
            return null;
        }
        ByteArrayInputStream in = new ByteArrayInputStream(compressed);
        try (GZIPInputStream gzip = new GZIPInputStream(in)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int len;
            while ((len = gzip.read(buffer)) > 0) {
                out.write(buffer, 0, len);
            }
            return out.toString("UTF-8");
        }
    }


    /**
     * 获取周期的日期范围
     * @param type 今日:0  昨日:1  前七日:2  本周:3  本月:4
     * @return
     */
    public static List<String> dateRange(Integer type) {
        List<String> list = new ArrayList<>();

        Date today = new Date();
        switch (type) {
            case 0:
                //今天
                list.add(DateUtil.today());
                list.add(DateUtil.today());
                break;
            case 1:
                //昨天
                list.add(DateUtil.formatDate(DateUtil.offsetDay(today, -1)));
                list.add(DateUtil.formatDate(DateUtil.offsetDay(today, -1)));
                break;
            case 2:
                //前七日第1天和最后一天
                list.add(DateUtil.formatDate(DateUtil.offsetDay(today, -7)));
                list.add(DateUtil.formatDate(DateUtil.offsetDay(today, -1)));
                break;
            case 3:
                // 本周第一天和最后一天
                list.add(DateUtil.formatDate(DateUtil.beginOfWeek(today)));
                list.add(DateUtil.formatDate(today));
                break;
            case 4:
                // 本月第一天和最后一天
                list.add(DateUtil.formatDate(DateUtil.beginOfMonth(today)));
                list.add(DateUtil.formatDate(today));
                break;
            default:
                break;
        }
        return list;
    }

    /**
     * 统一用中文括号
     *
     * @param input
     * @return
     */
    public static String convertChineseBracketsToEnglish(String input) {
        if (org.apache.commons.lang3.StringUtils.isBlank(input)) {
            return input;
        }
        return input.replace('（', '(').replace('）', ')');
    }

    public static List<String> convertChineseBracketsToEnglish(List<String> inputs) {
        if (CollectionUtils.isEmpty(inputs)) {
            return Collections.EMPTY_LIST;
        }
        return inputs.stream().map(x ->convertChineseBracketsToEnglish(x)).collect(Collectors.toList());
    }

}
