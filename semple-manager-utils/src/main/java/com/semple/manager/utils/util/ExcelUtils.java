package com.semple.manager.utils.util;

import cn.hutool.core.collection.CollectionUtil;
import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @filename ExcelUtils
 * @description Excel操作工具类
 * @autor aofaming
 * @date 2023/5/23 9:47
 */
@Slf4j
public class ExcelUtils {

    private static Workbook workbook;

    /**
     * 读取excel
     *
     * @param inputStream 数据流
     * @param clazz       数据对象
     * @return java.util.List<T>
     * @author aofaming
     * @date 2023/5/23 10:02
     */
    public static <T> List<T> readExcel(InputStream inputStream, Class<T> clazz) throws IOException {
        List<T> result = new ArrayList<>();
        try {
            workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);

            Field[] fields = clazz.getDeclaredFields();

            for (Row row : sheet) {
                try {
                    /** 跳过全空的行*/
                    if (isRowEmpty(row)) {
                        continue;
                    }

                    T object = clazz.newInstance();

                    for (Field field : fields) {
                        field.setAccessible(true);
                        /** 跳过没有@ExcelColumn注解的属性*/
                        if (field.getAnnotation(ExcelColumn.class) == null) {
                            continue;
                        }

                        Cell cell = row.getCell(field.getAnnotation(ExcelColumn.class).value());
                        if (cell == null) {
                            continue;
                        }

                        Object cellValue = getCellValue(cell, field.getType());
                        field.set(object, cellValue);
                    }

                    result.add(object);
                } catch (InstantiationException | IllegalAccessException | NullPointerException e) {
                    e.printStackTrace();

                }
            }
        } finally {
            if (inputStream != null) {
                inputStream.close();
            }
        }

        return result;
    }

    /**
     * 读取excel 跳过开头行 跳过全空的行
     *
     * @param inputStream 数据流
     * @param clazz       数据对象
     * @param offsetRow   跳过开头行数
     * @return java.util.List<T>
     * @author aofaming
     * @date 2023/5/23 10:02
     */
    public static <T> List<T> readExcel(InputStream inputStream, Class<T> clazz, int offsetRow) throws IOException {
        List<T> result = new ArrayList<>();
        try {
            workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);

            Field[] fields = clazz.getDeclaredFields();

            for (Row row : sheet) {
                try {
                    /** 跳过开头行 跳过全空的行*/
                    if (offsetRow-- > 0 || isRowEmpty(row)) {
                        continue;
                    }

                    T object = clazz.newInstance();

                    for (Field field : fields) {
                        field.setAccessible(true);
                        /** 跳过没有@ExcelColumn注解的属性*/
                        if (field.getAnnotation(ExcelColumn.class) == null) {
                            continue;
                        }

                        Cell cell = row.getCell(field.getAnnotation(ExcelColumn.class).value());
                        if (cell == null) {
                            continue;
                        }

                        Object cellValue = getCellValue(cell, field.getType());
                        field.set(object, cellValue);
                    }

                    result.add(object);
                } catch (InstantiationException | IllegalAccessException | NullPointerException e) {
                    e.printStackTrace();
                }
            }
        } finally {
            if (inputStream != null) {
                inputStream.close();
            }
        }

        return result;
    }

    /**
     * 功能描述 判断是否为空行
     *
     * @param row
     * @return boolean
     * @author ZhaoYuhao
     * @date 2023/5/24 9:46
     */
    private static boolean isRowEmpty(Row row) {
        if (null == row) {
            return true;
        }
        int firstCellNum = row.getFirstCellNum();   //第一个列位置
        int lastCellNum = row.getLastCellNum();     //最后一列位置
        int nullCellNum = 0;    //空列数量
        for (int c = firstCellNum; c < lastCellNum; c++) {
            Cell cell = row.getCell(c);
            if (null == cell || cell.getCellType() == CellType.BLANK) {
                nullCellNum++;
                continue;
            }
            if (cell.getCellType() == CellType.STRING) {
                String cellValue = cell.getStringCellValue().trim();
                if (StringUtils.isEmpty(cellValue)) {
                    nullCellNum++;
                }
            }
        }
        //所有列都为空
        if (nullCellNum == (lastCellNum - firstCellNum)) {
            return true;
        }
        return false;
    }

    /**
     * 功能描述 获取单元格内容
     *
     * @param cell  单元格对象
     * @param clazz 需要的值类型
     * @return java.lang.Object
     * @author ZhaoYuhao
     * @date 2023/5/24 15:25
     */
    private static Object getCellValue(Cell cell, Class clazz) {
        Object cellValue = null;
        switch (cell.getCellType()) {
            case STRING:
                cellValue = cell.getStringCellValue();
                break;
            case NUMERIC:
                /** 是否为日期类型*/
                if (DateUtil.isCellDateFormatted(cell)) {
                    cellValue = cn.hutool.core.date.DateUtil.format(cell.getLocalDateTimeCellValue(), "yyyy-MM-dd HH:mm:ss");
                } else {
                    /** poi会自动把数字转为double类型 所以要进行判断*/
                    DataFormatter dataFormatter = new DataFormatter();
                    if (clazz == String.class) {
                        cellValue = dataFormatter.formatCellValue(cell);
                    } else if (clazz == int.class || clazz == Integer.class) {
                        cellValue = Integer.valueOf(dataFormatter.formatCellValue(cell));
                    }else if(clazz == BigDecimal.class){
                        cellValue = new BigDecimal(dataFormatter.formatCellValue(cell));
                    } else {
                        cellValue = cell.getNumericCellValue();
                    }
                }
                break;
            case BOOLEAN:
                if (clazz == String.class) {
                    cellValue = String.valueOf(cell.getBooleanCellValue());
                } else {
                    cellValue = cell.getBooleanCellValue();
                }
                break;
            case FORMULA:
                cellValue = cell.getCellFormula();
                break;
            default:
                break;
        }
        return cellValue;
    }

    /**
     * 功能描述 校验表头
     *
     * @param inputStream 数据流
     * @param clazz       数据对象
     * @return boolean
     * @author ZhaoYuhao
     * @date 2023/5/24 15:30
     */
    public static boolean checkTableHead(InputStream inputStream, Class clazz) throws IOException {
        try {
            /** 获取表头行*/
            workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);
            Row titleRow = sheet.getRow(0);
            /** 遍历字段判断表头是否一致*/
            Field[] fields = clazz.getDeclaredFields();
            for (Field field : fields) {
                ExcelColumn annotation = field.getAnnotation(ExcelColumn.class);
                if (annotation != null && !annotation.title()
                        .equals(titleRow.getCell(annotation.value()).getStringCellValue())) {
                    return false;
                }
            }
        } finally {
            if (inputStream != null) {
                inputStream.close();
            }
        }
        return true;
    }

    /**
     * 写入Excel
     *
     * @param data         数据对象
     * @param fileName     文件名
     * @return void
     * @author aofaming
     * @date 2023/5/23 10:07
     */
    public static <T> void writeExcel(List<T> data, String fileName) throws IOException {
        workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet();

        Field[] fields = Arrays.stream(data.get(0).getClass().getDeclaredFields()).filter(field -> field.getAnnotation(ExcelColumn.class) != null).toArray(Field[]::new);

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < fields.length; i++) {
                headerRow.createCell(i).setCellValue(fields[i].getAnnotation(ExcelColumn.class).title());
        }

        for (int i = 0; i < data.size(); i++) {
            T object = data.get(i);
            Row row = sheet.createRow(i + 1);
            for (int j = 0; j < fields.length; j++) {
                fields[j].setAccessible(true);
                try {
                    Cell cell = row.createCell(j);
                    Object value = fields[j].get(object);
                    if (value != null) {
                        String cellValue = value.toString();
                        if (cellValue.length() > 32767) {
                            cellValue = cellValue.substring(0, 32767);
                        }
                        cell.setCellValue(cellValue);
                    }
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            }
        }

        String filePath = fileName + ".xlsx";
        workbook.write(new FileOutputStream(filePath));
//		outputStream.close();
    }


    /**
     * 写入Excel
     *
     * @param outputStream 数据流
     * @param data         数据对象
     * @return void
     * @author aofaming
     * @date 2023/5/23 10:07
     */
    public static <T> void writeExcel(List<T> data,Class clazz, OutputStream outputStream) throws IOException {
        workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet();
        List<Field> fields = Arrays.stream(clazz.getDeclaredFields()).filter(f->f.getAnnotation(ExcelColumn.class)!=null).collect(Collectors.toList());
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < fields.size(); i++) {
            headerRow.createCell(i).setCellValue(fields.get(i).getAnnotation(ExcelColumn.class).title());
        }
        for (int i = 0; i < data.size(); i++) {
            T object = data.get(i);
            Row row = sheet.createRow(i + 1);
            for (int j = 0; j < fields.size(); j++) {
                fields.get(j).setAccessible(true);
                try {
                    Cell cell = row.createCell(j);
                    Object value = fields.get(j).get(object);
                    if (value != null) {
                        cell.setCellValue(value.toString());
                    }
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            }
        }

        workbook.write(outputStream);

        outputStream.close();
    }


    /**
     * 写入excel（支持指定行背景色）
     * @param data
     * @param clazz
     * @param outputStream
     * @param <T>
     * @throws IOException
     */
    public static <T> void writeExcelWithColor(List<T> data, Class clazz, List<Integer> colorIndexList, String color, OutputStream outputStream) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet();
        List<Field> fields = Arrays.stream(clazz.getDeclaredFields())
                .filter(f -> f.getAnnotation(ExcelColumn.class) != null)
                .collect(Collectors.toList());

        // 创建表头行
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < fields.size(); i++) {
            headerRow.createCell(i).setCellValue(fields.get(i).getAnnotation(ExcelColumn.class).title());
        }

        // 定义自定义颜色 #E4EFFF
        byte[] rgb = new byte[]{
                (byte) Integer.parseInt(color.substring(1, 3), 16), // R
                (byte) Integer.parseInt(color.substring(3, 5), 16), // G
                (byte) Integer.parseInt(color.substring(5, 7), 16)  // B
        };
        XSSFColor customColor = new XSSFColor(rgb, null);

        // 创建数据行并设置背景色
        for (int i = 0; i < data.size(); i++) {
            T object = data.get(i);
            Row row = sheet.createRow(i + 1);
            CellStyle style = workbook.createCellStyle();

            //背景色换行
            if (CollectionUtil.isNotEmpty(colorIndexList) && colorIndexList.contains(i)) {
                // 创建背景色样式

                ((XSSFCellStyle) style).setFillForegroundColor(customColor); // 设置自定义背景色
                style.setFillPattern(FillPatternType.SOLID_FOREGROUND); // 设置填充模式
            }

            for (int j = 0; j < fields.size(); j++) {
                fields.get(j).setAccessible(true);
                try {
                    Cell cell = row.createCell(j);
                    Object value = fields.get(j).get(object);
                    if (value != null) {
                        cell.setCellValue(value.toString());
                    }
                    cell.setCellStyle(style); // 应用背景色样式
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            }
        }

        workbook.write(outputStream);
        outputStream.close();
    }

    /**
     * 写入Excel（跳过指定字段）
     *
     * @param outputStream 数据流
     * @param data         数据对象
     * @return void
     * @author aofaming
     * @date 2023/5/23 10:07
     */
    public static <T> void writeExcelWithIngore(List<T> data, Class clazz, OutputStream outputStream, List<String> excludeFields) throws IOException {
        workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet();

        // 过滤掉没有@ExcelColumn注解和被排除的字段
        List<Field> fields = Arrays.stream(clazz.getDeclaredFields())
                .filter(f -> f.getAnnotation(ExcelColumn.class) != null)
                .filter(f -> !excludeFields.contains(f.getName()))
                .collect(Collectors.toList());

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < fields.size(); i++) {
            headerRow.createCell(i).setCellValue(fields.get(i).getAnnotation(ExcelColumn.class).title());
        }
        for (int i = 0; i < data.size(); i++) {
            T object = data.get(i);
            Row row = sheet.createRow(i + 1);
            for (int j = 0; j < fields.size(); j++) {
                fields.get(j).setAccessible(true);
                try {
                    Cell cell = row.createCell(j);
                    Object value = fields.get(j).get(object);
                    if (value != null) {
                        cell.setCellValue(value.toString());
                    }
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            }
        }

        workbook.write(outputStream);

        outputStream.close();
    }



    /****
     *  写入excel
     * @author aofaming
     * @date 2024/4/16 15:38
     * @param data
     * @param fileName

     */
    public static <T> String writeExcel(Map<String, List<T>> data, Class clazz, String fileName) throws IOException {
        workbook = new XSSFWorkbook();
        if (CollectionUtils.isEmpty(data)) {
            Sheet sheet = workbook.createSheet();
            Field[] fields = clazz.getDeclaredFields();

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < fields.length; i++) {
                headerRow.createCell(i).setCellValue(fields[i].getAnnotation(ExcelColumn.class).title());
            }
            String filePath = fileName + ".xlsx";
            workbook.write(new FileOutputStream(filePath));

            return filePath;
        } else {
            data.forEach((key, value) -> {
                Sheet sheet = workbook.createSheet(key);

                Field[] fields = value.get(0).getClass().getDeclaredFields();

                Row headerRow = sheet.createRow(0);
                for (int i = 0; i < fields.length; i++) {
                    headerRow.createCell(i).setCellValue(fields[i].getAnnotation(ExcelColumn.class).title());
                }
                for (int i = 0; i < value.size(); i++) {
                    T object = value.get(i);
                    Row row = sheet.createRow(i + 1);
                    for (int j = 0; j < fields.length; j++) {
                        fields[j].setAccessible(true);
                        try {
                            Cell cell = row.createCell(j);
                            Object v = fields[j].get(object);
                            if (v != null) {
                                cell.setCellValue(v.toString());
                            }
                        } catch (IllegalAccessException e) {
                            e.printStackTrace();
                        }
                    }
                }
            });

            String filePath = fileName + ".xlsx";
            workbook.write(new FileOutputStream(filePath));

            return filePath;
        }
    }

    /**
     * 创建excel
     *
     * @param lists     数据集合
     * @param sheetName sheet页名称
     * @param sheets    sheet页对象
     * @param clazz     传入对象的类型
     * @return org.apache.poi.ss.usermodel.Workbook
     * @author Jarvis
     * @date 2023/5/6 10:18
     */
    public static <E> Workbook createXlsx(List<E> lists, String sheetName, HSSFWorkbook sheets, Class clazz)
            throws Exception {

        // 创建sheet页
        HSSFSheet weWokSheet = sheets.createSheet(sheetName);
        // 剔除serialVersionUID

        Field[] declaredFields = clazz.getDeclaredFields();
        List<Field> fields = Arrays.stream(declaredFields).filter(a -> !a.getName().equals("serialVersionUID"))
                .collect(Collectors.toList());
        //创建第二行表头
        HSSFRow row2 = weWokSheet.createRow(0);
        for (int i = 0; i < fields.size(); i++) {
            fields.get(i).setAccessible(true);
            ExcelField annotation = fields.get(i).getAnnotation(ExcelField.class);
            String value = annotation.value();
            row2.createCell(i).setCellValue(value);
        }
        // 将数据插入
        for (int i = 0; i < lists.size(); i++) {
            HSSFRow row = weWokSheet.createRow(i + 1);
            E object = lists.get(i);
            for (int n = 0; n < fields.size(); n++) {
                fields.get(n).setAccessible(true);
                String fieldsValue = null;
                try {
                    if (fields.get(n).get(object) instanceof String) {
                        fieldsValue = (String) fields.get(n).get(object);
                    } else if (fields.get(n).get(object) instanceof Date) {
                        Date date = (Date) fields.get(n).get(object);
                        fieldsValue = DateUtils.dateToStr(date, DateUtils.DATETIME_FORMAT);
                    }
                } catch (IllegalAccessException e) {
//					log.error("导出数据失败，错误信息为:{}", ExceptionUtils.getStackTrace(e));
                    throw new Exception("导出数据失败");
                }
                row.createCell(n).setCellValue(fieldsValue);
            }
        }
        return sheets;
    }

}
