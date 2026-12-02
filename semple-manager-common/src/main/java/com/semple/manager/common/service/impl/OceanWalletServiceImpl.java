package com.semple.manager.common.service.impl;

import com.semple.common.core.constants.enums.BillType;
import com.semple.common.core.constants.enums.CapitalType;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.UpdateTransSuccessRespVo;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.entity.PayResultScreenshotVo;
import com.semple.manager.common.entity.PayeeTransferAmoutDetail;
import com.semple.manager.common.entity.RemitterCapitalDetail;
import com.semple.manager.common.entity.WalletCanTransferResultBean;
import com.semple.manager.common.enums.ExceptionEnum;
import com.semple.manager.common.exception.OutServiceException;
import com.semple.manager.common.service.OceanWalletService;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.manager.common.util.GenerateScreenshotUtil;
import com.semple.manager.common.util.ReturnPointUtil;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.common.util.WalletTransferAllocator;
import com.semple.manager.data.vo.req.QueryWalletInfoListReqVo;
import com.semple.manager.feign.base.WalletTransRecordFeginService;
import com.semple.manager.out.vo.resp.OceanWalletAccountRelationRespVo;
import com.semple.manager.out.vo.resp.OceanWalletIdListRespVo;
import com.semple.manager.out.vo.resp.OceanWalletInfoRespVo;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author feilong
 * @date 2025年03月04日 10:47
 * @description
 */
@Slf4j
@Service
public class OceanWalletServiceImpl implements OceanWalletService {
    @Autowired
    private BaseConfig baseConfig;

    @Autowired
    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;

    @Autowired
    private WalletTransRecordFeginService walletTransRecordFeginService;


    @Autowired
    private WxSaasService wxSaasService;

    @Override
    public OceanWalletIdListRespVo getWalletIdList(String accessToken, String accountId, String accountType) {
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        header.put("Content-Type", "application/json");
        String url = baseConfig.getOceanWalletIdsUrl + "?account_id=" + accountId + "&account_type=" + accountType;
        try {
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0 && message.equals("OK")) {
                JSONObject data = resultJson.getJSONObject("data");
                OceanWalletIdListRespVo olidList = new OceanWalletIdListRespVo();
                olidList.setMainWalletId(data.getLong("main_wallet_id"));
                List<Object> subWalletIds = data.getJSONArray("sub_wallet_ids").toList();
                List<Long> subWalletIdList = new ArrayList<>();
                for (Object subWalletId : subWalletIds) {
                    subWalletIdList.add(Long.valueOf(subWalletId.toString()));
                }
                olidList.setSubWalletIds(subWalletIdList);
                return olidList;
            }
        } catch (Exception e) {
            log.error("共享钱包获取子钱包列表失败{}", e.getMessage());
        }
        return null;
    }

    @Override
    public List<OceanWalletInfoRespVo> getWalletInfoList(QueryWalletInfoListReqVo queryWalletInfoListReqVo) {
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", queryWalletInfoListReqVo.getAccessToken());
        header.put("Content-Type", "application/json");
        String url = baseConfig.getOceanWalletInfoUrl + "?account_id=" + queryWalletInfoListReqVo.getAccountId() + "&account_type=" + queryWalletInfoListReqVo.getAccountType() + "&wallet_id_list=" + JsonUtils.toJson(queryWalletInfoListReqVo.getWalletIdList());
        try {
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0 && message.equals("OK")) {
                JSONObject data = resultJson.getJSONObject("data");
                JSONArray walletInfos = data.getJSONArray("wallet_info");
                if (walletInfos == null) {
                    return Collections.emptyList();
                }
                List<OceanWalletInfoRespVo> oceanWalletInfoRespVoList = new ArrayList<>();
                for (Object walletInfo : walletInfos) {
                    JSONObject walletInfoJson = (JSONObject) walletInfo;
                    Long subWalletId = walletInfoJson.getLong("wallet_id");
                    String subWalletName = walletInfoJson.getJSONObject("common_wallet_info").getString("wallet_name");
                    String createTime = walletInfoJson.getJSONObject("common_wallet_info").getString("create_time");
                    Long mainWalletId = walletInfoJson.getJSONObject("sub_wallet_info").getLong("main_wallet_id");
                    JSONArray accountPlatformListJson = walletInfoJson.getJSONObject("sub_wallet_info").getJSONObject("sub_shared_range").getJSONArray("account_platform_list");
                    List<String> accountPlatformList = new ArrayList<>();
                    for (Object accountPlatform : accountPlatformListJson) {
                        accountPlatformList.add(accountPlatform.toString());
                    }
                    OceanWalletInfoRespVo oceanWalletInfoRespVo = new OceanWalletInfoRespVo();
                    oceanWalletInfoRespVo.setSubWalletId(subWalletId);
                    oceanWalletInfoRespVo.setSubWalletName(subWalletName);
                    oceanWalletInfoRespVo.setMainWalletId(mainWalletId);
                    oceanWalletInfoRespVo.setAccountPlatformList(accountPlatformList);
                    oceanWalletInfoRespVo.setCreateTime(createTime);
                    oceanWalletInfoRespVoList.add(oceanWalletInfoRespVo);
                }
                return oceanWalletInfoRespVoList;
            }
        } catch (Exception e) {
            log.error("共享钱包批量查询钱包信息失败{}", e.getMessage());
        }
        return Collections.emptyList();
    }

    @Override
    public OceanWalletInfoRespVo getMainWalletInfo(String accessToken, String accountId, String accountType, Long mainWalletId) {
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        header.put("Content-Type", "application/json");
        String url = baseConfig.getOceanMainWalletInfoUrl + "?account_id=" + accountId + "&account_type=" + accountType + "&main_wallet_id=" + mainWalletId;
        try {
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0 && message.equals("OK")) {
                JSONObject data = resultJson.getJSONObject("data");
                JSONObject walletInfo = data.getJSONObject("main_wallet_info");
                if (walletInfo == null) {
                    return null;
                }
                OceanWalletInfoRespVo oceanWalletInfoRespVo = new OceanWalletInfoRespVo();
                oceanWalletInfoRespVo.setMainWalletId(walletInfo.getLong("main_wallet_id"));
                oceanWalletInfoRespVo.setSubWalletName(walletInfo.getString("wallet_name"));
                return oceanWalletInfoRespVo;
            }
        } catch (Exception e) {
            log.error("共享钱包批量查询钱包信息失败{}", e.getMessage());
        }
        return null;
    }

    @Override
    public List<OceanWalletAccountRelationRespVo> getWalletAccountRelationList(String accessToken, String accountId, String accountType,
                                                                               Long walletId) {
        int page = 1;
        int pageSize = 50;
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        header.put("Content-Type", "application/json");
        List<OceanWalletAccountRelationRespVo> oceanWalletAccountRelationRespVoList = new ArrayList<>();
        while (true) {
            String url = baseConfig.getOceanWalletRelationUrl + "?account_id=" + accountId + "&account_type="
                    + accountType + "&shared_wallet_id=" + walletId + "&page=" + page + "&page_size=" + pageSize;
            try {
                String result = HttpClientUtils.doGet(url, header);
                JSONObject resultJson = new JSONObject(result);
                int code = resultJson.getInt("code");
                String message = resultJson.getString("message");
                if (code == 0 && message.equals("OK")) {
                    JSONObject data = resultJson.getJSONObject("data");
                    JSONArray results = data.getJSONArray("results");
                    JSONObject pageInfo = data.getJSONObject("page_info");
                    if (results == null) {
                        break;
                    }
                    for (Object o : results) {
                        OceanWalletAccountRelationRespVo oceanWalletAccountRelationRespVo = new OceanWalletAccountRelationRespVo();
                        JSONObject oJ = (JSONObject) o;
                        oceanWalletAccountRelationRespVo.setAdvId(oJ.getLong("advId"));
                        oceanWalletAccountRelationRespVo.setWalletId(oJ.getLong("walletId"));
                        oceanWalletAccountRelationRespVoList.add(oceanWalletAccountRelationRespVo);
                    }
                    if (pageInfo.getInt("total_page") == page - 1) {
                        break;
                    }
                    page++;
                } else {
                    break;
                }
            } catch (Exception e) {
                log.error("共享钱包批量查询钱包信息失败{}", e.getMessage());
                return oceanWalletAccountRelationRespVoList;
            }
        }
        return oceanWalletAccountRelationRespVoList;
    }

    @Override
    public List<WalletCanTransferResultBean> queryCanTransferBlance(String accessToken, Long accountId, Long mainWalletId, List<Long> subWalletList, String transferDirection,
                                                                    int retryCount, String groupName,
                                                                    String custName, Long corporateId, String responsOpenUserId, TransferTypeEnum typeEnum, String roomConversationId, String guid, List<String> atList, String clientIp) {
        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("Access-Token", accessToken);
        try {
            String url = baseConfig.getWalletTransferCanTransferBalanceUrl + "?biz_request_no=" + UUidUtil.getUUid() + "&account_id=" + accountId + "&account_type=AGENT"
                    + "&main_wallet_id=" + mainWalletId + "&sub_wallet_list=" + JsonUtils.toJson(subWalletList) + "&transfer_direction=" + transferDirection;
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray canTransferArray = dataJson.getJSONArray("can_transfer_detail_list");
                List<WalletCanTransferResultBean> walletCanTransferResultList = new ArrayList<>(canTransferArray.length());
                for (int i = 0; i < canTransferArray.length(); i++) {
                    WalletCanTransferResultBean walletCanTransferResultBean = new WalletCanTransferResultBean();
                    JSONObject canTransferJson = canTransferArray.getJSONObject(i);
                    BigDecimal nonBrandMaxTransferBalance = canTransferJson.getBigDecimal("non_brand_max_transfer_balance").divide(new BigDecimal(100));
                    walletCanTransferResultBean.setNonBrandMaxTransferBalance(nonBrandMaxTransferBalance);
                    JSONArray payeeTransferAmountDetailArray = canTransferJson.getJSONArray("payee_transfer_amount_detail_list");
                    JSONArray remitterCapitalDetailArray = canTransferJson.getJSONArray("remitter_capital_detail_list");
                    Long remitterWalletId = canTransferJson.getLong("remitter_wallet_id");

                    List<Map<String, PayeeTransferAmoutDetail>> payeeTransferAmountDetailList = new ArrayList<>();
                    //解析加款方
                    for (int j = 0; j < payeeTransferAmountDetailArray.length(); j++) {
                        Long payeeWalletId = payeeTransferAmountDetailArray.getJSONObject(j).getLong("payee_wallet_id");
                        Map<String, PayeeTransferAmoutDetail> payeeTransferAmoutDetailMap = new HashMap<>();
                        BigDecimal nonBrandMinTransferBalance = payeeTransferAmountDetailArray.getJSONObject(j).getBigDecimal("non_brand_min_transfer_balance").divide(new BigDecimal(100));
                        // 钱包级最低转入额度与资金平台独立，平台明细为空时也保留。
                        PayeeTransferAmoutDetail walletLimit = new PayeeTransferAmoutDetail();
                        walletLimit.setPayeeId(payeeWalletId);
                        walletLimit.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                        payeeTransferAmoutDetailMap.put(payeeWalletId + "_LIMIT", walletLimit);
                        JSONArray capitalDetailArray = payeeTransferAmountDetailArray.getJSONObject(j).getJSONArray("capital_detail_list");
                        PayeeTransferAmoutDetail qianchuanDetail = null;
                        BigDecimal qianchuanTotalAmountLimit = BigDecimal.ZERO;
                        PayeeTransferAmoutDetail adDetail = null;
                        BigDecimal adTotalAmountLimit = BigDecimal.ZERO;
                        PayeeTransferAmoutDetail bendituiDetail = null;
                        BigDecimal bendituiTotalAmountLimit = BigDecimal.ZERO;
                        PayeeTransferAmoutDetail adAllDetail = null;
                        BigDecimal adAllTotalAmountLimit = BigDecimal.ZERO;
                        for (int k = 0; k < capitalDetailArray.length(); k++) {
                            JSONObject capitalDetailJson = capitalDetailArray.getJSONObject(k);
                            if (capitalDetailJson.getString("capital_type").equals("CREDIT_BIDDING") && capitalDetailJson.getString("platform").equals("QIANCHUAN")) {
                                if(qianchuanDetail==null){
                                    qianchuanDetail = new PayeeTransferAmoutDetail();
                                    qianchuanDetail.setPayeeId(payeeWalletId);
                                    qianchuanDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                qianchuanDetail.setCreditBidding(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                qianchuanTotalAmountLimit = qianchuanTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_BRAND") && capitalDetailJson.getString("platform").equals("QIANCHUAN")) {
                                if(qianchuanDetail==null){
                                    qianchuanDetail = new PayeeTransferAmoutDetail();
                                    qianchuanDetail.setPayeeId(payeeWalletId);
                                    qianchuanDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                qianchuanDetail.setCreditBrand(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                qianchuanTotalAmountLimit = qianchuanTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_GENERAL") && capitalDetailJson.getString("platform").equals("QIANCHUAN")) {
                                if(qianchuanDetail==null){
                                    qianchuanDetail = new PayeeTransferAmoutDetail();
                                    qianchuanDetail.setPayeeId(payeeWalletId);
                                    qianchuanDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                qianchuanDetail.setCreditGeneral(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                qianchuanTotalAmountLimit = qianchuanTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_BIDDING") && capitalDetailJson.getString("platform").equals("QIANCHUAN")) {
                                if(qianchuanDetail==null){
                                    qianchuanDetail = new PayeeTransferAmoutDetail();
                                    qianchuanDetail.setPayeeId(payeeWalletId);
                                    qianchuanDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                qianchuanDetail.setPrepayBidding(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                qianchuanTotalAmountLimit = qianchuanTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_BRAND") && capitalDetailJson.getString("platform").equals("QIANCHUAN")) {
                                if(qianchuanDetail==null){
                                    qianchuanDetail = new PayeeTransferAmoutDetail();
                                    qianchuanDetail.setPayeeId(payeeWalletId);
                                    qianchuanDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                qianchuanDetail.setPrepayBrand(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                qianchuanTotalAmountLimit = qianchuanTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_GENERAL") && capitalDetailJson.getString("platform").equals("QIANCHUAN")) {
                                if(qianchuanDetail==null){
                                    qianchuanDetail = new PayeeTransferAmoutDetail();
                                    qianchuanDetail.setPayeeId(payeeWalletId);
                                    qianchuanDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                qianchuanDetail.setPrepayGeneral(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                qianchuanTotalAmountLimit = qianchuanTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_BIDDING") && capitalDetailJson.getString("platform").equals("AD")) {
                                if(adDetail==null){
                                    adDetail = new PayeeTransferAmoutDetail();
                                    adDetail.setPayeeId(payeeWalletId);
                                    adDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                adDetail.setCreditBidding(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                adTotalAmountLimit = adTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_BRAND") && capitalDetailJson.getString("platform").equals("AD")) {
                                if(adDetail==null){
                                    adDetail = new PayeeTransferAmoutDetail();
                                    adDetail.setPayeeId(payeeWalletId);
                                    adDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                adDetail.setCreditBrand(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                adTotalAmountLimit = adTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_GENERAL") && capitalDetailJson.getString("platform").equals("AD")) {
                                if(adDetail==null){
                                    adDetail = new PayeeTransferAmoutDetail();
                                    adDetail.setPayeeId(payeeWalletId);
                                    adDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                adDetail.setCreditGeneral(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                adTotalAmountLimit = adTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_BIDDING") && capitalDetailJson.getString("platform").equals("AD")) {
                                if(adDetail==null){
                                    adDetail = new PayeeTransferAmoutDetail();
                                    adDetail.setPayeeId(payeeWalletId);
                                    adDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                adDetail.setPrepayBidding(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                adTotalAmountLimit = adTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_BRAND") && capitalDetailJson.getString("platform").equals("AD")) {
                                if(adDetail==null){
                                    adDetail = new PayeeTransferAmoutDetail();
                                    adDetail.setPayeeId(payeeWalletId);
                                    adDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                adDetail.setPrepayBrand(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                adTotalAmountLimit = adTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_GENERAL") && capitalDetailJson.getString("platform").equals("AD")) {
                                if(adDetail==null){
                                    adDetail = new PayeeTransferAmoutDetail();
                                    adDetail.setPayeeId(payeeWalletId);
                                    adDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                adDetail.setPrepayGeneral(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                adTotalAmountLimit = adTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_BIDDING") && capitalDetailJson.getString("platform").equals("BENDITUI")) {
                                if(bendituiDetail==null){
                                    bendituiDetail = new PayeeTransferAmoutDetail();
                                    bendituiDetail.setPayeeId(payeeWalletId);
                                    bendituiDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                bendituiDetail.setCreditBidding(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                bendituiTotalAmountLimit = bendituiTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_BRAND") && capitalDetailJson.getString("platform").equals("BENDITUI")) {
                                if(bendituiDetail==null){
                                    bendituiDetail = new PayeeTransferAmoutDetail();
                                    bendituiDetail.setPayeeId(payeeWalletId);
                                    bendituiDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                bendituiDetail.setCreditBrand(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                bendituiTotalAmountLimit = bendituiTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_GENERAL") && capitalDetailJson.getString("platform").equals("BENDITUI")) {
                                if(bendituiDetail==null){
                                    bendituiDetail = new PayeeTransferAmoutDetail();
                                    bendituiDetail.setPayeeId(payeeWalletId);
                                    bendituiDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                bendituiDetail.setCreditGeneral(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                bendituiTotalAmountLimit = bendituiTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_BIDDING") && capitalDetailJson.getString("platform").equals("BENDITUI")) {
                                if(bendituiDetail==null){
                                    bendituiDetail = new PayeeTransferAmoutDetail();
                                    bendituiDetail.setPayeeId(payeeWalletId);
                                    bendituiDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                bendituiDetail.setPrepayBidding(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                bendituiTotalAmountLimit = bendituiTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_BRAND") && capitalDetailJson.getString("platform").equals("BENDITUI")) {
                                if(bendituiDetail==null){
                                    bendituiDetail = new PayeeTransferAmoutDetail();
                                    bendituiDetail.setPayeeId(payeeWalletId);
                                    bendituiDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                bendituiDetail.setPrepayBrand(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                bendituiTotalAmountLimit = bendituiTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_GENERAL") && capitalDetailJson.getString("platform").equals("BENDITUI")) {
                                if(bendituiDetail==null){
                                    bendituiDetail = new PayeeTransferAmoutDetail();
                                    bendituiDetail.setPayeeId(payeeWalletId);
                                    bendituiDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                bendituiDetail.setPrepayGeneral(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                bendituiTotalAmountLimit = bendituiTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_BIDDING") && capitalDetailJson.getString("platform").equals("AD_ALL")) {
                                if(adAllDetail==null){
                                    adAllDetail = new PayeeTransferAmoutDetail();
                                    adAllDetail.setPayeeId(payeeWalletId);
                                    adAllDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                adAllDetail.setCreditBidding(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                adAllTotalAmountLimit = adAllTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_BRAND") && capitalDetailJson.getString("platform").equals("AD_ALL")) {
                                if(adAllDetail==null){
                                    adAllDetail = new PayeeTransferAmoutDetail();
                                    adAllDetail.setPayeeId(payeeWalletId);
                                    adAllDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                adAllDetail.setCreditBrand(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                adAllTotalAmountLimit = adAllTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_GENERAL") && capitalDetailJson.getString("platform").equals("AD_ALL")) {
                                if(adAllDetail==null){
                                    adAllDetail = new PayeeTransferAmoutDetail();
                                    adAllDetail.setPayeeId(payeeWalletId);
                                    adAllDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                adAllDetail.setCreditGeneral(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                adAllTotalAmountLimit = adAllTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_BIDDING") && capitalDetailJson.getString("platform").equals("AD_ALL")) {
                                if(adAllDetail==null){
                                    adAllDetail = new PayeeTransferAmoutDetail();
                                    adAllDetail.setPayeeId(payeeWalletId);
                                    adAllDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                adAllDetail.setPrepayBidding(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                adAllTotalAmountLimit = adAllTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_BRAND") && capitalDetailJson.getString("platform").equals("AD_ALL")) {
                                if(adAllDetail==null){
                                    adAllDetail = new PayeeTransferAmoutDetail();
                                    adAllDetail.setPayeeId(payeeWalletId);
                                    adAllDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                adAllDetail.setPrepayBrand(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                adAllTotalAmountLimit = adAllTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_GENERAL") && capitalDetailJson.getString("platform").equals("AD_ALL")) {
                                if(adAllDetail==null){
                                    adAllDetail = new PayeeTransferAmoutDetail();
                                    adAllDetail.setPayeeId(payeeWalletId);
                                    adAllDetail.setNonBrandMinTransferBalance(nonBrandMinTransferBalance);
                                }
                                adAllDetail.setPrepayGeneral(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                                adAllTotalAmountLimit = adAllTotalAmountLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            }
                        }
                        if(qianchuanDetail!=null){
                            qianchuanDetail.setTotalAmountLimit(qianchuanTotalAmountLimit);
                            payeeTransferAmoutDetailMap.put(payeeWalletId + "_" + "QIANCHUAN", qianchuanDetail);
                        }
                        if(adDetail !=null){
                            adDetail.setTotalAmountLimit(adTotalAmountLimit);
                            payeeTransferAmoutDetailMap.put(payeeWalletId + "_" + "AD", adDetail);
                        }
                        if(bendituiDetail != null){
                            bendituiDetail.setTotalAmountLimit(bendituiTotalAmountLimit);
                            payeeTransferAmoutDetailMap.put(payeeWalletId + "_" + "BENDITUI", bendituiDetail);
                        }
                        if(adAllDetail != null){
                            adAllDetail.setTotalAmountLimit(adAllTotalAmountLimit);
                            payeeTransferAmoutDetailMap.put(payeeWalletId + "_" + "ADALL", adAllDetail);
                        }
                        payeeTransferAmountDetailList.add(payeeTransferAmoutDetailMap);
                    }
                    walletCanTransferResultBean.setPayeeTransferAmountDetailList(payeeTransferAmountDetailList);
                    //解析减款方
                    Map<String, RemitterCapitalDetail> remitterCapitalDetailMap = new HashMap<>();
                    RemitterCapitalDetail qianchuanRemitter = null;
                    BigDecimal qianchuanTotalLimit = new BigDecimal(0);
                    RemitterCapitalDetail adRemitter = null;
                    BigDecimal adRemitterTotalLimit = new BigDecimal(0);
                    RemitterCapitalDetail bendituiRemitter = null;
                    BigDecimal bendituiTotalLimit = new BigDecimal(0);
                    RemitterCapitalDetail adAllRemitter = null;
                    BigDecimal adAllTotalLimit = new BigDecimal(0);
                    for (int j = 0; j < remitterCapitalDetailArray.length(); j++) {
                        JSONObject capitalDetailJson = remitterCapitalDetailArray.getJSONObject(j);
                        if (capitalDetailJson.getString("capital_type").equals("CREDIT_BIDDING") && capitalDetailJson.getString("platform").equals("QIANCHUAN")) {
                            if(qianchuanRemitter==null){
                                qianchuanRemitter = new RemitterCapitalDetail();
                                qianchuanRemitter.setRemitterId(remitterWalletId);
                            }
                            qianchuanRemitter.setCreditBidding(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            qianchuanTotalLimit = qianchuanTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_BRAND") && capitalDetailJson.getString("platform").equals("QIANCHUAN")) {
                            if(qianchuanRemitter==null){
                                qianchuanRemitter = new RemitterCapitalDetail();
                                qianchuanRemitter.setRemitterId(remitterWalletId);
                            }
                            qianchuanRemitter.setCreditBrand(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            qianchuanTotalLimit = qianchuanTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_GENERAL") && capitalDetailJson.getString("platform").equals("QIANCHUAN")) {
                            if(qianchuanRemitter==null){
                                qianchuanRemitter = new RemitterCapitalDetail();
                                qianchuanRemitter.setRemitterId(remitterWalletId);
                            }
                            qianchuanRemitter.setCreditGeneral(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            qianchuanTotalLimit = qianchuanTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_BIDDING") && capitalDetailJson.getString("platform").equals("QIANCHUAN")) {
                            if(qianchuanRemitter==null){
                                qianchuanRemitter = new RemitterCapitalDetail();
                                qianchuanRemitter.setRemitterId(remitterWalletId);
                            }
                            qianchuanRemitter.setPrepayBidding(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            qianchuanTotalLimit = qianchuanTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_BRAND") && capitalDetailJson.getString("platform").equals("QIANCHUAN")) {
                            if(qianchuanRemitter==null){
                                qianchuanRemitter = new RemitterCapitalDetail();
                                qianchuanRemitter.setRemitterId(remitterWalletId);
                            }
                            qianchuanRemitter.setPrepayBrand(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            qianchuanTotalLimit = qianchuanTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_GENERAL") && capitalDetailJson.getString("platform").equals("QIANCHUAN")) {
                            if(qianchuanRemitter==null){
                                qianchuanRemitter = new RemitterCapitalDetail();
                                qianchuanRemitter.setRemitterId(remitterWalletId);
                            }
                            qianchuanRemitter.setPrepayGeneral(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            qianchuanTotalLimit = qianchuanTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_BIDDING") && capitalDetailJson.getString("platform").equals("AD")) {
                            if(adRemitter==null){
                                adRemitter = new RemitterCapitalDetail();
                                adRemitter.setRemitterId(remitterWalletId);
                            }
                            adRemitter.setCreditBidding(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            adRemitterTotalLimit = adRemitterTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_BRAND") && capitalDetailJson.getString("platform").equals("AD")) {
                            if(adRemitter==null){
                                adRemitter = new RemitterCapitalDetail();
                                adRemitter.setRemitterId(remitterWalletId);
                            }
                            adRemitter.setCreditBrand(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            adRemitterTotalLimit = adRemitterTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_GENERAL") && capitalDetailJson.getString("platform").equals("AD")) {
                            if(adRemitter==null){
                                adRemitter = new RemitterCapitalDetail();
                                adRemitter.setRemitterId(remitterWalletId);
                            }
                            adRemitter.setCreditGeneral(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            adRemitterTotalLimit = adRemitterTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_BIDDING") && capitalDetailJson.getString("platform").equals("AD")) {
                            if(adRemitter==null){
                                adRemitter = new RemitterCapitalDetail();
                                adRemitter.setRemitterId(remitterWalletId);
                            }
                            adRemitter.setPrepayBidding(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            adRemitterTotalLimit = adRemitterTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_BRAND") && capitalDetailJson.getString("platform").equals("AD")) {
                            if(adRemitter==null){
                                adRemitter = new RemitterCapitalDetail();
                                adRemitter.setRemitterId(remitterWalletId);
                            }
                            adRemitter.setPrepayBrand(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            adRemitterTotalLimit = adRemitterTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_GENERAL") && capitalDetailJson.getString("platform").equals("AD")) {
                            if(adRemitter==null){
                                adRemitter = new RemitterCapitalDetail();
                                adRemitter.setRemitterId(remitterWalletId);
                            }
                            adRemitter.setPrepayGeneral(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            adRemitterTotalLimit = adRemitterTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_BIDDING") && capitalDetailJson.getString("platform").equals("BENDITUI")) {
                            if(bendituiRemitter==null){
                                bendituiRemitter = new RemitterCapitalDetail();
                                bendituiRemitter.setRemitterId(remitterWalletId);
                            }
                            bendituiRemitter.setCreditBidding(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            bendituiTotalLimit = bendituiTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_BRAND") && capitalDetailJson.getString("platform").equals("BENDITUI")) {
                            if(bendituiRemitter==null){
                                bendituiRemitter = new RemitterCapitalDetail();
                                bendituiRemitter.setRemitterId(remitterWalletId);
                            }
                            bendituiRemitter.setCreditBrand(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            bendituiTotalLimit = bendituiTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_GENERAL") && capitalDetailJson.getString("platform").equals("BENDITUI")) {
                            if(bendituiRemitter==null){
                                bendituiRemitter = new RemitterCapitalDetail();
                                bendituiRemitter.setRemitterId(remitterWalletId);
                            }
                            bendituiRemitter.setCreditGeneral(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            bendituiTotalLimit = bendituiTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_BIDDING") && capitalDetailJson.getString("platform").equals("BENDITUI")) {
                            if(bendituiRemitter==null){
                                bendituiRemitter = new RemitterCapitalDetail();
                                bendituiRemitter.setRemitterId(remitterWalletId);
                            }
                            bendituiRemitter.setPrepayBidding(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            bendituiTotalLimit = bendituiTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_BRAND") && capitalDetailJson.getString("platform").equals("BENDITUI")) {
                            if(bendituiRemitter==null){
                                bendituiRemitter = new RemitterCapitalDetail();
                                bendituiRemitter.setRemitterId(remitterWalletId);
                            }
                            bendituiRemitter.setPrepayBrand(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            bendituiTotalLimit = bendituiTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_GENERAL") && capitalDetailJson.getString("platform").equals("BENDITUI")) {
                            if(bendituiRemitter==null){
                                bendituiRemitter = new RemitterCapitalDetail();
                                bendituiRemitter.setRemitterId(remitterWalletId);
                            }
                            bendituiRemitter.setPrepayGeneral(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            bendituiTotalLimit = bendituiTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_BIDDING") && capitalDetailJson.getString("platform").equals("AD_ALL")) {
                            if(adAllRemitter==null){
                                adAllRemitter = new RemitterCapitalDetail();
                                adAllRemitter.setRemitterId(remitterWalletId);
                            }
                            adAllRemitter.setCreditBidding(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            adAllTotalLimit = adAllTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_BRAND") && capitalDetailJson.getString("platform").equals("AD_ALL")) {
                            if(adAllRemitter==null){
                                adAllRemitter = new RemitterCapitalDetail();
                                adAllRemitter.setRemitterId(remitterWalletId);
                            }
                            adAllRemitter.setCreditBrand(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            adAllTotalLimit = adAllTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("CREDIT_GENERAL") && capitalDetailJson.getString("platform").equals("AD_ALL")) {
                            if(adAllRemitter==null){
                                adAllRemitter = new RemitterCapitalDetail();
                                adAllRemitter.setRemitterId(remitterWalletId);
                            }
                            adAllRemitter.setCreditGeneral(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            adAllTotalLimit = adAllTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_BIDDING") && capitalDetailJson.getString("platform").equals("AD_ALL")) {
                            if(adAllRemitter==null){
                                adAllRemitter = new RemitterCapitalDetail();
                                adAllRemitter.setRemitterId(remitterWalletId);
                            }
                            adAllRemitter.setPrepayBidding(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            adAllTotalLimit = adAllTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_BRAND") && capitalDetailJson.getString("platform").equals("AD_ALL")) {
                            if(adAllRemitter==null){
                                adAllRemitter = new RemitterCapitalDetail();
                                adAllRemitter.setRemitterId(remitterWalletId);
                            }
                            adAllRemitter.setPrepayBrand(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            adAllTotalLimit = adAllTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        } else if (capitalDetailJson.getString("capital_type").equals("PREPAY_GENERAL") && capitalDetailJson.getString("platform").equals("AD_ALL")) {
                            if(adAllRemitter==null){
                                adAllRemitter = new RemitterCapitalDetail();
                                adAllRemitter.setRemitterId(remitterWalletId);
                            }
                            adAllRemitter.setPrepayGeneral(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                            adAllTotalLimit = adAllTotalLimit.add(capitalDetailJson.getBigDecimal("transfer_balance").divide(new BigDecimal(100)));
                        }
                    }
                    if(qianchuanRemitter!= null){
                        qianchuanRemitter.setTotalAmountLimit(qianchuanTotalLimit);
                        remitterCapitalDetailMap.put(remitterWalletId + "_" + "QIANCHUAN", qianchuanRemitter);
                    }
                    if(adRemitter!= null){
                        adRemitter.setTotalAmountLimit(adRemitterTotalLimit);
                        remitterCapitalDetailMap.put(remitterWalletId + "_" + "AD", adRemitter);
                    }
                    if(bendituiRemitter!= null) {
                        bendituiRemitter.setTotalAmountLimit(bendituiTotalLimit);
                        remitterCapitalDetailMap.put(remitterWalletId + "_" + "BENDITUI", bendituiRemitter);
                    }
                    if (adAllRemitter!= null){
                        adAllRemitter.setTotalAmountLimit(adAllTotalLimit);
                        remitterCapitalDetailMap.put(remitterWalletId + "_" + "ADALL", adAllRemitter);
                    }
                    walletCanTransferResultBean.setRemitterCapitalDetailMap(remitterCapitalDetailMap);
                    walletCanTransferResultList.add(walletCanTransferResultBean);
                }
                return walletCanTransferResultList;
            } else {
                log.error("用户:{}，调用巨量 获取钱包最大可转余额 返回失败 code:{},message:{}", code, message);
                retryCount++;
                if (retryCount > 5) {
                    //查询最大可转余额，字节返回失败发送飞书消息
                    wxSaasService.sendRoomAtMessage(guid,typeEnum.getName() + "失败，请联系销售处理！", roomConversationId, atList,clientIp);
                    feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "字节查询最大可转余额失败,code:" + code + ",message:" + message + "", typeEnum);
                    return null;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新获取 最大可转金额结果，次数：{}", retryCount);
                return queryCanTransferBlance(accessToken, accountId, mainWalletId, subWalletList, transferDirection, retryCount, groupName, custName, corporateId, responsOpenUserId, typeEnum, roomConversationId, guid, atList, clientIp);
            }
        } catch (Exception e) {
            log.error("调用巨量千川 获取最大可转余额 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public JSONObject checkTransferAmount(List<WalletCanTransferResultBean> walletCanTransferResultBeanList, Map<String, String> remitterIsBrandMap, Map<String, BigDecimal> remitterDetailMap, Map<String, String> remitterBussinessLineMap,
                                         Map<String, String> payeeIsBrandMap, Map<String, BigDecimal> payeeDetailMap, Map<String, String> payeeBussinessLineMap, List<String> atList, String roomConversationId,
                                         String guid, Long corporateId, String groupNam, String custName, List<Map<String, Object>> targetAccountList,
                                         TransferTypeEnum transEnum, String responsOpenUserId, String clientIp) {
        JSONObject result = new JSONObject();
        boolean recharge = transEnum.getType() == TransferTypeEnum.RECHARGE.getType();
        // 所有钱包校验完成后才发布明细，失败时不留下半成品。
        List<Map<String, Object>> plannedTargets = new ArrayList<>();
        try {
            if (remitterDetailMap == null || payeeDetailMap == null || payeeDetailMap.size() != 1) {
                throw new IllegalArgumentException("交易失败，转入钱包信息异常");
            }
            Set<String> expectedRemitters = new HashSet<>();
            for (String key : remitterDetailMap.keySet()) {
                if (!key.contains("_")) {
                    expectedRemitters.add(key);
                }
            }
            if (expectedRemitters.isEmpty() || (recharge && expectedRemitters.size() != 1)) {
                throw new IllegalArgumentException("交易失败，转出钱包信息异常");
            }
            if (walletCanTransferResultBeanList == null || walletCanTransferResultBeanList.size() != expectedRemitters.size()) {
                throw new IllegalArgumentException("交易失败，查询钱包可转余额结果不完整");
            }
            String payeeId = payeeDetailMap.keySet().iterator().next();
            BigDecimal requestedTotal = BigDecimal.ZERO;
            Set<String> checkedRemitters = new HashSet<>();
            for (WalletCanTransferResultBean wallet : walletCanTransferResultBeanList) {
                Map<String, RemitterCapitalDetail> capitals = wallet == null ? null : wallet.getRemitterCapitalDetailMap();
                if (capitals == null || capitals.isEmpty()) {
                    throw new IllegalArgumentException("转出账户最大可转金额不足");
                }
                String remitterId = capitals.keySet().iterator().next().split("_")[0];
                if (!expectedRemitters.contains(remitterId) || !checkedRemitters.add(remitterId)
                        || capitals.keySet().stream().anyMatch(key -> !key.startsWith(remitterId + "_"))) {
                    throw new IllegalArgumentException("交易失败，查询钱包可转余额结果不匹配");
                }
                String childId = recharge ? payeeId : remitterId;
                Map<String, String> businessLines = recharge ? payeeBussinessLineMap : remitterBussinessLineMap;
                String platform = WalletTransferAllocator.platform(businessLines == null ? null : businessLines.get(childId));
                Map<String, String> brandMap = recharge ? payeeIsBrandMap : remitterIsBrandMap;
                String isBrand = brandMap == null ? null : brandMap.get(childId);
                if (!BaseConstant.CASH_TYPE_BRAND.equals(isBrand) && !BaseConstant.CASH_TYPE_NOBRAND.equals(isBrand)) {
                    throw new IllegalArgumentException("交易失败，钱包资金类型未设置");
                }
                BigDecimal amount = remitterDetailMap.get(remitterId);
                WalletTransferAllocator.cents(amount);
                requestedTotal = requestedTotal.add(amount);
                // 保留原有接口总额度校验，不改变品牌/非品牌的接口限制口径。
                BigDecimal max = wallet.getNonBrandMaxTransferBalance();
                if (max == null) {
                    throw new IllegalArgumentException("交易失败，查询钱包最大可转金额结果不完整");
                }
                if (amount.compareTo(max) > 0) {
                    throw new IllegalArgumentException("转出账户最大可转金额不足");
                }
                BigDecimal minimum = walletPayeeMinimum(wallet, payeeId);
                BigDecimal payeeAmount = payeeDetailMap.get(payeeId);
                WalletTransferAllocator.cents(payeeAmount);
                if (payeeAmount.compareTo(minimum) < 0) {
                    feishuMessageTemplateUtil.sendTransInNotEnoughMsg(corporateId, responsOpenUserId, custName, groupNam, transEnum, minimum);
                    throw new IllegalArgumentException("最小转入金额不足");
                }
                List<Map<String, Object>> details = WalletTransferAllocator.allocate(amount, platform,
                        BaseConstant.CASH_TYPE_BRAND.equals(isBrand), capitals.get(remitterId + "_" + platform),
                        capitals.get(remitterId + "_ADALL"));
                Map<String, Object> target = new HashMap<>();
                target.put("sub_wallet_id", Long.parseLong(childId));
                target.put("transfer_capital_detail_list", details);
                plannedTargets.add(target);
            }
            if (!checkedRemitters.equals(expectedRemitters) || requestedTotal.compareTo(payeeDetailMap.get(payeeId)) != 0) {
                throw new IllegalArgumentException("交易失败，转入转出金额不一致");
            }
            targetAccountList.addAll(plannedTargets);
            result.put("result", true);
            result.put("reason", "");
        } catch (IllegalArgumentException | ArithmeticException e) {
            String reason = e.getMessage();
            if ("转出账户最大可转金额不足".equals(reason) && recharge) {
                wxSaasService.sendRoomAtMessage(guid, "充值失败，请联系销售处理！", roomConversationId, atList, clientIp);
                feishuMessageTemplateUtil.sendAgentAmountNotEnoughMsg(corporateId, responsOpenUserId, custName, groupNam, transEnum, reason);
                reason = "代理商余额不足";
            } else {
                wxSaasService.sendRoomAtMessage(guid, reason, roomConversationId, atList, clientIp);
            }
            result.put("result", false);
            result.put("reason", reason);
        }
        return result;
    }

    private BigDecimal walletPayeeMinimum(WalletCanTransferResultBean wallet, String payeeId) {
        BigDecimal minimum = null;
        if (wallet.getPayeeTransferAmountDetailList() != null) {
            for (Map<String, PayeeTransferAmoutDetail> details : wallet.getPayeeTransferAmountDetailList()) {
                if (details == null) {
                    continue;
                }
                for (Map.Entry<String, PayeeTransferAmoutDetail> entry : details.entrySet()) {
                    PayeeTransferAmoutDetail detail = entry.getValue();
                    if (entry.getKey().startsWith(payeeId + "_") && detail != null && detail.getNonBrandMinTransferBalance() != null) {
                        BigDecimal value = detail.getNonBrandMinTransferBalance();
                        minimum = minimum == null ? value : minimum.max(value);
                    }
                }
            }
        }
        // 最小转入额度属于钱包，不依赖某个资金平台是否有余额。
        if (minimum == null) {
            throw new IllegalArgumentException("交易失败，查询钱包最小转入金额结果不完整");
        }
        return minimum;
    }

    @Override
    public String createTransfer(String accessToken, String bizRequestNo, Long mainWalletId, Long accountId, List<Map<String, Object>> targetAccountList,
                                 String transferDirection, String groupName, String custName, Long corporateId, String responsOpenUserId,
                                 TransferTypeEnum typeEnum, String roomConversationId, String guid, List<String> atList, String clientIp) {
        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("Access-Token", accessToken);
        try {
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("biz_request_no", bizRequestNo);
            paramMap.put("account_id", accountId);
            paramMap.put("account_type", "AGENT");
            paramMap.put("main_wallet_id", mainWalletId);
            paramMap.put("target_wallet_detail_list", targetAccountList);
            paramMap.put("transfer_direction", transferDirection);
            String result = HttpClientUtils.doPost(baseConfig.getCreateWalletTransferUrl, JsonUtils.toJson(paramMap), header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                String transferSerial = dataJson.getString("transfer_serial");
                return transferSerial;
            } else {
                log.error("调用巨量发起钱包转账 接口返回失败： code:{},message:{}", code, message);
                wxSaasService.sendRoomAtMessage( guid,typeEnum.getName() + "失败，请联系销售处理！", roomConversationId,atList,clientIp);
                //发起转账，字节返回失败发送飞书消息
                feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "字节发起转账（代理）返回失败,code:" + code + ",message:" + message + "", typeEnum);
            }
        } catch (Exception e) {
            log.error("调用巨量发起钱包转账 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        return null;
    }

    @Override
    public void queryWalletTransferDetail(String accessToken, Long accountId, String transferBizRequestNo, String transferSerial, JSONObject transferJson, String domainName, int retryCount, TransferTypeEnum typeEnum) {
        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("Access-Token", accessToken);
        try {
            String url = baseConfig.getWalletTransferDetailUrl + "?biz_request_no=" + UUidUtil.getUUid() + "&account_id=" + accountId + "&account_type=AGENT"
                    + "&transfer_biz_request_no=" + transferBizRequestNo + "&transfer_serial=" + transferSerial;
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                BigDecimal transferAmount = dataJson.getBigDecimal("transfer_amount");
                String transferStatus = dataJson.getString("transfer_status");
                switch (transferStatus) {
                    case "TRANSFER_SUCCESS":
                        //转账成功
                        log.info("转账成功！");
                        transferSuccess(transferJson, transferSerial, dataJson, transferBizRequestNo);
                        break;
                    case "TRANSFER_FAILED":
                        //转账失败
                        log.info("转账失败！");
                        transferFail(transferJson, typeEnum, dataJson, transferBizRequestNo);
                        break;
                    case "TRANSFER_PART":
                        //转账部分成功
                        log.info("转账部分成功！");
                        transferPart(transferJson, transferSerial, dataJson, typeEnum, transferBizRequestNo);
                        break;
                    case "TRANSFER_ING":
                        //转账中
                        log.info("转账中！");
                        retryCount++;
                        if (retryCount > 60) {
                            ThreadPoolExecutor executor = ThreadPoolUtil.getPool();
                            final int retryC = retryCount;
                            executor.submit(() -> {
                                queryWalletTransferDetailRetry(accessToken, accountId, transferBizRequestNo, transferSerial, transferJson, domainName, retryC, typeEnum);
                            });
                            return;
                        }
                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException e) {
                            log.error("睡眠被打断！");
                        }
                        log.info("重新获取 转账结果，次数：{}", retryCount);
                        queryWalletTransferDetail(accessToken, accountId, transferBizRequestNo, transferSerial, transferJson, domainName, retryCount, typeEnum);
                        break;
                    case "NO_TRANSFER":
                        //未转账
                        log.info("未转账！");
                        retryCount++;
                        if (retryCount > 60) {
                            ThreadPoolExecutor executor = ThreadPoolUtil.getPool();
                            final int retryC = retryCount;
                            executor.submit(() -> {
                                queryWalletTransferDetailRetry(accessToken, accountId, transferBizRequestNo, transferSerial, transferJson, domainName, retryC, typeEnum);
                            });
                            return;
                        }
                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException e) {
                            log.error("睡眠被打断！");
                        }
                        log.info("重新获取 转账结果，次数：{}", retryCount);
                        queryWalletTransferDetail(accessToken, accountId, transferBizRequestNo, transferSerial, transferJson, domainName, retryCount, typeEnum);
                        break;
                    default:
                        log.info("查询转账获取到未知结果！");
                        break;
                }

            } else {

                log.error("巨量 查询钱包转账单信息（代理） 返回失败 code:{},message:{},requestId:{}", code, message);
                retryCount++;
                if (retryCount > 7) {

                    return;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新获取 转账结果，次数：{}", retryCount);
                queryWalletTransferDetail(accessToken, accountId, transferBizRequestNo, transferSerial, transferJson, domainName, retryCount, typeEnum);
            }
        } catch (Exception e) {
            log.error("调用巨量发起钱包转账 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }


    @Override
    public void queryWalletTransferDetailRetry(String accessToken, Long accountId, String transferBizRequestNo, String transferSerial, JSONObject transferJson, String domainName, int retryCount, TransferTypeEnum typeEnum) {
        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("Access-Token", accessToken);
        try {
            String url = baseConfig.getWalletTransferDetailUrl + "?biz_request_no=" + UUidUtil.getUUid() + "&account_id=" + accountId + "&account_type=AGENT"
                    + "&transfer_biz_request_no=" + transferBizRequestNo + "&transfer_serial=" + transferSerial;
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                BigDecimal transferAmount = dataJson.getBigDecimal("transfer_amount");
                String transferStatus = dataJson.getString("transfer_status");
                switch (transferStatus) {
                    case "TRANSFER_SUCCESS":
                        //转账成功
                        log.info("转账成功！");
                        transferSuccess(transferJson, transferSerial, dataJson, transferBizRequestNo);
                        break;
                    case "TRANSFER_FAILED":
                        //转账失败
                        log.info("转账失败！");
                        transferFail(transferJson, typeEnum, dataJson, transferBizRequestNo);
                        break;
                    case "TRANSFER_PART":
                        //转账部分成功
                        log.info("转账部分成功！");
                        transferPart(transferJson, transferSerial, dataJson, typeEnum, transferBizRequestNo);
                        break;
                    case "TRANSFER_ING":
                        //转账中
                        log.info("转账中！");
                        retryCount++;
                        try {
                            Thread.sleep(10000);
                        } catch (InterruptedException e) {
                            log.error("睡眠被打断！");
                        }
                        log.info("重新获取 转账结果，次数：{}", retryCount);
                        queryWalletTransferDetailRetry(accessToken, accountId, transferBizRequestNo, transferSerial, transferJson, domainName, retryCount, typeEnum);
                        break;
                    case "NO_TRANSFER":
                        //未转账
                        log.info("未转账！");
                        retryCount++;
                        try {
                            Thread.sleep(10000);
                        } catch (InterruptedException e) {
                            log.error("睡眠被打断！");
                        }
                        log.info("重新获取 转账结果，次数：{}", retryCount);
                        queryWalletTransferDetailRetry(accessToken, accountId, transferBizRequestNo, transferSerial, transferJson, domainName, retryCount, typeEnum);
                        break;
                    default:
                        log.info("查询转账获取到未知结果！");
                        break;
                }

            } else {
                log.error("巨量 查询钱包转账单信息（代理） 返回失败 code:{},message:{},requestId:{}", code, message);
                retryCount++;
                if (retryCount > 7) {
                    return;
                }
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                log.info("重新获取 转账结果，次数：{}", retryCount);
                queryWalletTransferDetailRetry(accessToken, accountId, transferBizRequestNo, transferSerial, transferJson, domainName, retryCount, typeEnum);
            }
        } catch (Exception e) {
            log.error("调用巨量发起钱包转账 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }


    private void transferSuccess(JSONObject transferJson, String transferSerial, JSONObject dataJson, String transferBizRequestNo) {
        int tranType = transferJson.getInt("tranType");
        String guid = transferJson.getString("guid");
        String clientIp = transferJson.getString("ip");
        String roomConversationId = transferJson.getString("roomConversationId");
        String senderName = transferJson.getString("senderName");
        String agentDomain = transferJson.getString("agentDomain");
        String customerReserveId = transferJson.optString("customerReserveId");
        BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
        String tranTime = dataJson.optString("transfer_finish_time");
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        if (tranType == TransferTypeEnum.RECHARGE.getType()) {
            JSONArray transferRecordList = transferJson.getJSONArray("transferRecordList");
            List<UpdateWalletTransStatusSuccessReqVo> updateList = new ArrayList<>();
            List<PayResultScreenshotVo> payResultScreenshotVoList = new ArrayList<>();
            List<CustBillReqVo> billList = new ArrayList<>();
            for (int i = 0; i < transferRecordList.length(); i++) {
                JSONObject transferRecord = transferRecordList.getJSONObject(i);
                UpdateWalletTransStatusSuccessReqVo updateTransStatus = new UpdateWalletTransStatusSuccessReqVo();
                updateTransStatus.setId(transferRecord.getString("id"));
                updateTransStatus.setCustomerReserveId(transferRecord.getString("customerReserveId"));
                updateTransStatus.setReabteAmount(transferRecord.getBigDecimal("rebateAmount"));
                updateTransStatus.setTruthAmount(transferRecord.getBigDecimal("rebateAmount"));
                updateTransStatus.setTransNo(transferSerial);
                updateTransStatus.setBizRequestNo(transferBizRequestNo);
                updateTransStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
                updateTransStatus.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                updateTransStatus.setTranTime(tranTime);
                JSONObject transferDetailJson = transferRecord.getJSONObject("transferDetail");

                PayResultScreenshotVo vo = new PayResultScreenshotVo();
                vo.setTranTime(new Date());
                vo.setTranType(1);
                vo.setTranInAdvId(String.valueOf(transferRecord.getLong("tranInWalletId")));
                vo.setTranInAdvName(transferRecord.getString("tranInWalletName"));
                vo.setAmount(transferRecord.getBigDecimal("amount"));
                payResultScreenshotVoList.add(vo);

                AddWalletTransRecordDetailReqVo addTransDetail = new AddWalletTransRecordDetailReqVo();
                addTransDetail.setCustId(transferDetailJson.getString("custId"));
                addTransDetail.setAcctTypeName(transferDetailJson.getString("acctTypeName"));
                addTransDetail.setAcctTypeId(transferDetailJson.getLong("acctTypeId"));
                addTransDetail.setWalletId(transferDetailJson.getLong("walletId"));
                addTransDetail.setAgentName(transferDetailJson.getString("agentName"));
                addTransDetail.setAgentId(transferDetailJson.getLong("agentId"));
                addTransDetail.setCustomerReserveId(transferDetailJson.getString("customerReserveId"));
                addTransDetail.setWalletName(transferDetailJson.getString("walletName"));
                addTransDetail.setCustomerReserveName(transferDetailJson.getString("customerReserveName"));
                addTransDetail.setAmount(transferDetailJson.getBigDecimal("amount"));
                addTransDetail.setRebateAmount(transferDetailJson.getBigDecimal("rebateAmount"));
                addTransDetail.setRebatePolicy(transferDetailJson.getBigDecimal("rebatePolicy"));
                addTransDetail.setRebateTypeName(transferDetailJson.getString("rebateTypeName"));
                addTransDetail.setTranId(transferDetailJson.getString("tranId"));
                addTransDetail.setTransNo(transferSerial);
                addTransDetail.setPlatformName(transferDetailJson.getString("platformName"));
                addTransDetail.setTranType(transferDetailJson.getInt("tranType"));
                addTransDetail.setTranTime(tranTime);


                CustBillReqVo bill = new CustBillReqVo();
                bill.setTranContent(BillType.WALLET_REFUND.getDesc());
                bill.setTranCode(BillType.WALLET_REFUND.getCode());
                bill.setTranOutId(String.valueOf(transferRecord.getLong("tranOutWalletId")));
                bill.setTranOutName(transferRecord.getString("tranOutWalletName"));
                bill.setReserveFundId(transferRecord.getString("customerReserveId"));
                bill.setTranAmount(transferRecord.getBigDecimal("amount"));
                bill.setTranInId(String.valueOf(transferRecord.getLong("tranInWalletId")));
                bill.setTranInName(transferRecord.getString("tranInWalletName"));
                bill.setTruthAmount(transferRecord.getBigDecimal("rebateAmount").negate());
                bill.setTranId(transferRecord.getString("id"));
                bill.setTranNo(transferSerial);
                bill.setTranTime(DateUtils.strToDateTime(tranTime, DateUtils.DATETIME_FORMAT));
                bill.setCustId(transferRecord.getString("custId"));
                bill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
                billList.add(bill);

                List<AddWalletTransRecordDetailReqVo> detailList = new ArrayList<>();
                detailList.add(addTransDetail);
                updateTransStatus.setDetailList(detailList);
                JSONArray transferWalletRecordArray = dataJson.getJSONArray("transfer_wallet_record_list");
                List<AddWalletTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                for (int j = 0; j < transferWalletRecordArray.length(); j++) {
                    JSONObject transferWalletRecord = transferWalletRecordArray.getJSONObject(j);
                    if (transferWalletRecord.getLong("sub_wallet_id") == transferDetailJson.getLong("walletId")) {
                        JSONArray transferCapitalRecordArray = transferWalletRecord.getJSONArray("transfer_capital_record_list");
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddWalletTransRecordCapitalReqVo capitalDetail = new AddWalletTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setTranTime(tranTime);
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranInWalletName(transferRecord.getString("tranInWalletName"));
                            capitalDetail.setTranInWalletId(transferRecord.getLong("tranInWalletId"));
                            capitalDetail.setTranOutWalletId(transferRecord.getLong("tranOutWalletId"));
                            capitalDetail.setTranOutWalletName(transferRecord.getString("tranOutWalletName"));
                            capitalDetail.setTranType(TransferTypeEnum.RECHARGE.getType());
                            capitalList.add(capitalDetail);
                        }
                        updateTransStatus.setCapitalList(capitalList);
                    }
                }
                updateList.add(updateTransStatus);
            }
            String  transactionSeq = UUidUtil.getUUid();
            String tranVoucher = GenerateScreenshotUtil.generate(payResultScreenshotVoList, transactionSeq, agentDomain,
                    baseConfig.oceanTransPicPath,baseConfig.tosVideoBucketDomain, baseConfig.tosEndpoint, baseConfig.tosRegion);
            updateList.forEach(updateTransStatus -> {
                updateTransStatus.setTranVoucher(tranVoucher);
            });
            //成功更新交易记录，并更新备款
            UpdateWalletTransStatusReqVo updateReqVo = new UpdateWalletTransStatusReqVo();
            updateReqVo.setList(updateList);
            updateReqVo.setCustomerReserveId(customerReserveId);
            updateReqVo.setTotalRebateAmount(totalRebateAmount);
            Result<UpdateTransSuccessRespVo> updateStatuResult = walletTransRecordFeginService.updateSuccessStatus(updateReqVo);
            if (updateStatuResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                UpdateTransSuccessRespVo updateTransSuccessRespVo = updateStatuResult.getData();
                //发送微信消息 截图
                JSONObject uploadJson = wxSaasService.cdnC2cUpload(guid, DateUtils.dateToStr(new Date()).concat("/").concat(transactionSeq.concat(".jpg")), clientIp);
                if (uploadJson!=null){
                    wxSaasService.sendImage(guid,roomConversationId, uploadJson.getString("file_id"), uploadJson.getInt("file_size"),
                            uploadJson.getInt("image_width"), uploadJson.getInt("image_height"), uploadJson.getString("aes_key"), uploadJson.getString("file_md5"), clientIp,tranVoucher);
                }else{
                    log.info("微信cdn图片上传失败！");
                }
                //发送备款账户变更通知
                StringBuilder sb = new StringBuilder("\n");
                sb.append("【资金账户余额变更】").append("\n");
                sb.append("资金账户名称：").append(updateTransSuccessRespVo.getReserveName()).append("\n");
                sb.append("余额变更为：").append(updateTransSuccessRespVo.getReserveAmount()).append("\n");
                wxSaasService.sendTextMessage(guid,sb.toString(), roomConversationId,clientIp);
            } else {
                log.info("交易成功，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateStatuResult.getCode(), updateStatuResult.getMsg());
            }

        } else if (tranType == TransferTypeEnum.REFUND.getType()) {
            JSONArray transferRecordList = transferJson.getJSONArray("transferRecordList");
            List<UpdateWalletTransStatusSuccessReqVo> updateList = new ArrayList<>();
            List<PayResultScreenshotVo> payResultScreenshotVoList = new ArrayList<>();
            List<CustBillReqVo> billList = new ArrayList<>();
            for (int i = 0; i < transferRecordList.length(); i++) {
                JSONObject transferRecord = transferRecordList.getJSONObject(i);
                UpdateWalletTransStatusSuccessReqVo updateTransStatus = new UpdateWalletTransStatusSuccessReqVo();
                updateTransStatus.setId(transferRecord.getString("id"));
                updateTransStatus.setCustomerReserveId(transferRecord.getString("customerReserveId"));
                updateTransStatus.setReabteAmount(transferRecord.getBigDecimal("rebateAmount"));
                updateTransStatus.setTruthAmount(transferRecord.getBigDecimal("rebateAmount"));
                updateTransStatus.setTransNo(transferSerial);
                updateTransStatus.setBizRequestNo(transferBizRequestNo);
                updateTransStatus.setTransType(TransferTypeEnum.REFUND.getType());
                updateTransStatus.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                updateTransStatus.setTranTime(tranTime);

                PayResultScreenshotVo vo = new PayResultScreenshotVo();
                vo.setTranTime(new Date());
                vo.setTranType(2);
                vo.setTranOutAdvId(String.valueOf(transferRecord.getLong("tranOutWalletId")));
                vo.setTranOutAdvName(transferRecord.getString("tranOutWalletName"));
                vo.setAmount(transferRecord.getBigDecimal("amount"));
                payResultScreenshotVoList.add(vo);


                CustBillReqVo bill = new CustBillReqVo();
                bill.setTranContent(BillType.WALLET_REFUND.getDesc());
                bill.setTranCode(BillType.WALLET_REFUND.getCode());
                bill.setTranOutId(String.valueOf(transferRecord.getLong("tranOutWalletId")));
                bill.setTranOutName(transferRecord.getString("tranOutWalletName"));
                bill.setReserveFundId(transferRecord.getString("customerReserveId"));
                bill.setTranAmount(transferRecord.getBigDecimal("amount"));
                bill.setTranInId(String.valueOf(transferRecord.getLong("tranInWalletId")));
                bill.setTranInName(transferRecord.getString("tranInWalletName"));
                bill.setTruthAmount(transferRecord.getBigDecimal("rebateAmount"));
                bill.setTranId(transferRecord.getString("id"));
                bill.setTranNo(transferSerial);
                bill.setTranTime(DateUtils.strToDateTime(tranTime, DateUtils.DATETIME_FORMAT));
                bill.setCustId(transferRecord.getString("custId"));
                bill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
                billList.add(bill);

                JSONArray transferDetailArray = transferRecord.getJSONArray("transferDetail");
                List<AddWalletTransRecordDetailReqVo> detailList = new ArrayList<>();
                for (int j = 0; j < transferDetailArray.length(); j++) {
                    JSONObject detailJson = transferDetailArray.getJSONObject(j);
                    AddWalletTransRecordDetailReqVo addTransDetail = new AddWalletTransRecordDetailReqVo();
                    addTransDetail.setCustId(detailJson.getString("custId"));
                    addTransDetail.setWalletId(detailJson.getLong("walletId"));
                    addTransDetail.setAgentName(detailJson.getString("agentName"));
                    addTransDetail.setAgentId(detailJson.getLong("agentId"));
                    addTransDetail.setCustomerReserveId(detailJson.getString("customerReserveId"));
                    addTransDetail.setWalletName(detailJson.getString("walletName"));
                    addTransDetail.setCustomerReserveName(detailJson.getString("customerReserveName"));
                    addTransDetail.setAmount(detailJson.getBigDecimal("amount"));
                    addTransDetail.setRebateAmount(detailJson.getBigDecimal("rebateAmount"));
                    addTransDetail.setRebatePolicy(detailJson.getBigDecimal("rebatePolicy"));
                    addTransDetail.setRebateTypeName(detailJson.getString("rebateTypeName"));
                    addTransDetail.setTranId(detailJson.getString("tranId"));
                    addTransDetail.setTransNo(transferSerial);
                    addTransDetail.setTranOutId(detailJson.getString("tranOutId"));
                    addTransDetail.setPlatformName(detailJson.getString("platformName"));
                    addTransDetail.setTranType(detailJson.getInt("tranType"));
                    addTransDetail.setTranTime(tranTime);
                    detailList.add(addTransDetail);
                }
                updateTransStatus.setDetailList(detailList);
                JSONArray transferWalletRecordArray = dataJson.getJSONArray("transfer_wallet_record_list");
                List<AddWalletTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                for (int j = 0; j < transferWalletRecordArray.length(); j++) {
                    JSONObject transferWalletRecord = transferWalletRecordArray.getJSONObject(j);
                    if (transferWalletRecord.getLong("sub_wallet_id") == transferRecord.getLong("tranOutWalletId")) {
                        JSONArray transferCapitalRecordArray = transferWalletRecord.getJSONArray("transfer_capital_record_list");
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddWalletTransRecordCapitalReqVo capitalDetail = new AddWalletTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setTranTime(tranTime);
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranInWalletName(transferRecord.getString("tranInWalletName"));
                            capitalDetail.setTranInWalletId(transferRecord.getLong("tranInWalletId"));
                            capitalDetail.setTranOutWalletId(transferRecord.getLong("tranOutWalletId"));
                            capitalDetail.setTranOutWalletName(transferRecord.getString("tranOutWalletName"));
                            capitalDetail.setTranType(TransferTypeEnum.REFUND.getType());
                            capitalList.add(capitalDetail);
                        }
                        updateTransStatus.setCapitalList(capitalList);
                    }
                }
                updateList.add(updateTransStatus);
            }
            String transactionSeq = UUidUtil.getUUid();
            String tranVoucher = GenerateScreenshotUtil.generate(payResultScreenshotVoList, transactionSeq, agentDomain,
                    baseConfig.oceanTransPicPath,baseConfig.tosVideoBucketDomain, baseConfig.tosEndpoint, baseConfig.tosRegion);
            updateList.forEach(updatebean -> {
                updatebean.setTranVoucher(tranVoucher);
            });
            //更新备款+备款交易明细+交易记录 状态+交易明明记录
            UpdateWalletTransStatusReqVo updateReqVo = new UpdateWalletTransStatusReqVo();
            updateReqVo.setList(updateList);
            updateReqVo.setBillList(billList);
            updateReqVo.setCustomerReserveId(customerReserveId);
            updateReqVo.setTotalRebateAmount(totalRebateAmount);
            Result<UpdateTransSuccessRespVo> updateStatuResult = walletTransRecordFeginService.updateSuccessStatus(updateReqVo);
            if (updateStatuResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                UpdateTransSuccessRespVo updateTransSuccessRespVo = updateStatuResult.getData();
                //发送微信消息 截图
                JSONObject uploadJson = wxSaasService.cdnC2cUpload(guid, DateUtils.dateToStr(new Date()).concat("/").concat(transactionSeq.concat(".jpg")), clientIp);
                if (uploadJson!=null){
                    wxSaasService.sendImage(guid,roomConversationId, uploadJson.getString("file_id"), uploadJson.getInt("file_size"),
                            uploadJson.getInt("image_width"), uploadJson.getInt("image_height"), uploadJson.getString("aes_key"), uploadJson.getString("file_md5"), clientIp,tranVoucher);
                }else{
                    log.info("微信cdn图片上传失败！");
                }
                //发送备款账户变更通知
                StringBuilder sb = new StringBuilder("\n");
                sb.append("【资金账户余额变更】").append("\n");
                sb.append("资金账户名称：").append(updateTransSuccessRespVo.getReserveName()).append("\n");
                sb.append("余额变更为：").append(updateTransSuccessRespVo.getReserveAmount()).append("\n");
                wxSaasService.sendTextMessage(guid,sb.toString(), roomConversationId,clientIp);
            } else {
                log.info("交易成功，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateStatuResult.getCode(), updateStatuResult.getMsg());
            }

        }
    }


    private void transferFail(JSONObject transferJson, TransferTypeEnum typeEnum, JSONObject dataJson, String transferBizRequestNo) {
        int tranType = transferJson.getInt("tranType");
        String guid = transferJson.getString("guid");
        String clientIp = transferJson.getString("ip");
        String roomConversationId = transferJson.getString("roomConversationId");
        String senderName = transferJson.getString("senderName");
        String customerReserveId = transferJson.getString("customerReserveId");
        String groupName = transferJson.optString("groupName");
        String custName = transferJson.optString("custName");
        Long corporateId = transferJson.getLong("corporateId");
        String responsOpenUserId = transferJson.getString("responsOpenUserId");
        BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
        if (tranType == TransferTypeEnum.RECHARGE.getType()) {
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            String[] ids = new String[transferRecordArray.length()];
            UpdateWalletTransRecordFailStatusReqVo updateFailStatus = new UpdateWalletTransRecordFailStatusReqVo();
            StringBuilder failReason = new StringBuilder();
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                ids[i] = transferRecord.getString("id");
                JSONObject transferDetailJson = transferRecord.getJSONObject("transferDetail");
                JSONArray transferWalletRecordArray = dataJson.getJSONArray("transfer_wallet_record_list");
                List<AddWalletTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                for (int j = 0; j < transferWalletRecordArray.length(); j++) {
                    JSONObject transferWalletRecord = transferWalletRecordArray.getJSONObject(j);
                    Long subWalletId = transferWalletRecord.getLong("sub_wallet_id");
                    if (subWalletId == transferDetailJson.getLong("walletId")) {
                        JSONArray transferCapitalRecordArray = transferWalletRecord.getJSONArray("transfer_capital_record_list");
                        failReason.append("钱包账户：").append(subWalletId).append(",");
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddWalletTransRecordCapitalReqVo capitalDetail = new AddWalletTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            failReason.append("资金类型：").append(CapitalType.getNameByCode(capitalRecord.getString("capital_type"))).append(",");
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            failReason.append("失败原因：").append(capitalRecord.getString("fail_reason")).append(",");
                            capitalDetail.setTranInWalletName(transferRecord.getString("tranInWalletName"));
                            capitalDetail.setTranInWalletId(transferRecord.getLong("tranInWalletId"));
                            capitalDetail.setTranOutWalletId(transferRecord.getLong("tranOutWalletId"));
                            capitalDetail.setTranOutWalletName(transferRecord.getString("tranOutWalletName"));
                            capitalDetail.setTranType(TransferTypeEnum.RECHARGE.getType());
                            capitalList.add(capitalDetail);
                        }
                        String failStr = failReason.toString();
                        failReason.deleteCharAt(failStr.lastIndexOf(","));
                        failReason.append(";");
                        updateFailStatus.setCapitalList(capitalList);
                    }
                }
            }
            updateFailStatus.setIds(ids);
            updateFailStatus.setBizRequestNo(transferBizRequestNo);
            updateFailStatus.setCustomerReserveId(customerReserveId);
            updateFailStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
            updateFailStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
            updateFailStatus.setReason("巨量查询转账单返回失败");
            updateFailStatus.setRebateAmount(totalRebateAmount);
            Result<Integer> updateFailStatusResult = walletTransRecordFeginService.updateFailStatus(updateFailStatus);
            if (!updateFailStatusResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {

                log.error("交易失败，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateFailStatusResult.getCode(), updateFailStatusResult.getMsg());
            }
            wxSaasService.sendTextMessage(guid,"充值失败，请联系销售处理！", roomConversationId,clientIp);
            //  发送飞书消息
            feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "钱包充值字节返回失败,原因："+failReason, typeEnum);

        } else if (tranType == TransferTypeEnum.REFUND.getType()) {
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            String[] ids = new String[transferRecordArray.length()];
            UpdateWalletTransRecordFailStatusReqVo updateFailStatus = new UpdateWalletTransRecordFailStatusReqVo();
            StringBuilder failReason = new StringBuilder();
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                ids[i] = transferRecord.getString("id");
                JSONArray transferWalletRecordArray = dataJson.getJSONArray("transfer_wallet_record_list");
                List<AddWalletTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                for (int j = 0; j < transferWalletRecordArray.length(); j++) {
                    JSONObject transferWalletRecord = transferWalletRecordArray.getJSONObject(j);
                    Long subWalletId = transferWalletRecord.getLong("sub_wallet_id");
                    if (subWalletId == transferRecord.getLong("tranOutWalletId")) {
                        JSONArray transferCapitalRecordArray = transferWalletRecord.getJSONArray("transfer_capital_record_list");
                        failReason.append("钱包账户：").append(subWalletId).append(",");
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddWalletTransRecordCapitalReqVo capitalDetail = new AddWalletTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            failReason.append("资金类型：").append(CapitalType.getNameByCode(capitalRecord.getString("capital_type"))).append(",");
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            failReason.append("失败原因：").append(capitalRecord.getString("fail_reason")).append(",");
                            capitalDetail.setTranInWalletName(transferRecord.getString("tranInWalletName"));
                            capitalDetail.setTranInWalletId(transferRecord.getLong("tranInWalletId"));
                            capitalDetail.setTranOutWalletId(transferRecord.getLong("tranOutWalletId"));
                            capitalDetail.setTranOutWalletName(transferRecord.getString("tranOutWalletName"));
                            capitalDetail.setTranType(TransferTypeEnum.REFUND.getType());
                            capitalList.add(capitalDetail);
                        }
                        String failStr = failReason.toString();
                        failReason.deleteCharAt(failStr.lastIndexOf(","));
                        failReason.append(";");
                        updateFailStatus.setCapitalList(capitalList);
                    }
                }
            }
            updateFailStatus.setIds(ids);
            updateFailStatus.setBizRequestNo(transferBizRequestNo);
            updateFailStatus.setCustomerReserveId(customerReserveId);
            updateFailStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
            updateFailStatus.setTransType(TransferTypeEnum.REFUND.getType());
            updateFailStatus.setReason("巨量查询转账单返回失败");
            updateFailStatus.setRebateAmount(totalRebateAmount);
            Result<Integer> updateFailStatusResult = walletTransRecordFeginService.updateFailStatus(updateFailStatus);
            if (!updateFailStatusResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("交易失败，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateFailStatusResult.getCode(), updateFailStatusResult.getMsg());
            }
            wxSaasService.sendTextMessage(guid,"退款失败，请联系销售处理！", roomConversationId,clientIp);
            //  发送飞书消息
            feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "钱包退款字节返回失败,原因："+failReason, typeEnum);
        }

    }


    public void transferPart(JSONObject transferJson, String transferSerial, JSONObject dataJson, TransferTypeEnum typeEnum, String transferBizRequestNo) {
        int tranType = transferJson.getInt("tranType");
        String guid = transferJson.getString("guid");
        String clientIp = transferJson.getString("ip");
        String roomConversationId = transferJson.getString("roomConversationId");
        String senderName = transferJson.getString("senderName");
        String customerReserveId = transferJson.getString("customerReserveId");
        String groupName = transferJson.optString("groupName");
        String custName = transferJson.optString("custName");
        Long corporateId = transferJson.getLong("corporateId");
        String agentDomain = transferJson.getString("agentDomain");
        String responsOpenUserId = transferJson.getString("responsOpenUserId");
        BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
        String tranTime = dataJson.optString("transfer_finish_time");
        if (tranType == TransferTypeEnum.RECHARGE.getType()) {
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            List<UpdateWalletTransStatusSuccessReqVo> updateSuccessList = new ArrayList<>();
            List<PayResultScreenshotVo> payResultScreenshotVoList = new ArrayList<>();
            StringBuilder sb = new StringBuilder("\n");
            sb.append(typeEnum.getName()).append("部分成功，部分失败").append("\n");

            StringBuilder feishuMsg = new StringBuilder();
            feishuMsg.append("客户（").append(custName).append("）在群聊（").append(groupName).append("）内发起（")
                    .append(typeEnum.getName()).append("），").append(typeEnum.getName()).append("部分成功部分失败");
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                JSONObject transferDetailJson = transferRecord.getJSONObject("transferDetail");
                JSONArray transferWalletRecordArray = dataJson.getJSONArray("transfer_wallet_record_list");
                for (int j = 0; j < transferWalletRecordArray.length(); j++) {
                    JSONObject transferWalletRecord = transferWalletRecordArray.getJSONObject(j);
                    if (transferWalletRecord.getLong("sub_wallet_id") == transferDetailJson.getLong("walletId")
                            && transferWalletRecord.getString("transfer_status").equals("TRANSFER_SUCCESS")) {
                        UpdateWalletTransStatusSuccessReqVo updateSuccess = new UpdateWalletTransStatusSuccessReqVo();
                        updateSuccess.setId(transferRecord.getString("id"));
                        updateSuccess.setCustomerReserveId(transferRecord.getString("customerReserveId"));
                        updateSuccess.setReabteAmount(transferRecord.getBigDecimal("rebateAmount"));
                        updateSuccess.setTruthAmount(transferRecord.getBigDecimal("rebateAmount"));
                        updateSuccess.setBizRequestNo(transferBizRequestNo);
                        updateSuccess.setTransNo(transferSerial);
                        updateSuccess.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                        updateSuccess.setTransType(TransferTypeEnum.RECHARGE.getType());
                        updateSuccess.setTranTime(tranTime);

                        PayResultScreenshotVo vo = new PayResultScreenshotVo();
                        vo.setTranTime(new Date());
                        vo.setTranType(1);
                        vo.setTranInAdvId(String.valueOf(transferRecord.getLong("tranInWalletId")));
                        vo.setTranInAdvName(transferRecord.getString("tranInWalletName"));
                        vo.setAmount(transferRecord.getBigDecimal("amount"));
                        payResultScreenshotVoList.add(vo);

                        sb.append("钱包名称:").append(transferDetailJson.getString("walletName")).append("\n");
                        sb.append("钱包ID:").append(transferDetailJson.getLong("walletId")).append("\n");
                        sb.append("成功:").append(transferRecord.getBigDecimal("amount")).append(",").append("失败：").append("0").append("\n");
                        sb.append("失败原因请联系销售咨询");

                        feishuMsg.append("钱包名称:").append(transferDetailJson.getString("walletName")).append("\n");
                        feishuMsg.append("钱包ID:").append(transferDetailJson.getLong("walletId")).append("\n");
                        feishuMsg.append("成功:").append(transferRecord.getBigDecimal("amount")).append("\n");
                        feishuMsg.append("失败：").append("0").append("\n");
                        feishuMsg.append("原因：").append("\n");

                        AddWalletTransRecordDetailReqVo addTransDetail = new AddWalletTransRecordDetailReqVo();
                        addTransDetail.setCustId(transferDetailJson.getString("custId"));
                        addTransDetail.setWalletId(transferDetailJson.getLong("walletId"));
                        addTransDetail.setAgentName(transferDetailJson.getString("agentName"));
                        addTransDetail.setAgentId(transferDetailJson.getLong("agentId"));
                        addTransDetail.setCustomerReserveId(transferDetailJson.getString("customerReserveId"));
                        addTransDetail.setWalletName(transferDetailJson.getString("walletName"));
                        addTransDetail.setCustomerReserveName(transferDetailJson.getString("customerReserveName"));
                        addTransDetail.setAmount(transferDetailJson.getBigDecimal("amount"));
                        addTransDetail.setRebateAmount(transferDetailJson.getBigDecimal("rebateAmount"));
                        addTransDetail.setRebatePolicy(transferDetailJson.getBigDecimal("rebatePolicy"));
                        addTransDetail.setRebateTypeName(transferDetailJson.getString("rebateTypeName"));
                        addTransDetail.setTranId(transferDetailJson.getString("tranId"));
                        addTransDetail.setTransNo(transferSerial);
                        addTransDetail.setPlatformName(transferDetailJson.getString("platformName"));
                        addTransDetail.setTranType(transferDetailJson.getInt("tranType"));
                        addTransDetail.setTranTime(tranTime);

                        List<AddWalletTransRecordDetailReqVo> detailList = new ArrayList<>();
                        detailList.add(addTransDetail);
                        updateSuccess.setDetailList(detailList);
                        JSONArray transferCapitalRecordArray = transferWalletRecord.getJSONArray("transfer_capital_record_list");
                        List<AddWalletTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddWalletTransRecordCapitalReqVo capitalDetail = new AddWalletTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranTime(tranTime);
                            capitalDetail.setTranInWalletName(transferRecord.getString("tranInWalletName"));
                            capitalDetail.setTranInWalletId(transferRecord.getLong("tranInWalletId"));
                            capitalDetail.setTranOutWalletId(transferRecord.getLong("tranOutWalletId"));
                            capitalDetail.setTranOutWalletName(transferRecord.getString("tranOutWalletName"));
                            capitalDetail.setTranType(TransferTypeEnum.RECHARGE.getType());
                            capitalList.add(capitalDetail);
                        }
                        updateSuccess.setCapitalList(capitalList);
                        updateSuccessList.add(updateSuccess);
                    } else if (transferWalletRecord.getLong("sub_wallet_id") == transferDetailJson.getLong("walletId") &&
                            transferWalletRecord.getString("transfer_status").equals("TRANSFER_FAILED")) {
                        UpdateWalletTransStatusSuccessReqVo updateSuccess = new UpdateWalletTransStatusSuccessReqVo();
                        updateSuccess.setId(transferRecord.getString("id"));
                        updateSuccess.setTransNo(transferSerial);
                        updateSuccess.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                        updateSuccess.setTransType(TransferTypeEnum.RECHARGE.getType());
                        updateSuccess.setBizRequestNo(transferBizRequestNo);
                        updateSuccess.setTranTime(tranTime);
                        updateSuccess.setReason("巨量查询转账单返回失败");
                        JSONArray transferCapitalRecordArray = transferWalletRecord.getJSONArray("transfer_capital_record_list");
                        List<AddWalletTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddWalletTransRecordCapitalReqVo capitalDetail = new AddWalletTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranInWalletName(transferRecord.getString("tranInWalletName"));
                            capitalDetail.setTranInWalletId(transferRecord.getLong("tranInWalletId"));
                            capitalDetail.setTranTime(tranTime);
                            capitalDetail.setTranOutWalletId(transferRecord.getLong("tranOutWalletId"));
                            capitalDetail.setTranOutWalletName(transferRecord.getString("tranOutWalletName"));
                            capitalDetail.setTranType(TransferTypeEnum.RECHARGE.getType());
                            capitalDetail.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                            capitalList.add(capitalDetail);
                        }
                        updateSuccess.setCapitalList(capitalList);
                        sb.append("钱包名称:").append(transferDetailJson.getString("walletName")).append("\n");
                        sb.append("钱包ID:").append(transferDetailJson.getLong("walletId")).append("\n");
                        sb.append("成功：").append("0").append(",").append("失败：").append(transferRecord.getBigDecimal("amount").toString()).append("\n");
                        sb.append("失败原因: 请联系销售咨询").append("\n");

                        feishuMsg.append("钱包名称:").append(transferDetailJson.getString("walletName")).append("\n");
                        feishuMsg.append("钱包ID:").append(transferDetailJson.getLong("walletId")).append("\n");
                        feishuMsg.append("成功:").append(0).append("\n");
                        feishuMsg.append("失败：").append(transferRecord.getBigDecimal("amount").toString()).append("\n");
                        feishuMsg.append("原因：").append("\n");
                    } else if (transferWalletRecord.getLong("sub_wallet_id") == transferDetailJson.getLong("walletId") &&
                            transferWalletRecord.getString("transfer_status").equals("TRANSFER_PART")) {
                        BigDecimal amount = transferRecord.getBigDecimal("amount");
                        BigDecimal rebatePolicy = transferRecord.getBigDecimal("rebatePolicy");
                        String rebateTypeName = transferRecord.getString("rebateTypeName");
                        UpdateWalletTransStatusSuccessReqVo updateSuccess = new UpdateWalletTransStatusSuccessReqVo();
                        updateSuccess.setId(transferRecord.getString("id"));
                        updateSuccess.setCustomerReserveId(transferRecord.getString("customerReserveId"));
                        updateSuccess.setReabteAmount(transferRecord.getBigDecimal("rebateAmount"));
                        updateSuccess.setTransNo(transferSerial);
                        updateSuccess.setBizRequestNo(transferBizRequestNo);
                        updateSuccess.setTranStatus(TransferStatusEnum.TRANSFER_PART.getStatus());
                        updateSuccess.setTransType(TransferTypeEnum.RECHARGE.getType());
                        updateSuccess.setTranTime(tranTime);

                        AddWalletTransRecordDetailReqVo addTransDetail = new AddWalletTransRecordDetailReqVo();
                        addTransDetail.setCustId(transferDetailJson.getString("custId"));
                        addTransDetail.setWalletId(transferDetailJson.getLong("walletId"));
                        addTransDetail.setAgentName(transferDetailJson.getString("agentName"));
                        addTransDetail.setAgentId(transferDetailJson.getLong("agentId"));
                        addTransDetail.setCustomerReserveId(transferDetailJson.getString("customerReserveId"));
                        addTransDetail.setWalletName(transferDetailJson.getString("walletName"));
                        addTransDetail.setCustomerReserveName(transferDetailJson.getString("customerReserveName"));
                        addTransDetail.setRebatePolicy(transferDetailJson.getBigDecimal("rebatePolicy"));
                        addTransDetail.setRebateTypeName(transferDetailJson.getString("rebateTypeName"));
                        addTransDetail.setTranId(transferDetailJson.getString("tranId"));
                        addTransDetail.setTransNo(transferSerial);
                        addTransDetail.setPlatformName(transferDetailJson.getString("platformName"));
                        addTransDetail.setTranType(transferDetailJson.getInt("tranType"));
                        addTransDetail.setTranTime(tranTime);
                        JSONArray transferCapitalRecordArray = transferWalletRecord.getJSONArray("transfer_capital_record_list");
                        BigDecimal truthAmount = new BigDecimal("0");
                        BigDecimal totalSuccessAmount = new BigDecimal("0");
                        List<AddWalletTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                        sb.append("钱包名称:").append(transferDetailJson.getString("walletName")).append("\n");
                        sb.append("钱包ID:").append(transferDetailJson.getLong("walletId"));

                        feishuMsg.append("钱包名称:").append(transferDetailJson.getString("walletName")).append("\n");
                        feishuMsg.append("钱包ID:").append(transferDetailJson.getLong("walletId")).append("\n");
                        String failReson = "";
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            String capitalStatus = capitalRecord.getString("transfer_status");
                            BigDecimal capitalAmount = capitalRecord.getBigDecimal("transfer_amount");
                            AddWalletTransRecordCapitalReqVo capitalDetail = new AddWalletTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranInWalletName(transferRecord.getString("tranInWalletName"));
                            capitalDetail.setTranInWalletId(transferRecord.getLong("tranInWalletId"));
                            capitalDetail.setTranOutWalletId(transferRecord.getLong("tranOutWalletId"));
                            capitalDetail.setTranOutWalletName(transferRecord.getString("tranOutWalletName"));
                            capitalDetail.setTranTime(tranTime);
                            capitalDetail.setTranType(TransferTypeEnum.RECHARGE.getType());
                            failReson = capitalRecord.getString("fail_reason");
                            if (capitalStatus.equals("TRANSFER_SUCCESS")) {
                                totalSuccessAmount = totalSuccessAmount.add(capitalAmount.divide(new BigDecimal("100")));
                                //返点后金额
                                BigDecimal capitalRebateAmount = ReturnPointUtil.getPostReturnAmount(rebateTypeName, rebatePolicy, capitalAmount);
                                truthAmount = truthAmount.add(capitalRebateAmount.divide(new BigDecimal("100")));
                                capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            } else if (capitalStatus.equals("TRANSFER_FAILED")) {
                                capitalDetail.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                                capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            } else if (capitalStatus.equals("TRANSFER_PART")) {
                                capitalDetail.setTranStatus(TransferStatusEnum.TRANSFER_PART.getStatus());
                                capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            }
                            capitalList.add(capitalDetail);
                        }
                        sb.append("成功：").append(totalSuccessAmount.toString()).append(",").append("失败：").append(amount.subtract(totalSuccessAmount)).append("\n");
                        sb.append("失败原因:请联系销售咨询").append("\n");

                        feishuMsg.append("钱包名称:").append(transferDetailJson.getString("walletName")).append("\n");
                        feishuMsg.append("钱包ID:").append(transferDetailJson.getLong("walletId")).append("\n");
                        feishuMsg.append("成功:").append(totalSuccessAmount.toString()).append("\n");
                        feishuMsg.append("失败：").append(amount.subtract(totalSuccessAmount)).append("\n");
                        feishuMsg.append("原因：").append(failReson).append("\n");

                        addTransDetail.setAmount(totalSuccessAmount);
                        addTransDetail.setRebateAmount(truthAmount);
                        List<AddWalletTransRecordDetailReqVo> detailList = new ArrayList<>();
                        detailList.add(addTransDetail);
                        updateSuccess.setDetailList(detailList);
                        updateSuccess.setTruthAmount(truthAmount);
                        updateSuccess.setCapitalList(capitalList);
                        updateSuccessList.add(updateSuccess);

                        PayResultScreenshotVo vo = new PayResultScreenshotVo();
                        vo.setTranTime(new Date());
                        vo.setTranType(1);
                        vo.setTranInAdvId(String.valueOf(transferRecord.getLong("tranInWalletId")));
                        vo.setTranInAdvName(transferRecord.getString("tranInWalletName"));
                        vo.setAmount(transferRecord.getBigDecimal("amount"));
                        payResultScreenshotVoList.add(vo);
                    }
                }
            }

            String transactionSeq = UUidUtil.getUUid();
            String tranVoucher = GenerateScreenshotUtil.generate(payResultScreenshotVoList, transactionSeq, agentDomain,
                    baseConfig.oceanTransPicPath,baseConfig.tosVideoBucketDomain, baseConfig.tosEndpoint, baseConfig.tosRegion);
            updateSuccessList.forEach(updateTransStatus -> {
                if (updateTransStatus.getTranStatus() == TransferStatusEnum.SUCCESS.getStatus() || updateTransStatus.getTranStatus() == TransferStatusEnum.TRANSFER_PART.getStatus()) {
                    updateTransStatus.setTranVoucher(tranVoucher);
                }
            });
            //成功更新交易记录，并更新备款
            UpdateWalletTransStatusReqVo updateReqVo = new UpdateWalletTransStatusReqVo();
            updateReqVo.setList(updateSuccessList);
            updateReqVo.setCustomerReserveId(customerReserveId);
            updateReqVo.setTotalRebateAmount(totalRebateAmount);
            Result<UpdateTransSuccessRespVo> updateStatuResult = walletTransRecordFeginService.updateSuccessStatus(updateReqVo);
            if (updateStatuResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                UpdateTransSuccessRespVo updateTransSuccessRespVo = updateStatuResult.getData();
                //发送微信消息 截图
                JSONObject uploadJson = wxSaasService.cdnC2cUpload(guid, DateUtils.dateToStr(new Date()).concat("/").concat(transactionSeq.concat(".jpg")), clientIp);
                if (uploadJson!=null){
                    wxSaasService.sendImage(guid,roomConversationId, uploadJson.getString("file_id"), uploadJson.getInt("file_size"),
                            uploadJson.getInt("image_width"), uploadJson.getInt("image_height"), uploadJson.getString("aes_key"), uploadJson.getString("file_md5"), clientIp,tranVoucher);
                }else{
                    log.info("微信cdn图片上传失败！");
                }
                //发送备款账户变更通知
                sb.append("资金账户名称：").append(updateTransSuccessRespVo.getReserveName()).append("\n");
                sb.append("余额变更为：").append(updateTransSuccessRespVo.getReserveAmount()).append("\n");
                wxSaasService.sendTextMessage(guid,sb.toString(), roomConversationId,clientIp);
            } else {
                log.info("交易成功，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateStatuResult.getCode(), updateStatuResult.getMsg());
            }
            //发送部分成功部分失败的飞书消息
            feishuMessageTemplateUtil.sendTransPartMsg(groupName, custName, corporateId, responsOpenUserId, feishuMsg.toString(), typeEnum);
        } else if (tranType == TransferTypeEnum.REFUND.getType()) {
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            List<UpdateWalletTransStatusSuccessReqVo> updateSuccessList = new ArrayList<>();
            List<PayResultScreenshotVo> payResultScreenshotVoList = new ArrayList<>();
            StringBuilder sb = new StringBuilder("\n");
            sb.append(typeEnum.getName()).append("部分成功，部分失败");
            StringBuilder feishuMsg = new StringBuilder();
            feishuMsg.append("客户（").append(custName).append("）在群聊（").append(groupName).append("）内发起（")
                    .append(typeEnum.getName()).append("），").append(typeEnum.getName()).append("部分成功部分失败");
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                JSONArray transferWalletRecordArray = dataJson.getJSONArray("transfer_wallet_record_list");
                for (int j = 0; j < transferWalletRecordArray.length(); j++) {
                    JSONObject transferWalletRecord = transferWalletRecordArray.getJSONObject(j);
                    if (transferWalletRecord.getLong("sub_wallet_id") == transferRecord.getLong("tranOutWalletId")
                            && transferWalletRecord.getString("transfer_status").equals("TRANSFER_SUCCESS")) {
                        UpdateWalletTransStatusSuccessReqVo updateSuccess = new UpdateWalletTransStatusSuccessReqVo();
                        updateSuccess.setId(transferRecord.getString("id"));
                        updateSuccess.setCustomerReserveId(transferRecord.getString("customerReserveId"));
                        updateSuccess.setReabteAmount(transferRecord.getBigDecimal("rebateAmount"));
                        updateSuccess.setTruthAmount(transferRecord.getBigDecimal("rebateAmount"));
                        updateSuccess.setTransNo(transferSerial);
                        updateSuccess.setBizRequestNo(transferBizRequestNo);
                        updateSuccess.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                        updateSuccess.setTransType(TransferTypeEnum.REFUND.getType());
                        updateSuccess.setTranTime(tranTime);

                        PayResultScreenshotVo vo = new PayResultScreenshotVo();
                        vo.setTranTime(new Date());
                        vo.setTranType(2);
                        vo.setTranOutAdvId(String.valueOf(transferRecord.getLong("tranOutWalletId")));
                        vo.setTranOutAdvName(transferRecord.getString("tranOutWalletName"));
                        vo.setAmount(transferRecord.getBigDecimal("amount"));
                        payResultScreenshotVoList.add(vo);
                        sb.append("钱包名称:").append(transferRecord.getString("tranOutWalletName")).append("\n");
                        sb.append("钱包ID:").append(transferRecord.getLong("tranOutWalletId")).append("\n");
                        sb.append("成功:").append(transferRecord.getBigDecimal("amount")).append(",").append("失败：").append("0").append("\n");
                        sb.append("失败原因: 请联系销售咨询").append("\n");

                        feishuMsg.append("钱包名称:").append(transferRecord.getString("tranOutWalletName")).append("\n");
                        feishuMsg.append("钱包ID:").append(transferRecord.getLong("tranOutWalletId")).append("\n");
                        feishuMsg.append("成功:").append(transferRecord.getBigDecimal("amount")).append("\n");
                        feishuMsg.append("失败：").append("0").append("\n");
                        feishuMsg.append("原因：").append("\n");


                        JSONArray transferDetailArray = transferJson.getJSONArray("transferDetail");
                        List<AddWalletTransRecordDetailReqVo> detailList = new ArrayList<>();
                        for (int k = 0; k < transferDetailArray.length(); k++) {
                            JSONObject detailJson = transferDetailArray.getJSONObject(k);
                            AddWalletTransRecordDetailReqVo addTransDetail = new AddWalletTransRecordDetailReqVo();
                            addTransDetail.setCustId(detailJson.getString("custId"));
                            addTransDetail.setAcctTypeName(detailJson.getString("acctTypeName"));
                            addTransDetail.setAcctTypeId(detailJson.getLong("acctTypeId"));
                            addTransDetail.setWalletId(detailJson.getLong("walletId"));
                            addTransDetail.setAgentName(detailJson.getString("agentName"));
                            addTransDetail.setAgentId(detailJson.getLong("agentId"));
                            addTransDetail.setCustomerReserveId(detailJson.getString("customerReserveId"));
                            addTransDetail.setWalletName(detailJson.getString("walletName"));
                            addTransDetail.setCustomerReserveName(detailJson.getString("customerReserveName"));
                            addTransDetail.setAmount(detailJson.getBigDecimal("amount"));
                            addTransDetail.setRebateAmount(detailJson.getBigDecimal("rebateAmount"));
                            addTransDetail.setRebatePolicy(detailJson.getBigDecimal("rebatePolicy"));
                            addTransDetail.setRebateTypeName(detailJson.getString("rebateTypeName"));
                            addTransDetail.setTranId(detailJson.getString("tranId"));
                            addTransDetail.setTransNo(transferSerial);
                            addTransDetail.setTranOutId(detailJson.getString("tranOutId"));
                            addTransDetail.setPlatformName(detailJson.getString("platformName"));
                            addTransDetail.setTranType(detailJson.getInt("tranType"));
                            addTransDetail.setTranTime(tranTime);
                            detailList.add(addTransDetail);
                        }
                        updateSuccess.setDetailList(detailList);
                        JSONArray transferCapitalRecordArray = transferWalletRecord.getJSONArray("transfer_capital_record_list");
                        List<AddWalletTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddWalletTransRecordCapitalReqVo capitalDetail = new AddWalletTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranInWalletName(transferRecord.getString("tranInWalletName"));
                            capitalDetail.setTranTime(tranTime);
                            capitalDetail.setTranInWalletId(transferRecord.getLong("tranInWalletId"));
                            capitalDetail.setTranOutWalletId(transferRecord.getLong("tranOutWalletId"));
                            capitalDetail.setTranOutWalletName(transferRecord.getString("tranOutWalletName"));
                            capitalDetail.setTranType(TransferTypeEnum.REFUND.getType());
                            capitalList.add(capitalDetail);
                        }
                        updateSuccess.setCapitalList(capitalList);
                        updateSuccessList.add(updateSuccess);
                    } else if (transferWalletRecord.getLong("sub_wallet_id") == transferRecord.getLong("tranOutWalletId") &&
                            transferWalletRecord.getString("transfer_status").equals("TRANSFER_FAILED")) {
                        UpdateWalletTransStatusSuccessReqVo updateSuccess = new UpdateWalletTransStatusSuccessReqVo();
                        updateSuccess.setId(transferRecord.getString("id"));
                        updateSuccess.setTransNo(transferSerial);
                        updateSuccess.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                        updateSuccess.setTransType(TransferTypeEnum.REFUND.getType());
                        updateSuccess.setBizRequestNo(transferBizRequestNo);
                        updateSuccess.setTranTime(tranTime);
                        updateSuccess.setReason("巨量查询转账单返回失败");
                        JSONArray transferCapitalRecordArray = transferWalletRecord.getJSONArray("transfer_capital_record_list");
                        List<AddWalletTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            AddWalletTransRecordCapitalReqVo capitalDetail = new AddWalletTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranInWalletName(transferRecord.getString("tranInWalletName"));
                            capitalDetail.setTranInWalletId(transferRecord.getLong("tranInWalletId"));
                            capitalDetail.setTranTime(tranTime);
                            capitalDetail.setTranOutWalletId(transferRecord.getLong("tranOutWalletId"));
                            capitalDetail.setTranOutWalletName(transferRecord.getString("tranOutWalletName"));
                            capitalDetail.setTranType(TransferTypeEnum.REFUND.getType());
                            capitalDetail.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                            capitalList.add(capitalDetail);
                        }
                        updateSuccess.setCapitalList(capitalList);
                        sb.append("钱包名称:").append(transferRecord.getString("tranOutWalletName")).append("\n");
                        sb.append("钱包ID:").append(transferRecord.getLong("tranOutWalletId")).append("\n");
                        sb.append("成功：").append("0").append(",").append("失败：").append(transferRecord.getBigDecimal("amount").toString()).append("\n");
                        sb.append("失败原因请联系销售咨询");

                        feishuMsg.append("钱包名称:").append(transferRecord.getString("tranOutWalletName")).append("\n");
                        feishuMsg.append("钱包ID:").append(transferRecord.getLong("tranOutWalletId")).append("\n");
                        feishuMsg.append("成功:").append(0).append("\n");
                        feishuMsg.append("失败：").append(transferRecord.getBigDecimal("amount").toString()).append("\n");
                        feishuMsg.append("原因：").append("\n");
                        updateSuccessList.add(updateSuccess);
                    } else if (transferWalletRecord.getLong("sub_wallet_id") == transferRecord.getLong("tranOutWalletId") &&
                            transferWalletRecord.getString("transfer_status").equals("TRANSFER_PART")) {
                        BigDecimal amount = transferRecord.getBigDecimal("amount");
                        UpdateWalletTransStatusSuccessReqVo updateSuccess = new UpdateWalletTransStatusSuccessReqVo();
                        updateSuccess.setId(transferRecord.getString("id"));
                        updateSuccess.setCustomerReserveId(transferRecord.getString("customerReserveId"));
                        updateSuccess.setReabteAmount(transferRecord.getBigDecimal("rebateAmount"));
                        updateSuccess.setTransNo(transferSerial);
                        updateSuccess.setBizRequestNo(transferBizRequestNo);
                        updateSuccess.setTranStatus(TransferStatusEnum.TRANSFER_PART.getStatus());
                        updateSuccess.setTransType(TransferTypeEnum.REFUND.getType());
                        updateSuccess.setTranTime(tranTime);

                        List<AddWalletTransRecordDetailReqVo> detailList = new ArrayList<>();
                        BigDecimal totalSuccessAmount = new BigDecimal("0");
                        List<AddWalletTransRecordCapitalReqVo> capitalList = new ArrayList<>();
                        sb.append("钱包名称:").append(transferRecord.getString("tranOutWalletName")).append("\n");
                        sb.append("钱包ID:").append(transferRecord.getLong("tranOutWalletId"));
                        feishuMsg.append("钱包名称:").append(transferRecord.getString("tranOutWalletName")).append("\n");
                        feishuMsg.append("钱包ID:").append(transferRecord.getString("tranOutWalletId")).append("\n");
                        String failReson = "";
                        JSONArray transferCapitalRecordArray = transferWalletRecord.getJSONArray("transfer_capital_record_list");
                        for (int k = 0; k < transferCapitalRecordArray.length(); k++) {
                            JSONObject capitalRecord = transferCapitalRecordArray.getJSONObject(k);
                            String capitalStatus = capitalRecord.getString("transfer_status");
                            BigDecimal capitalAmount = capitalRecord.getBigDecimal("transfer_amount");
                            AddWalletTransRecordCapitalReqVo capitalDetail = new AddWalletTransRecordCapitalReqVo();
                            capitalDetail.setTranId(transferRecord.getString("id"));
                            capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            capitalDetail.setAmount(capitalRecord.getBigDecimal("transfer_amount").divide(new BigDecimal(100)));
                            capitalDetail.setTranCapitalType(capitalRecord.getString("capital_type"));
                            capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            capitalDetail.setTranInWalletName(transferRecord.getString("tranInWalletName"));
                            capitalDetail.setTranInWalletId(transferRecord.getLong("tranInWalletId"));
                            capitalDetail.setTranTime(tranTime);
                            capitalDetail.setTranOutWalletId(transferRecord.getLong("tranOutWalletId"));
                            capitalDetail.setTranOutWalletName(transferRecord.getString("tranOutWalletName"));
                            capitalDetail.setTranType(TransferTypeEnum.REFUND.getType());
                            failReson = capitalRecord.getString("fail_reason");
                            if (capitalStatus.equals("TRANSFER_SUCCESS")) {
                                totalSuccessAmount = totalSuccessAmount.add(capitalAmount.divide(new BigDecimal("100")));
                                capitalDetail.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
                            } else if (capitalStatus.equals("TRANSFER_FAILED")) {
                                capitalDetail.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                                capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            } else if (capitalStatus.equals("TRANSFER_PART")) {
                                capitalDetail.setTranStatus(TransferStatusEnum.TRANSFER_PART.getStatus());
                                capitalDetail.setReason(capitalRecord.getString("fail_reason"));
                            }
                            capitalList.add(capitalDetail);
                        }
                        updateSuccess.setCapitalList(capitalList);

                        PayResultScreenshotVo vo = new PayResultScreenshotVo();
                        vo.setTranTime(new Date());
                        vo.setTranType(2);
                        vo.setTranOutAdvId(String.valueOf(transferRecord.getLong("tranOutWalletId")));
                        vo.setTranOutAdvName(transferRecord.getString("tranOutWalletName"));
                        vo.setAmount(transferRecord.getBigDecimal("amount"));
                        payResultScreenshotVoList.add(vo);

                        sb.append("成功：").append(totalSuccessAmount.toString()).append(",").append("失败：").append(amount.subtract(totalSuccessAmount)).append("\n");
                        sb.append("失败原因: 请联系销售咨询").append("\n");
                        feishuMsg.append("钱包名称:").append(transferRecord.getString("tranOutWalletName")).append("\n");
                        feishuMsg.append("钱包ID:").append(transferRecord.getLong("tranOutWalletId")).append("\n");
                        feishuMsg.append("成功:").append(totalSuccessAmount.toString()).append("\n");
                        feishuMsg.append("失败：").append(amount.subtract(totalSuccessAmount)).append("\n");
                        feishuMsg.append("原因：").append(failReson).append("\n");

                        JSONObject rechargeListJson = transferJson.getJSONObject("rechargeList");
                        JSONArray walletIdRechargeArray = rechargeListJson.getJSONArray(transferRecord.getLong("tranOutWalletId") + "");
                        List<Map<String, Object>> transferOutRefundDetailList = new ArrayList<>();
                        BigDecimal transferOutAmount = totalSuccessAmount;
                        for (int k = 0; k < walletIdRechargeArray.length(); k++) {
                            Map<String, Object> transferOutDetailMap = new HashMap<>();
                            JSONObject rechargeDetail = walletIdRechargeArray.getJSONObject(k);
                            if (rechargeDetail.getBigDecimal("amount").compareTo(rechargeDetail.getBigDecimal("refundAmount")) == 0) {
                                continue;
                            } else if (rechargeDetail.getBigDecimal("amount").compareTo(rechargeDetail.getBigDecimal("refundAmount")) > 0) {
                                BigDecimal canRefundAmount = rechargeDetail.getBigDecimal("amount").subtract(rechargeDetail.getBigDecimal("refundAmount"));
                                if (canRefundAmount.compareTo(BigDecimal.ZERO) == 0) {
                                    continue;
                                }
                                // 如果转出金额大于可转金额
                                if (transferOutAmount.compareTo(canRefundAmount) > 0) {
                                    transferOutDetailMap.put("amount", canRefundAmount);
                                    transferOutDetailMap.put("rebateTypeName", rechargeDetail.getString("rebateTypeName"));
                                    transferOutDetailMap.put("rebatePolicy", rechargeDetail.getBigDecimal("rebatePolicy"));
                                    transferOutDetailMap.put("customerReserveId", rechargeDetail.getString("customerReserveId"));
                                    transferOutDetailMap.put("customerReserveName", rechargeDetail.getString("customerReserveName"));
                                    transferOutDetailMap.put("custId", rechargeDetail.getString("custId"));
                                    transferOutDetailMap.put("id", rechargeDetail.getString("id"));
                                    transferOutDetailMap.put("transNo", rechargeDetail.getString("transNo"));
                                    transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                                    transferOutRefundDetailList.add(transferOutDetailMap);
                                    continue;
                                } else if (transferOutAmount.compareTo(canRefundAmount) < 0 || transferOutAmount.compareTo(canRefundAmount) == 0) {
                                    // 如果转出金额小于等于可转金额
                                    transferOutDetailMap.put("amount", transferOutAmount);
                                    transferOutDetailMap.put("rebateTypeName", rechargeDetail.getString("rebateTypeName"));
                                    transferOutDetailMap.put("rebatePolicy", rechargeDetail.getBigDecimal("rebatePolicy"));
                                    transferOutDetailMap.put("customerReserveId", rechargeDetail.getString("customerReserveId"));
                                    transferOutDetailMap.put("customerReserveName", rechargeDetail.getString("customerReserveName"));
                                    transferOutDetailMap.put("custId", rechargeDetail.getString("custId"));
                                    transferOutDetailMap.put("id", rechargeDetail.getString("id"));
                                    transferOutDetailMap.put("transNo", rechargeDetail.getString("transNo"));
                                    transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                                    transferOutRefundDetailList.add(transferOutDetailMap);
                                    break;
                                }
                            } else {
                                continue;
                            }
                        }
                        BigDecimal truthAmount = new BigDecimal("0");
                        for (int k = 0; k < transferOutRefundDetailList.size(); k++) {
                            Map<String, Object> transferOutRefundDetailMap = transferOutRefundDetailList.get(k);
                            BigDecimal rebatePolicy = (BigDecimal) transferOutRefundDetailMap.get("rebatePolicy");
                            BigDecimal rechargeAmount = (BigDecimal) transferOutRefundDetailMap.get("amount");
                            String rebateTypeName = (String) transferOutRefundDetailMap.get("rebateTypeName");
                            BigDecimal pointAmount = ReturnPointUtil.getPostReturnAmount(rebateTypeName, rebatePolicy, rechargeAmount);
                            truthAmount = truthAmount.add(pointAmount);
                            AddWalletTransRecordDetailReqVo addTransDetail = new AddWalletTransRecordDetailReqVo();
                            addTransDetail.setCustId(transferRecord.getString("custId"));
                            addTransDetail.setAcctTypeName(transferRecord.getString("acctTypeName"));
                            addTransDetail.setAcctTypeId(transferRecord.getLong("acctTypeId"));
                            addTransDetail.setWalletId(transferRecord.getLong("tranOutWalletId"));
                            addTransDetail.setAgentName(transferRecord.getString("agentName"));
                            addTransDetail.setAgentId(transferRecord.getLong("agentId"));
                            addTransDetail.setCustomerReserveId((String) transferOutRefundDetailMap.get("customerReserveId"));
                            addTransDetail.setWalletName(transferRecord.getString("tranInWalletName"));
                            addTransDetail.setCustomerReserveName((String) transferOutRefundDetailMap.get("customerReserveName"));
                            addTransDetail.setAmount((BigDecimal) transferOutRefundDetailMap.get("amount"));
                            addTransDetail.setRebateAmount(pointAmount);
                            addTransDetail.setRebatePolicy(rebatePolicy);
                            addTransDetail.setRebateTypeName((String) transferOutRefundDetailMap.get("rebateTypeName"));
                            addTransDetail.setTranId(transferRecord.getString("id"));
                            addTransDetail.setTransNo(transferSerial);
                            addTransDetail.setTranOutId((String) transferOutRefundDetailMap.get("transNo"));
                            addTransDetail.setPlatformName("巨量引擎");
                            addTransDetail.setTranType(TransferTypeEnum.REFUND.getType());
                            addTransDetail.setTranTime(tranTime);
                            detailList.add(addTransDetail);
                        }
                        updateSuccess.setDetailList(detailList);
                        updateSuccess.setTruthAmount(truthAmount);
                        updateSuccessList.add(updateSuccess);
                    }
                }
            }
            String transactionSeq = UUidUtil.getUUid();
            String tranVoucher = GenerateScreenshotUtil.generate(payResultScreenshotVoList, transactionSeq, agentDomain,
                    baseConfig.oceanTransPicPath,baseConfig.tosVideoBucketDomain, baseConfig.tosEndpoint, baseConfig.tosRegion);
            updateSuccessList.forEach(updateTransStatus -> {
                if (updateTransStatus.getTranStatus() == TransferStatusEnum.SUCCESS.getStatus() || updateTransStatus.getTranStatus() == TransferStatusEnum.TRANSFER_PART.getStatus()) {
                    updateTransStatus.setTranVoucher(tranVoucher);
                }
            });
            //成功更新交易记录，并更新备款
            UpdateWalletTransStatusReqVo updateReqVo = new UpdateWalletTransStatusReqVo();
            updateReqVo.setList(updateSuccessList);
            updateReqVo.setCustomerReserveId(customerReserveId);
            updateReqVo.setTotalRebateAmount(totalRebateAmount);
            Result<UpdateTransSuccessRespVo> updateStatuResult = walletTransRecordFeginService.updateSuccessStatus(updateReqVo);
            if (updateStatuResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                UpdateTransSuccessRespVo updateTransSuccessRespVo = updateStatuResult.getData();
                //发送微信消息 截图
                JSONObject uploadJson = wxSaasService.cdnC2cUpload(guid, DateUtils.dateToStr(new Date()).concat("/").concat(transactionSeq.concat(".jpg")), clientIp);
                if (uploadJson!=null){
                    wxSaasService.sendImage(guid,roomConversationId, uploadJson.getString("file_id"), uploadJson.getInt("file_size"),
                            uploadJson.getInt("image_width"), uploadJson.getInt("image_height"), uploadJson.getString("aes_key"), uploadJson.getString("file_md5"), clientIp,tranVoucher);
                }else{
                    log.info("微信cdn图片上传失败！");
                }
                //发送备款账户变更通知
                sb.append("资金账户名称：").append(updateTransSuccessRespVo.getReserveName()).append("\n");
                sb.append("余额变更为：").append(updateTransSuccessRespVo.getReserveAmount()).append("\n");
                wxSaasService.sendTextMessage(guid,sb.toString(), roomConversationId,clientIp);
            } else {
                log.info("交易成功，更新备款+备款交易明细+交易记录 状态+交易明明记录 失败！code:{},msg:{}", updateStatuResult.getCode(), updateStatuResult.getMsg());
            }
            //发送部分成功部分失败的飞书消息
            feishuMessageTemplateUtil.sendTransPartMsg(groupName, custName, corporateId, responsOpenUserId, feishuMsg.toString(), typeEnum);
        }
    }

    @Override
    public Map<String, BigDecimal> getWalletBalance(String accessToken, Long accountId, Long walletId, Long corporateId, String openUserId, String groupName, String custName, Integer retry) {
        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("Access-Token", accessToken);
        Map<String, BigDecimal> resultMap = null;
        try {
            List<Long> walletIds = new ArrayList<>();
            walletIds.add(walletId);
            String url = baseConfig.getWalletBalanceUrl + "?account_id=" + accountId + "&account_type=AGENT" + "&wallet_id_list=" + JsonUtils.toJson(walletIds);
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONObject sharedWalletBalanceInfoJson = dataJson.getJSONObject("shared_wallet_balance_info");
                if (!sharedWalletBalanceInfoJson.isNull(walletId.toString())) {
                    resultMap = new HashMap<>();
                    JSONObject balanceInfoJson = sharedWalletBalanceInfoJson.getJSONObject(walletId.toString());
                    JSONObject basicBalanceInfoJson = balanceInfoJson.getJSONObject("basic_balance_info");
                    JSONObject generalBalanceInfoJson = balanceInfoJson.getJSONObject("general_balance_info");
                    JSONObject adSharedBalanceInfoJson = generalBalanceInfoJson.getJSONObject("ad_shared_balance_info");
                    JSONObject adOnlyBalanceInfoJson = generalBalanceInfoJson.getJSONObject("ad_only_balance_info");
                    JSONObject ecpOnlyBalanceInfoJson = generalBalanceInfoJson.getJSONObject("ecp_only_balance_info");
                    JSONObject localOnlyBalanceInfoJson = generalBalanceInfoJson.getJSONObject("local_only_balance_info");
                    resultMap.put("ADALL_PrepayBidding", adSharedBalanceInfoJson.getBigDecimal("prepay_bidding_valid_balance"));
                    resultMap.put("ADALL_PrepayGeneral", adSharedBalanceInfoJson.getBigDecimal("prepay_general_valid_balance"));
                    resultMap.put("ADALL_CreditBidding", BigDecimal.ZERO);
                    resultMap.put("ADALL_CreditGeneral", BigDecimal.ZERO);
                    resultMap.put("ADALL_TotalBalance", adSharedBalanceInfoJson.getBigDecimal("total_balance"));
                    resultMap.put("ADALL_TotalValidBalance", adSharedBalanceInfoJson.getBigDecimal("total_valid_balance"));

                    resultMap.put("AD_PrepayBidding", adOnlyBalanceInfoJson.getBigDecimal("prepay_bidding_valid_balance"));
                    resultMap.put("AD_PrepayGeneral", adOnlyBalanceInfoJson.getBigDecimal("prepay_general_valid_balance"));
                    resultMap.put("AD_CreditBidding", adOnlyBalanceInfoJson.getBigDecimal("credit_bidding_valid_balance"));
                    resultMap.put("AD_CreditGeneral", adOnlyBalanceInfoJson.getBigDecimal("credit_general_valid_balance"));
                    resultMap.put("AD_TotalBalance", adOnlyBalanceInfoJson.getBigDecimal("total_balance"));
                    resultMap.put("AD_TotalValidBalance", adOnlyBalanceInfoJson.getBigDecimal("total_valid_balance"));

                    resultMap.put("QIANCHUAN_PrepayBidding", ecpOnlyBalanceInfoJson.getBigDecimal("prepay_bidding_valid_balance"));
                    resultMap.put("QIANCHUAN_PrepayGeneral", ecpOnlyBalanceInfoJson.getBigDecimal("prepay_general_valid_balance"));
                    resultMap.put("QIANCHUAN_CreditBidding", ecpOnlyBalanceInfoJson.getBigDecimal("credit_bidding_valid_balance"));
                    resultMap.put("QIANCHUAN_CreditGeneral", ecpOnlyBalanceInfoJson.getBigDecimal("credit_general_valid_balance"));
                    resultMap.put("QIANCHUAN_TotalBalance", ecpOnlyBalanceInfoJson.getBigDecimal("total_balance"));
                    resultMap.put("QIANCHUAN_TotalValidBalance", ecpOnlyBalanceInfoJson.getBigDecimal("total_valid_balance"));

                    resultMap.put("BENDITUI_PrepayBidding", localOnlyBalanceInfoJson.getBigDecimal("prepay_bidding_valid_balance"));
                    resultMap.put("BENDITUI_PrepayGeneral", localOnlyBalanceInfoJson.getBigDecimal("prepay_general_valid_balance"));
                    resultMap.put("BENDITUI_CreditBidding", localOnlyBalanceInfoJson.getBigDecimal("credit_bidding_valid_balance"));
                    resultMap.put("BENDITUI_CreditGeneral", localOnlyBalanceInfoJson.getBigDecimal("credit_general_valid_balance"));
                    resultMap.put("BENDITUI_TotalBalance", localOnlyBalanceInfoJson.getBigDecimal("total_balance"));
                    resultMap.put("BENDITUI_TotalValidBalance", localOnlyBalanceInfoJson.getBigDecimal("total_valid_balance"));
                }
                return resultMap;
            } else {
                log.error("巨量 查询钱包账户余额 返回失败 code:{},message:{},requestId:{}", code, message);
                retry++;
                if (retry > 5) {
                    feishuMessageTemplateUtil.sendGetWalletBalanceFailMsg(corporateId, openUserId, groupName, custName, code, message);
                    return null;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                return getWalletBalance(accessToken, accountId, walletId, corporateId, openUserId, groupName, custName, retry);
            }
        } catch (Exception e) {
            log.error("调用巨量 查询钱包账户余额 异常：{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }


    @Override
    public Map<String, BigDecimal> getWalletBalance(String accessToken, Long accountId, Long walletId,int retry) {
        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("Access-Token", accessToken);
        Map<String, BigDecimal> resultMap = null;
        try {
            List<Long> walletIds = new ArrayList<>();
            walletIds.add(walletId);
            String url = baseConfig.getWalletBalanceUrl + "?account_id=" + accountId + "&account_type=AGENT" + "&wallet_id_list=" + JsonUtils.toJson(walletIds);
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONObject sharedWalletBalanceInfoJson = dataJson.getJSONObject("shared_wallet_balance_info");
                if (!sharedWalletBalanceInfoJson.isNull(walletId.toString())) {
                    resultMap = new HashMap<>();
                    JSONObject balanceInfoJson = sharedWalletBalanceInfoJson.getJSONObject(walletId.toString());
                    JSONObject basicBalanceInfoJson = balanceInfoJson.getJSONObject("basic_balance_info");
                    JSONObject generalBalanceInfoJson = balanceInfoJson.getJSONObject("general_balance_info");
                    JSONObject adSharedBalanceInfoJson = generalBalanceInfoJson.getJSONObject("ad_shared_balance_info");
                    JSONObject adOnlyBalanceInfoJson = generalBalanceInfoJson.getJSONObject("ad_only_balance_info");
                    JSONObject ecpOnlyBalanceInfoJson = generalBalanceInfoJson.getJSONObject("ecp_only_balance_info");
                    JSONObject localOnlyBalanceInfoJson = generalBalanceInfoJson.getJSONObject("local_only_balance_info");
                    resultMap.put("ADALL_PrepayBidding", adSharedBalanceInfoJson.getBigDecimal("prepay_bidding_valid_balance"));
                    resultMap.put("ADALL_PrepayGeneral", adSharedBalanceInfoJson.getBigDecimal("prepay_general_valid_balance"));
                    resultMap.put("ADALL_CreditBidding", BigDecimal.ZERO);
                    resultMap.put("ADALL_CreditGeneral", BigDecimal.ZERO);
                    resultMap.put("ADALL_TotalBalance", adSharedBalanceInfoJson.getBigDecimal("total_balance"));
                    resultMap.put("ADALL_TotalValidBalance", adSharedBalanceInfoJson.getBigDecimal("total_valid_balance"));

                    resultMap.put("AD_PrepayBidding", adOnlyBalanceInfoJson.getBigDecimal("prepay_bidding_valid_balance"));
                    resultMap.put("AD_PrepayGeneral", adOnlyBalanceInfoJson.getBigDecimal("prepay_general_valid_balance"));
                    resultMap.put("AD_CreditBidding", adOnlyBalanceInfoJson.getBigDecimal("credit_bidding_valid_balance"));
                    resultMap.put("AD_CreditGeneral", adOnlyBalanceInfoJson.getBigDecimal("credit_general_valid_balance"));
                    resultMap.put("AD_TotalBalance", adOnlyBalanceInfoJson.getBigDecimal("total_balance"));
                    resultMap.put("AD_TotalValidBalance", adOnlyBalanceInfoJson.getBigDecimal("total_valid_balance"));

                    resultMap.put("QIANCHUAN_PrepayBidding", ecpOnlyBalanceInfoJson.getBigDecimal("prepay_bidding_valid_balance"));
                    resultMap.put("QIANCHUAN_PrepayGeneral", ecpOnlyBalanceInfoJson.getBigDecimal("prepay_general_valid_balance"));
                    resultMap.put("QIANCHUAN_CreditBidding", ecpOnlyBalanceInfoJson.getBigDecimal("credit_bidding_valid_balance"));
                    resultMap.put("QIANCHUAN_CreditGeneral", ecpOnlyBalanceInfoJson.getBigDecimal("credit_general_valid_balance"));
                    resultMap.put("QIANCHUAN_TotalBalance", ecpOnlyBalanceInfoJson.getBigDecimal("total_balance"));
                    resultMap.put("QIANCHUAN_TotalValidBalance", ecpOnlyBalanceInfoJson.getBigDecimal("total_valid_balance"));

                    resultMap.put("BENDITUI_PrepayBidding", localOnlyBalanceInfoJson.getBigDecimal("prepay_bidding_valid_balance"));
                    resultMap.put("BENDITUI_PrepayGeneral", localOnlyBalanceInfoJson.getBigDecimal("prepay_general_valid_balance"));
                    resultMap.put("BENDITUI_CreditBidding", localOnlyBalanceInfoJson.getBigDecimal("credit_bidding_valid_balance"));
                    resultMap.put("BENDITUI_CreditGeneral", localOnlyBalanceInfoJson.getBigDecimal("credit_general_valid_balance"));
                    resultMap.put("BENDITUI_TotalBalance", localOnlyBalanceInfoJson.getBigDecimal("total_balance"));
                    resultMap.put("BENDITUI_TotalValidBalance", localOnlyBalanceInfoJson.getBigDecimal("total_valid_balance"));
                }
                return resultMap;
            } else {
                log.error("巨量 查询钱包账户余额 返回失败 code:{},message:{},requestId:{}", code, message);
                retry++;
                if (retry > 5) {
                    return null;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                return getWalletBalance(accessToken, accountId, walletId, retry);
            }
        } catch (Exception e) {
            log.error("调用巨量 查询钱包账户余额 异常：{}", ExceptionUtils.getStackTrace(e));
        }
        return null;
    }
}
