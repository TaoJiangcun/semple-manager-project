package com.semple.manager.base.export;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.enmus.ExcelType;
import cn.afterturn.easypoi.excel.entity.params.ExcelExportEntity;
import cn.afterturn.easypoi.handler.inter.IExcelExportServer;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.ttl.TtlRunnable;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.ExportTaskRecord;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTaskStatusEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.ExportTaskRecordMapper;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.resp.ExportRespVO;
import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/1/1 15:24
 * @description: 模板类
 */
@Slf4j
@Service
public abstract class AbstractExtendStrategy implements ExportStrategy {

    @Autowired
    private ExportTaskRecordMapper exportTaskRecordMapper;;

    @Autowired
    private BaseConfig baseConfig;

    /** 分页查询每页最大数 */
    public static final Integer EXPORT_MAX_PAGESIZE = 5000;

    /**
     * 每个sheet页最大数据量
     * HSSF版每个sheet页支持最大行数65536，最大列数256
     * XSSF版每个sheet页支持最大行数1048576，最大列数16384
     * */
    private static final Integer EXPORT_SHEET_LIMIT = 500000;


    /**
     * 开始执行导出
     * @param param 查询参数
     * @param exportTypeEnum 导出类型
     * @param userId 操作人
     * @param clazz 导出数据对象类
     * @return
     */
    public Boolean executeExport(Object param, ExportTypeEnum exportTypeEnum, String userId, Class clazz, ExportSourceTypeEnum sourceTypeEnum) {
        //插入导出任务记录
        Long recordId = saveExportRecord(exportTypeEnum, userId, sourceTypeEnum);

        long start = System.currentTimeMillis() / 1000;

//        //设置子线程共享
//        ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
//        RequestContextHolder.setRequestAttributes(servletRequestAttributes,true);

        // 使用TTL包装Runnable，确保ThreadLocal值能正确传递到线程池中的子线程
        Runnable task = TtlRunnable.get(() -> {
            ExportTaskStatusEnum exportStatus = ExportTaskStatusEnum.EXPORTING_FAIL;
            String filrUrl = null;
            int total = 0;
            try {
                //生成导出excel文件
                ExportRespVO exportRespVO = startExport(param, exportTypeEnum, clazz);

                //上传excel文件到tos
                filrUrl = uploadExcel(exportRespVO.getWorkbook(), exportTypeEnum);

                total = exportRespVO.getTotal().intValue();
                exportStatus = ExportTaskStatusEnum.EXPORTING_SUCCESS;
            } catch (Exception e) {
                log.error("导出任务执行失败:{}", ExceptionUtils.getStackTrace(e));
            } finally {
                long end = System.currentTimeMillis() / 1000;
                //更新导出任务状态
                changeExportStatus(recordId, exportStatus, total, (int) (end - start), filrUrl);
            }
        });
        CompletableFuture.runAsync(task);
        return true;
    }

    /**
     * 保存导出记录
     * @param exportTypeEnum 导出类型
     * @param userId 用户id
     * @return
     */
    public Long saveExportRecord(ExportTypeEnum exportTypeEnum, String userId, ExportSourceTypeEnum sourceTypeEnum) {
        ExportTaskRecord exportTaskRecord = new ExportTaskRecord();
        exportTaskRecord.setExportType(exportTypeEnum.getType());
        exportTaskRecord.setExportStatus(ExportTaskStatusEnum.EXPORTING_IN_PROGRESS.getStatus());
        exportTaskRecord.setSourceType(sourceTypeEnum.getType());
        exportTaskRecord.setCreateBy(userId);
        exportTaskRecordMapper.insert(exportTaskRecord);
        return exportTaskRecord.getId();
    }

    /**
     * 更新导出状态
     * @param id 导出记录ID
     * @param taskStatusEnum 导出状态
     * @param total 导出记录数
     * @param second 耗时（单位秒）
     * @param url 文件url
     */
    public boolean changeExportStatus(Long id, ExportTaskStatusEnum taskStatusEnum, Integer total, Integer second, String url) {
        ExportTaskRecord exportTaskRecord = new ExportTaskRecord();
        exportTaskRecord.setId(id);
        exportTaskRecord.setExportStatus(taskStatusEnum.getStatus());
        exportTaskRecord.setTotal(total);
        exportTaskRecord.setTimeConsum(computeTimeConsum(second));
        exportTaskRecord.setFileUrl(url);
        return exportTaskRecordMapper.updateById(exportTaskRecord) > 0;
    }


    /**
     * 计算耗时
     * @param second
     * @return
     */
    private String computeTimeConsum(Integer second) {
        if (second <= 60) {
            return second + "秒";
        }
        return second / 60 + "分" + second % 60 + "秒";
    }


    /**
     * 执行具体导出过程，生成对应Workbook对象
     * @param param
     * @param exportTypeEnum
     * @return
     */
    public ExportRespVO startExport(Object param, ExportTypeEnum exportTypeEnum, Class clazz) {
        ExportParams params = new ExportParams(exportTypeEnum.getMsg(), exportTypeEnum.getMsg(), ExcelType.XSSF);

        //获取excel标头
        List<ExcelExportEntity> exportEntitieList = getExportEntities(clazz);
        //获取导出数据列表
        ExportReqVO reqVO = new ExportReqVO(1, EXPORT_MAX_PAGESIZE, JSONUtil.toJsonStr(param));
        Page<Object> exportDataPage = getExportData(reqVO);

        //返回对象
        ExportRespVO respVO = new ExportRespVO();
        respVO.setTotal(exportDataPage.getTotal());

        //设置sheet页最大数据量
        ExcelExportUtil.USE_SXSSF_LIMIT = EXPORT_SHEET_LIMIT;
        Workbook workbook = null;
        if (exportDataPage.getTotal() <= EXPORT_MAX_PAGESIZE) {
            //一次性导入
            workbook = ExcelExportUtil.exportExcel(params, exportEntitieList, exportDataPage.getRecords());
        } else {
            //分批查询导出
            exportDataPage.setRecords(null);

            //分页数（一共多少页）
            int totalPage = (int) exportDataPage.getPages();

            /*List<Object> objectList = exportDataPage.getRecords();
            for (int i = 2; i <= totalPage; i++) {
                reqVO.setPageIndex(i);
                objectList.addAll(getExportData(reqVO).getRecords());
            }*/

            workbook = ExcelExportUtil.exportBigExcel(params, exportEntitieList, new IExcelExportServer() {
                /**
                 * obj 就是下面的totalPage，限制条件
                 * page 是页数，他是在分页进行文件转换，page每次+1
                 */
                @Override
                public List<Object> selectListForExcelExport(Object obj, int page) {

                    if (page > totalPage) {
                        return null;
                    }
                    /*// fromIndex开始索引，toIndex结束索引
                    int fromIndex = (page - 1) * EXPORT_MAX_PAGESIZE;
                    int toIndex = page != totalPage ? fromIndex + EXPORT_MAX_PAGESIZE : objectList.size();
                    return objectList.subList(fromIndex, toIndex);*/

                    //分批查询然后导入，完美解决了内存占用过高的问题，百万级别数据应该都没事。
                    reqVO.setPageIndex(page);
                    return getExportData(reqVO).getRecords();
                }
            }, totalPage);
        }

        respVO.setWorkbook(workbook);
        return respVO;
    }


    /**
     * 获取导出excel标头
     * @param clazz
     * @return
     */
    private List<ExcelExportEntity> getExportEntities(Class clazz) {
        List<Field> fields = Arrays.stream(clazz.getDeclaredFields()).filter(f -> f.getAnnotation(ExcelColumn.class) != null).sorted(Comparator.comparing(x -> x.getAnnotation(ExcelColumn.class).value())).collect(Collectors.toList());

        return fields.stream().map(x -> new ExcelExportEntity(x.getAnnotation(ExcelColumn.class).title(), x.getName())).collect(Collectors.toList());
    }


    /**
     * 上传excel到tos
     * @return
     */
    public String uploadExcel(Workbook workbook, ExportTypeEnum exportTypeEnum) {

        String savePath = baseConfig.customerDownloadPath + "file/downloadfile/advAcctRecord/";
        File file = new File(savePath);
        if (!file.exists()) {
            file.mkdirs();
        }

        String saveFileName = exportTypeEnum.getMsg() + "_" + System.currentTimeMillis() + ".xlsx";
        File saveFile = new File(savePath + saveFileName);
        FileOutputStream outputStream = null;
        try {
            outputStream = new FileOutputStream(saveFile);
            workbook.write(outputStream);
            // 上传到oss
            String objectKey = "advAcctRecord".concat("/").concat(saveFileName);
            String allPath = savePath + saveFileName;
            FileTosUploadUtil.uploadLargeFile(baseConfig.tosRegion, baseConfig.tosEndpoint, baseConfig.tosBucketName, allPath, objectKey);
            return baseConfig.tosVideoBucketDomain.concat(objectKey);
        } catch (Exception e) {
            log.error("上传文件异常:", e);
            throw new BaseServiceException(ExceptionEnum.FILE_EXPORT_ERROR);
        } finally {
            try {
                outputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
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
     * 提取分页构建逻辑
     * @param sourcePage
     * @param <T>
     * @return
     */
    public <T> Page<T> buildPageVO(Page<?> sourcePage) {
        Page<T> pageVO = new Page<>(sourcePage.getCurrent(), sourcePage.getSize(), sourcePage.getTotal());
        pageVO.setPages(sourcePage.getPages());
        return pageVO;
    }

}
