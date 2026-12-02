package com.semple.manager.common.util;

import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.entity.PayResultScreenshotVo;
import com.semple.manager.utils.util.DateUtils;
import com.volcengine.tos.TOSV2;
import com.volcengine.tos.TOSV2ClientBuilder;

import java.io.File;
import java.util.Date;
import java.util.List;

public class GenerateScreenshotUtil {


    /****
     * 生成交易截图
     * @param payResultScreenshotVoList
     * @param transactionSeq
     * @param domainName
     * @param basePath
     * @param tosVideoBucketDomain
     * @param tosEndpoint
     * @param tosRegion
     * @return
     */
    public static String generate(List<PayResultScreenshotVo> payResultScreenshotVoList, String transactionSeq,
                                  String domainName,String basePath,String tosVideoBucketDomain,String tosEndpoint,String tosRegion) {
        String day = DateUtils.dateToStr(new Date());
        String path = "transpic".concat(File.separator).concat(day);
        String allPath = basePath.concat(path);
        String filename = transactionSeq.concat(".html");
        String picName = transactionSeq.concat(".jpg");
        FreemarkeTools.turnImage(FreemarkeTools.buildHtmlText(payResultScreenshotVoList), allPath, filename);

        String timestamp = DateUtils.localDateTimeToStr(new Date(), DateUtils.DATE_DEFAULT_LONG_FORMAT);
        String objectKey = day.concat("/").concat(timestamp).concat("/").concat(picName);
        String accessKey = System.getenv("TOS_ACCESS_KEY");
        String secretKey = System.getenv("TOS_SECRET_KEY");
        String bucketName = System.getenv("TOS_BUCKET_NAME");
        TOSV2 tos = new TOSV2ClientBuilder().build(tosRegion, tosEndpoint, accessKey, secretKey);

        int type = payResultScreenshotVoList.get(0).getTranType() == 3 ? 2 : 1;
        FreemarkeTools.convert(allPath.concat(File.separator).concat(filename), allPath.concat(File.separator).concat(picName), tos, bucketName, objectKey, type);
        return tosVideoBucketDomain.concat(objectKey);
    }
}
