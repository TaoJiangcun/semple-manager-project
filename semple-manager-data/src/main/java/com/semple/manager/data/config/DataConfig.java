package com.semple.manager.data.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @ClassName DataConfig
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/23 11:42
 * @Version 1.0
 */
@Configuration
public class DataConfig {



    /***广告 操作日志保存路径 **/
    @Value("${optlog.semple.adpath}")
    public String optlogSempleAdPath;


    /***千川 操作日志保存路径 **/
    @Value("${optlog.semple.qianchuanpath}")
    public String optlogSempleQianchuanpath;


    /***广告 操作日志保存路径 **/
    @Value("${optlog.youjiaze.adpath}")
    public String optlogYoujiazeAdPath;


    /***千川 操作日志保存路径 **/
    @Value("${optlog.youjiaze.qianchuanpath}")
    public String optlogYoujiazeQianchuanpath;


    /***广告 操作日志保存路径 **/
    @Value("${optlog.boxin.adpath}")
    public String optlogBoxinAdPath;


    /***千川 操作日志保存路径 **/
    @Value("${optlog.boxin.qianchuanpath}")
    public String optlogBoxinQianchuanpath;


    /***广告 操作日志保存路径 **/
    @Value("${optlog.yunyou.adpath}")
    public String optlogYunyouAdPath;


    /***千川 操作日志保存路径 **/
    @Value("${optlog.yunyou.qianchuanpath}")
    public String optlogYunyouQianchuanpath;


    /**生成路径nginx 根地址**/
    @Value("${optlog.base.url}")
    public String optlogBaseUrl;

    /**服务器域名地址**/
    @Value("${optlog.domain}")
    public String optlogDomain;

    /***千川 工具查询 日志查询 url**/
    @Value("${ocean.qianchuan.logQueryUrl}")
    public String oceanQianchuanLogQueryUrl;


    /***千川 查询广告计划数据报表url**/
    @Value("${ocean.qianchuan.adReportUrl}")
    public String oceanQianchuanAdReportUrl;

    /***巨量广告 获取广告列表 url**/
    @Value("${ocean.ad.promotionListUrl}")
    public String oceanAdPromotionListUrl;


    /***巨量广告 获取广告列表 url**/
    @Value("${ocean.ad.projectListUrl}")
    public String oceanAdProjectListUrl;

    /***千川 查询广告计划数据报表url**/
    @Value("${ocean.ad.adReportUrl}")
    public String oceanAdAdReportUrl;


    /***千川 获取账户下计划列表（不含创意）url**/
    @Value("${ocean.qianchuan.acctAdListUrl}")
    public String oceanQianchuanAcctAdListUrl;


    /***巨量广告 工具查询 日志查询 url**/
    @Value("${ocean.ad.logQueryUrl}")
    public String oceanAdLogQueryUrl;

    /***巨量广告 查询广告计划url**/
    @Value("${ocean.ad.adPlanUrl}")
    public String oceanAdAdPlanUrl;

    /***巨量广告 批量更新广告投放时段 url**/
    @Value("${ocean.ad.batchUpdateScheduleTimeUrl}")
    public String oceanAdBatchUpdateScheduleTimeUrl;


    /***巨量千川 更新广告投放时段 url**/
    @Value("${ocean.qianchuan.updateScheduleTimeUrl}")
    public String oceanQianchuanUpdateScheduleTimeUrl;


    /***巨量千川 广告组列表获取 url**/
    @Value("${ocean.qianchuan.getCampaignListUrl}")
    public String oceanQianchuanGetCampaignListUrl;


    /***巨量千川 获取账户下创意列表 url**/
    @Value("${ocean.qianchuan.getCreativeListUrl}")
    public String oceanQianchuanGetCreativeListUrl;


    /** 巨量千川 获取全域推广列表 **/
    @Value("${ocean.qianchuan.getUniPromotionListUrl}")
    public String oceanQianchuanGetUniPromotionListUrl;


    @Value("${optlog.semple.xhs.jgpath}")
    public String xhsSempleJgPath;


    @Value("${xhs.getCampaignListUrl}")
    public String xhsGetCampaignListUrl;


    @Value("${xhs.getUnitListUrl}")
    public String xhsGetUnitListUrl;


    @Value("${xhs.getCreativityListUrl}")
    public String xhsGetCreativityListUrl;

    @Value("${xhs.getHistoryListUrl}")
    public String xhsGetHistoryListUrl;


    @Value("${xhs.refreshTokenUrl}")
    public String xhsRefreshTokenUrl;



    @Value("${ocean.benditui.projectListUrl}")
    public String oceanBendituiProjectListUrl;

    /***巨量本地推 获取广告列表 url**/
    @Value("${ocean.benditui.promotionListUrl}")
    public String oceanBendituiPromotionListUrl;

    /***巨量本地推 工具查询 日志查询 url**/
    @Value("${ocean.benditui.logQueryUrl}")
    public String oceanBendituiLogQueryUrl;


    @Value("${optlog.semple.bendituipath}")
    public String optlogSempleBendituiPath;


    @Value("${optlog.youjiaze.bendituipath}")
    public String optlogYoujiazeBendituiPath;


    /***本地推 操作日志保存路径 **/
    @Value("${optlog.boxin.bendituipath}")
    public String optlogBoxinBendituiPath;


    /***本地推 操作日志保存路径 **/
    @Value("${optlog.yunyou.bendituipath}")
    public String optlogYunyouBendituiPath;

    @Value("${optlog.semple.ip}")
    public String sempelOptIp;


    @Value("${optlog.boxin.ip}")
    public String boxinOptIp;


    @Value("${optlog.youjiaze.ip}")
    public String youjiazeOptIp;


    @Value("${optlog.yunyou.ip}")
    public String yunyouOptIp;


    @Value("${optlog.xhs.jg.ip}")
    public String xhsJgIp;

    @Value("${optlog.semple.monitorpath}")
    public String optlogSempleMonitorpath;


    @Value("${optlog.boxin.monitorpath}")
    public String optlogBoxinMonitorpath;


    @Value("${optlog.youjiaze.monitorpath}")
    public String optlogYoujiazeMonitorpath;


    @Value("${optlog.yunyou.monitorpath}")
    public String optlogYunyouMonitorpath;

    @Value("${optlog.xhs.monitorpath}")
    public String optlogXhsMonitorpath;


    @Value("${system.customer.downloadpath}")
    public String customerDownloadPath;


    @Value("${system.squid.ip.servers}")
    public String squidIpServers;


    @Value("${system.squid.agent.ips}")
    public String agentIp;


    @Value("${optlog.tx.operateionLogUrl}")
    public String txOperationLogUrl;


    @Value("${optlog.tx.monitorpath}")
    public String optlogTxMonitorpath;


    @Value("${optlog.tx.companyAuthAccounts}")
    public String txCompanyAuthAccount;

}
