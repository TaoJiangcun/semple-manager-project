package com.semple.manager.common.util;

import cn.hutool.core.date.DateUtil;
import com.semple.manager.common.entity.PayResultScreenshotVo;
import com.semple.manager.common.enums.ExceptionEnum;
import com.semple.manager.common.exception.OutServiceException;
import com.volcengine.tos.TOSV2;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;

import java.io.*;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

/**
 * @ClassName FreemarkeTools
 * @Description TODO
 * @Author aofaming
 * @Date 2023/12/13 10:48
 * @Version 1.0
 */
@Slf4j
public class FreemarkeTools {

    /**
     * @param
     * @return 希望生成的Image Location
     * @Description HTML转Image
     */
    @Deprecated
    public static String htmlText(Map<String, String> modelMap) {
        StringBuffer buffer = new StringBuffer();
        buffer.append(" <!DOCTYPE html> ");
        buffer.append(" <html> ");
        buffer.append(" <head> ");
        buffer.append(" <meta charset=\"utf-8\"/> ");
        buffer.append(" <title></title> ");
        buffer.append(" <style> ");
        buffer.append("  .td-list { ");
        buffer.append("     font-size: 12px;   ");
        buffer.append("     font-family:-apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', 'Helvetica Neue', Helvetica, Arial, sans-serif, 'Apple Color Emoji', 'Segoe UI Emoji', 'Segoe UI Symbol' ; ");
        buffer.append("     color: #323335; ");
        buffer.append("     padding: 12px 16px; ");
        buffer.append("     border-bottom: 1px solid #f4f4f5; ");
        buffer.append("     background-color: #fff; ");
        buffer.append("   } ");
        buffer.append("  .beiZhu {  ");
        buffer.append("     color: #969aa0; ");
        buffer.append("   } ");
        buffer.append("   .biaoTi { ");
        buffer.append("     width: 240px; ");
        buffer.append("     display: block; ");
        buffer.append("     min-width: 0; ");
        buffer.append("     margin-bottom: 2px; ");
        buffer.append("     overflow: hidden; ");
        buffer.append("     line-height: 1.5em; ");
        buffer.append("     text-overflow: ellipsis; ");
        buffer.append("     white-space: nowrap; ");
        buffer.append("     color: #323335;");
        buffer.append("     }");
        buffer.append("  .td-time{");
        buffer.append("   position: relative;");
        buffer.append("   z-index: 2;");
        buffer.append("   }");
        buffer.append(" .td-time {");
        buffer.append("   padding: 0;");
        buffer.append("   }");
        buffer.append(" .time {");
        buffer.append("    width: 160px;");
        buffer.append("    height: inherit;");
        buffer.append("    padding: 20px 24px;");
        buffer.append("    background-color: #fff;");
        buffer.append("   }");
        buffer.append(" .time::after{");
        buffer.append(" content: \" \";");
        buffer.append(" display: block;");
        buffer.append(" position: absolute;");
        buffer.append(" width: 8px;");
        buffer.append(" top: 2px;");
        buffer.append(" bottom: 2px;");
        buffer.append(" right: 0px;");
        buffer.append(" z-index: -1;");
        buffer.append(" box-shadow: 5px 0 5px #eee;");
        buffer.append(" }");
        buffer.append(" </style> ");
        buffer.append(" </head> ");
        buffer.append(" <body> ");
        buffer.append(" 	<div id=\"root\"> ");
        buffer.append(" 			  <table style=\"border-style: none;\" >	 ");
        buffer.append(" 			 <tr> ");
        buffer.append(" 				 <td class=\"td-list td-time\" style=\"width: 160px;\"> <div class=\"time\"> " + modelMap.get("transDate") + "  </div></td>");
        buffer.append(" 				 <td class=\"td-list\"  style=\"width: 240px;\"> <div class=\"biaoTi\">" + modelMap.get("agentName") + "</div>");
        buffer.append(" 			     <div class=\"beiZhu\">("+(modelMap.get("transationType").equals("加款")?"转出":"转入")+"账户ID:" + modelMap.get("agentId") + ")</div></td> ");
        buffer.append(" 			     <td class=\"td-list\" style=\"width: 240px;\"><div class=\"biaoTi\">" + modelMap.get("advertierName") + " </div>");
        buffer.append(" 				 <div class=\"beiZhu\"> ("+(modelMap.get("transationType").equals("加款")?"转入":"转出")+"账户ID: " + modelMap.get("advertierId")  + ") </div></td> ");
        buffer.append(" 			    <td class=\"td-list\"  style=\"width: 120px;\">"+modelMap.get("transationType")+"</td>");
        buffer.append(" 			    <td class=\"td-list\"  style=\"width: 130px;\">"+modelMap.get("amount")+"</td>");
        buffer.append(" 			  </tr>");
        buffer.append(" 		</table> ");
        buffer.append(" 	</div> ");
        buffer.append(" </body> ");
        buffer.append(" </html> ");
        return buffer.toString();
    }


    /**
     * @param
     * @return 希望生成的Image Location
     * @Description HTML转Image
     */
    @Deprecated
    public static String htmlText(List<Map<String, String>> modelMapList) {
        StringBuffer buffer = new StringBuffer();
        buffer.append(" <!DOCTYPE html> ");
        buffer.append(" <html> ");
        buffer.append(" <head> ");
        buffer.append(" <meta charset=\"utf-8\"/> ");
        buffer.append(" <title></title> ");
        buffer.append(" <style> ");
        buffer.append("  .td-list { ");
        buffer.append("     font-size: 12px;   ");
        buffer.append("     font-family:-apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', 'Helvetica Neue', Helvetica, Arial, sans-serif, 'Apple Color Emoji', 'Segoe UI Emoji', 'Segoe UI Symbol' ; ");
        buffer.append("     color: #323335; ");
        buffer.append("     padding: 12px 16px; ");
        buffer.append("     border-bottom: 1px solid #f4f4f5; ");
        buffer.append("     background-color: #fff; ");
        buffer.append("   } ");
        buffer.append("  .beiZhu {  ");
        buffer.append("     color: #969aa0; ");
        buffer.append("   } ");
        buffer.append("   .biaoTi { ");
        buffer.append("     width: 240px; ");
        buffer.append("     display: block; ");
        buffer.append("     min-width: 0; ");
        buffer.append("     margin-bottom: 2px; ");
        buffer.append("     overflow: hidden; ");
        buffer.append("     line-height: 1.5em; ");
        buffer.append("     text-overflow: ellipsis; ");
        buffer.append("     white-space: nowrap; ");
        buffer.append("     color: #323335;");
        buffer.append("     }");
        buffer.append("  .td-time{");
        buffer.append("   position: relative;");
        buffer.append("   z-index: 2;");
        buffer.append("   }");
        buffer.append(" .td-time {");
        buffer.append("   padding: 0;");
        buffer.append("   }");
        buffer.append(" .time {");
        buffer.append("    width: 160px;");
        buffer.append("    height: inherit;");
        buffer.append("    padding: 20px 24px;");
        buffer.append("    background-color: #fff;");
        buffer.append("   }");
        buffer.append(" .time::after{");
        buffer.append(" content: \" \";");
        buffer.append(" display: block;");
        buffer.append(" position: absolute;");
        buffer.append(" width: 8px;");
        buffer.append(" top: 2px;");
        buffer.append(" bottom: 2px;");
        buffer.append(" right: 0px;");
        buffer.append(" z-index: -1;");
        buffer.append(" box-shadow: 5px 0 5px #eee;");
        buffer.append(" }");
        buffer.append(" </style> ");
        buffer.append(" </head> ");
        buffer.append(" <body> ");
        buffer.append(" 	<div id=\"root\"> ");
        buffer.append(" 			  <table style=\"border-style: none;\" >	 ");
        for(Map<String, String> modelMap: modelMapList) {
            buffer.append(" 			 <tr> ");
            buffer.append(" 				 <td class=\"td-list td-time\" style=\"width: 160px;\"> <div class=\"time\"> " + modelMap.get("transDate") + "  </div></td>");
            buffer.append(" 				 <td class=\"td-list\"  style=\"width: 240px;\"> <div class=\"biaoTi\">" + modelMap.get("agentName") + "</div>");
            buffer.append(" 			     <div class=\"beiZhu\">(" + (modelMap.get("transationType").equals("加款") ? "转出" : "转入") + "账户ID:" + modelMap.get("agentId") + ")</div></td> ");
            buffer.append(" 			     <td class=\"td-list\" style=\"width: 240px;\"><div class=\"biaoTi\">" + modelMap.get("advertierName") + " </div>");
            buffer.append(" 				 <div class=\"beiZhu\"> (" + (modelMap.get("transationType").equals("加款") ? "转入" : "转出") + "账户ID: " + modelMap.get("advertierId") + ") </div></td> ");
            buffer.append(" 			    <td class=\"td-list\"  style=\"width: 120px;\">" + modelMap.get("transationType") + "</td>");
            buffer.append(" 			    <td class=\"td-list\"  style=\"width: 130px;\">" + modelMap.get("amount") + "</td>");
            buffer.append(" 			  </tr>");
        }
        buffer.append(" 		</table> ");
        buffer.append(" 	</div> ");
        buffer.append(" </body> ");
        buffer.append(" </html> ");
        return buffer.toString();
    }

    /**
     * @param
     * @return 希望生成的Image Location
     * @Description HTML转Image
     */
    @Deprecated
    public static String htmlTextByXhs(List<Map<String, String>> modelMapList) {
        StringBuffer buffer = new StringBuffer();
        buffer.append(" <!DOCTYPE html> ");
        buffer.append(" <html> ");
        buffer.append(" <head> ");
        buffer.append(" <meta charset=\"utf-8\"/> ");
        buffer.append(" <title></title> ");
        buffer.append(" <style> ");
        buffer.append("  .td-list { ");
        buffer.append("     font-size: 12px;   ");
        buffer.append("     font-family:-apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', 'Helvetica Neue', Helvetica, Arial, sans-serif, 'Apple Color Emoji', 'Segoe UI Emoji', 'Segoe UI Symbol' ; ");
        buffer.append("     color: #323335; ");
        buffer.append("     padding: 12px 16px; ");
        buffer.append("     border-bottom: 1px solid #f4f4f5; ");
        buffer.append("     background-color: #fff; ");
        buffer.append("   } ");
        buffer.append("  .beiZhu {  ");
        buffer.append("     color: #969aa0; ");
        buffer.append("   } ");
        buffer.append("   .biaoTi { ");
        buffer.append("     width: 240px; ");
        buffer.append("     display: block; ");
        buffer.append("     min-width: 0; ");
        buffer.append("     margin-bottom: 2px; ");
        buffer.append("     overflow: hidden; ");
        buffer.append("     line-height: 1.5em; ");
        buffer.append("     text-overflow: ellipsis; ");
        buffer.append("     white-space: nowrap; ");
        buffer.append("     color: #323335;");
        buffer.append("     }");
        buffer.append("  .td-time{");
        buffer.append("   position: relative;");
        buffer.append("   z-index: 2;");
        buffer.append("   }");
        buffer.append(" .td-time {");
        buffer.append("   padding: 0;");
        buffer.append("   }");
        buffer.append(" .mosaic {");
        buffer.append("    filter: blur(2px);");
        buffer.append("   }");
        buffer.append(" .time {");
        buffer.append("    width: 160px;");
        buffer.append("    height: inherit;");
        buffer.append("    padding: 20px 24px;");
        buffer.append("    background-color: #fff;");
        buffer.append("   }");
        buffer.append(" .time::after{");
        buffer.append(" content: \" \";");
        buffer.append(" display: block;");
        buffer.append(" position: absolute;");
        buffer.append(" width: 8px;");
        buffer.append(" top: 2px;");
        buffer.append(" bottom: 2px;");
        buffer.append(" right: 0px;");
        buffer.append(" z-index: -1;");
        buffer.append(" box-shadow: 5px 0 5px #eee;");
        buffer.append(" }");
        buffer.append(" </style> ");
        buffer.append(" </head> ");
        buffer.append(" <body> ");
        buffer.append(" 	<div id=\"root\"> ");
        buffer.append(" 			  <table style=\"border-style: none;\" >	 ");
        for (Map<String, String> modelMap : modelMapList) {
            buffer.append(" 			 <tr> ");
            buffer.append(" 				 <td class=\"td-list\" style=\"width: 130px;\">" + modelMap.get("transDay") + "  </td>");
            buffer.append(" 			    <td class=\"td-list\"  style=\"width: 60px;\">转账</td>");
            buffer.append(" 			    <td class=\"td-list\"  style=\"width: 60px;\">转账</td>");
            buffer.append(" 			    <td class=\"td-list\"  style=\"width: 60px;\">" + modelMap.get("walletType") + "</td>");
            buffer.append(" 			    <td class=\"td-list\"  style=\"width: 240px;\">" + modelMap.get("advertierId") + "</td>");
            buffer.append(" 			    <td class=\"td-list\"  style=\"width: 210px;\">" + modelMap.get("advertierName") + "</td>");
            buffer.append(" 			    <td class=\"td-list\"  style=\"width: 150px;\">" + modelMap.get("amount") + "</td>");
            //buffer.append(" 			    <td class=\"td-list mosaic\"  style=\"width: 130px;\">648.24</td>");
            buffer.append(" 				<td class=\"td-list\"  style=\"width: 200px;\">" + modelMap.get("transDate") + "</td>");
            buffer.append(" 			  </tr>");
        }
        buffer.append(" 		</table> ");
        buffer.append(" 	</div> ");
        buffer.append(" </body> ");
        buffer.append(" </html> ");
        return buffer.toString();
    }

    /**
     * html转为图片
     *
     * @param html
     * @param
     * @param outputFileName
     * @param
     * @param
     * @return
     * @throws IOException
     */
    public static String turnImage(String html, String outputFileName,
                                   String filename) {
        OutputStream os = null;
        try {
            byte[] bytes = html.getBytes();
            File filePath = new File(outputFileName);
            if (!filePath.exists()) {
                filePath.mkdirs();
            }
            os = new FileOutputStream(outputFileName.concat(File.separator).concat(filename));
            os.write(bytes, 0, bytes.length);
            os.flush();
        } catch (Exception e) {
            log.error("html保持异常，异常信息：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.TRANPIC_ERROR);
        } finally {
            if (os != null) {
                try {
                    os.close();
                } catch (Exception e) {
                    log.error("html转图片异常，异常信息：{}", ExceptionUtils.getStackTrace(e));
                    throw new OutServiceException(ExceptionEnum.TRANPIC_ERROR);
                }
            }
        }
        return outputFileName;
    }

    /**
     * 构建支付截图html
     * @param list
     * @return
     */
    public static String buildHtmlText(List<PayResultScreenshotVo> list) {
        StringBuffer buffer = new StringBuffer();
        buffer.append(" <!DOCTYPE html>  <html>  <head>  <meta charset=\"utf-8\"/>  <title></title>  <style>   .td-list {      font-size: 12px;        font-family:-apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', 'Helvetica Neue', Helvetica, Arial, sans-serif, 'Apple Color Emoji', 'Segoe UI Emoji', 'Segoe UI Symbol' ;      color: #323335;      padding: 12px 16px;      border-bottom: 1px solid #f4f4f5;      background-color: #fff;    }   .beiZhu {       color: #969aa0;    }    .biaoTi {      width: 180px;      display: block;      min-width: 0;      margin-bottom: 2px;      overflow: hidden;      line-height: 1.5em;      text-overflow: ellipsis;      white-space: nowrap;      color: #323335;     }  .td-time{   position: relative;   z-index: 2;   } .td-time {   padding: 0;   } .time {    width: 160px;    height: inherit;    padding: 12px 16px;    background-color: #fff;   }</style>  </head>  <body>  \t<div id=\"root\">  \t\t\t  <table style=\"border-style: none;\" >");
        buffer.append(" <tr>");
        buffer.append(" <td class=\"td-list\" style=\"width: 180px; background-color: #FAFAFA;\" align=\"left\">交易时间</td>");
        buffer.append(" <td class=\"td-list\" style=\"width: 100px; background-color: #FAFAFA;\" align=\"left\">交易类型</td>");
        if (list.get(0).getTranType() != 1) {
            buffer.append(" <td class=\"td-list\" style=\"width: 100px; background-color: #FAFAFA;\" align=\"left\">转出</td>");
        }
        if (list.get(0).getTranType() != 2) {
            buffer.append(" <td class=\"td-list\" style=\"width: 100px; background-color: #FAFAFA;\" align=\"left\">转入</td>");
        }
        buffer.append(" <td class=\"td-list\" style=\"width: 100px; background-color: #FAFAFA;\" align=\"left\">交易金额</td>");
        buffer.append(" <td class=\"td-list\" style=\"width: 100px; background-color: #FAFAFA;\" align=\"left\">交易状态</td>");
        buffer.append(" </tr>");
        for (PayResultScreenshotVo vo : list) {
            String tranTypeStr = vo.getTranType() == 1 ? "充值" : vo.getTranType() == 2 ? "退款" : "转账";
            buffer.append(" <tr>");

            buffer.append(" <td class=\"td-list td-time\"> <div class=\"time\" align=\"left\">" + DateUtil.formatDateTime(vo.getTranTime()) + "</div></td>");
            buffer.append(" <td class=\"td-list\" align=\"left\">" + tranTypeStr + "</td>");
            if (list.get(0).getTranType() != 1) {
                buffer.append(" <td class=\"td-list\" align=\"left\"> <div class=\"biaoTi\">" + vo.getTranOutAdvName() + "</div><div class=\"beiZhu\">" + vo.getTranOutAdvId() + "</div></td>");
            }
            if (list.get(0).getTranType() != 2) {
                buffer.append(" <td class=\"td-list\" align=\"left\"> <div class=\"biaoTi\">" + vo.getTranInAdvName() + "</div><div class=\"beiZhu\">" + vo.getTranInAdvId() + "</div></td>");
            }
            buffer.append(" <td class=\"td-list\" align=\"left\">" + vo.getAmount().setScale(2, RoundingMode.HALF_UP).toPlainString() + "</td>");
            buffer.append(" <td class=\"td-list\" align=\"left\">交易成功</td>");

            buffer.append(" </tr>");
        }
        buffer.append("</table>\t</div></body></html>");
        return buffer.toString();
    }


    /**
     * html生成图片
     * @param srcPath
     * @param destPath
     * @param tos
     * @param bucketName
     * @param objectKey
     * @param type 1:充值、退款场景  2:转账场景
     * @return
     */
    public static boolean convert(String srcPath, String destPath, TOSV2 tos, String bucketName, String objectKey, int type) {
        File file = new File(destPath);
        File parent = file.getParentFile();
        // 如果保存路径不存在，则创建路径
        if (!parent.exists()) {
            parent.mkdirs();
        }
        boolean result = true;
        try {
            Process proc = Runtime.getRuntime().exec(getCommand(srcPath, destPath, type));
            try {
                String r = null;
                BufferedReader br = new BufferedReader(new InputStreamReader(proc.getInputStream()));
                while ((r = br.readLine()) != null) {
                    log.info("job result [" + r + "]");
                }
                FileTosUploadUtil.uploadLargeFile(tos, bucketName, destPath, objectKey);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            proc.waitFor();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return result;
    }

    private static String getCommand(String htmlFilePath, String pdfFilePath, int type) {
        if (type == 1) {
            return String.format("/usr/local/bin/wkhtmltoimage --width 800 %s %s", htmlFilePath, pdfFilePath);

        }
        return String.format("/usr/local/bin/wkhtmltoimage %s %s", htmlFilePath, pdfFilePath);
    }
}
