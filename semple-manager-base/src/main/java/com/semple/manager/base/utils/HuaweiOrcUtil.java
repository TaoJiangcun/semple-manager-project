package com.semple.manager.base.utils;

import cn.hutool.json.JSONUtil;
import com.huaweicloud.sdk.core.auth.BasicCredentials;
import com.huaweicloud.sdk.core.auth.ICredential;
import com.huaweicloud.sdk.core.exception.ConnectionException;
import com.huaweicloud.sdk.core.exception.RequestTimeoutException;
import com.huaweicloud.sdk.core.exception.ServiceResponseException;
import com.huaweicloud.sdk.core.region.Region;
import com.huaweicloud.sdk.ocr.v1.OcrClient;
import com.huaweicloud.sdk.ocr.v1.model.*;
import com.huaweicloud.sdk.ocr.v1.region.OcrRegion;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Base64;

/**
 * @author zengzhewen
 * @date 2024/12/30 17:46
 * @description: ORC图片识别
 */
@Slf4j
public class HuaweiOrcUtil {

    /**
     * 华为云认证
     */
    public static final String HUAWEICLOUD_USER_NAME = "hid_48fj3-6z3dfo1ny";
    public static final String HUAWEICLOUD_SDK_AK = "I3LNMVHPDIMYEYDTU7YD";
    public static final String HUAWEICLOUD_SDK_SK = "zTubp1tMhAZIzoIuX8uyP59bhnmT9k7PNEGgpPq6";

    /**
     * 初始化授权信息
     * @param ak
     * @param sk
     * @return
     */
    public static ICredential getCredential(String ak, String sk) {
        return new BasicCredentials().withAk(ak).withSk(sk);
    }

    /**
     * 获取链接
     * @param region
     * @param auth
     * @return
     */
    public static OcrClient getClient(Region region, ICredential auth) {
        return OcrClient.newBuilder().withCredential(auth).withRegion(region).build();
    }

    public static void main(String[] args) throws Exception {
        ICredential credential = getCredential(HUAWEICLOUD_SDK_AK, HUAWEICLOUD_SDK_SK);
        OcrClient ocrClient = getClient(OcrRegion.CN_NORTH_4, credential);
        VatInvoiceResult vatInvoiceResult = vatInvoice(ocrClient, "https://video-bucket.tos-cn-beijing.volces.com/20250110/20250110103232953/12334.pdf");
        System.out.println(JSONUtil.toJsonStr(vatInvoiceResult));
    }


    /*public static void main(String[] args) {
        ICredential credential = getCredential("ak", "sk");
        OcrClient ocrClient = getClient(OcrRegion.CN_NORTH_4, credential);
        // 通用文字识别
        generalText(ocrClient, IMAGE_BASE64);
        // 通用表格识别
        generalTable(ocrClient, IMAGE_BASE64);
        // 身份证识别
        idCard(ocrClient, IMAGE_BASE64);
        // 银行卡识别
        bankcard(ocrClient, IMAGE_BASE64);
        // 智能分类识别
        autoClassification(ocrClient, IMAGE_BASE64);
        // 增值税发票识别
        vatInvoice(ocrClient, IMAGE_BASE64);
        // 定额发票识别
        quotaInvoice(ocrClient, IMAGE_BASE64);
        // 手写文字识别
        handwriting(ocrClient, IMAGE_BASE64);
        // 行驶证识别
        vehicleLicense(ocrClient, IMAGE_BASE64);
        // 道路运输证识别
        transportationLicense(ocrClient, IMAGE_BASE64);
        // 出租车发票识别
        taxiInvoice(ocrClient, IMAGE_BASE64);
        // 车辆通行费发票识别
        tollInvoice(ocrClient, IMAGE_BASE64);
        // 机动车销售发票识别
        mvsInvoice(ocrClient, IMAGE_BASE64);
        // 车牌识别
        licensePlate(ocrClient, IMAGE_BASE64);
        // 飞机行程单识别
        flightItinerary(ocrClient, IMAGE_BASE64);
        // 营业执照识别
        businessLicense(ocrClient, IMAGE_BASE64);
        // 网络图片识别
        webImage(ocrClient, IMAGE_BASE64);
        // 驾驶证识别
        driverLicense(ocrClient, IMAGE_BASE64);
        // 名片识别
        businessCard(ocrClient, IMAGE_BASE64);
        // 火车票识别
        trainTicket(ocrClient, IMAGE_BASE64);
        // VIN码识别
        vin(ocrClient, IMAGE_BASE64);
        // 护照识别
        passport(ocrClient, IMAGE_BASE64);
        // 保险单识别
        insurancePolicy(ocrClient, IMAGE_BASE64);
        // 道路运输从业资格证识别
        qualificationCertificate(ocrClient, IMAGE_BASE64);
    }*/

    /**
     * 图片转base64编码
     * @param imageUrl
     * @return
     * @throws IOException
     */
    public static String convertImageToBase64(String imageUrl) throws IOException {
        Path tempFile = null;
        try {
            // 下载图片

            String suffix = imageUrl.substring(imageUrl.lastIndexOf(".") + 1);
            tempFile = Files.createTempFile(String.valueOf(System.currentTimeMillis()), "." + suffix);
            URL url = new URL(imageUrl);
            Files.copy(url.openStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);


            // 读取图片文件内容
            byte[] fileContent = Files.readAllBytes(tempFile);
            // 将图片数据编码为Base64字符串
            return Base64.getEncoder().encodeToString(fileContent);
        } catch (Exception e) {
            log.error("图片url转base64报错," + e.getMessage());
        } finally {
            // 删除临时文件
            Files.deleteIfExists(tempFile);
        }
        return null;
    }

    /**
     * 读取本地图片为base64
     * @param imagePath
     * @return
     * @throws IOException
     */
    public static String convertLocalImageToBase64(String imagePath) throws IOException {
        Path path = Paths.get(imagePath);
        byte[] fileContent = Files.readAllBytes(path);
        return Base64.getEncoder().encodeToString(fileContent);
    }

    /**
     * 保险单识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void insurancePolicy(OcrClient ocrClient, String image) {
        RecognizeInsurancePolicyRequest request = new RecognizeInsurancePolicyRequest();
        InsurancePolicyRequestBody body = new InsurancePolicyRequestBody();
        body.withDetectDirection(true);
        body.withImage(image);
        request.withBody(body);
        try {
            RecognizeInsurancePolicyResponse response = ocrClient.recognizeInsurancePolicy(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 道路运输从业资格证识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void qualificationCertificate(OcrClient ocrClient, String image) {
        RecognizeQualificationCertificateRequest request = new RecognizeQualificationCertificateRequest();
        QualificationCertificateRequestBody body = new QualificationCertificateRequestBody();
        body.withImage(image);
        request.withBody(body);
        try {
            RecognizeQualificationCertificateResponse response = ocrClient.recognizeQualificationCertificate(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 护照识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void passport(OcrClient ocrClient, String image) {
        RecognizePassportRequest request = new RecognizePassportRequest();
        PassportRequestBody body = new PassportRequestBody();
        body.withImage(image);
        request.withBody(body);
        try {
            RecognizePassportResponse response = ocrClient.recognizePassport(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * VIN码识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void vin(OcrClient ocrClient, String image) {
        RecognizeVinRequest request = new RecognizeVinRequest();
        VinRequestBody body = new VinRequestBody();
        body.withImage(image);
        request.withBody(body);
        try {
            RecognizeVinResponse response = ocrClient.recognizeVin(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 火车票识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void trainTicket(OcrClient ocrClient, String image) {
        RecognizeTrainTicketRequest request = new RecognizeTrainTicketRequest();
        TrainTicketRequestBody body = new TrainTicketRequestBody();
        body.withImage(image);
        request.withBody(body);
        try {
            RecognizeTrainTicketResponse response = ocrClient.recognizeTrainTicket(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 名片识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void businessCard(OcrClient ocrClient, String image) {
        RecognizeBusinessCardRequest request = new RecognizeBusinessCardRequest();
        BusinessCardRequestBody body = new BusinessCardRequestBody();
        body.withDetectDirection(true);
        body.withImage(image);
        request.withBody(body);
        try {
            RecognizeBusinessCardResponse response = ocrClient.recognizeBusinessCard(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 驾驶证识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void driverLicense(OcrClient ocrClient, String image) {
        RecognizeDriverLicenseRequest request = new RecognizeDriverLicenseRequest();
        DriverLicenseRequestBody body = new DriverLicenseRequestBody();
        body.withReturnIssuingAuthority(true);
        body.withSide("front");
        body.withImage(image);
        request.withBody(body);
        try {
            RecognizeDriverLicenseResponse response = ocrClient.recognizeDriverLicense(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 网络图片识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void webImage(OcrClient ocrClient, String image) {
        RecognizeWebImageRequest request = new RecognizeWebImageRequest();
        WebImageRequestBody body = new WebImageRequestBody();
        body.withImage(image);
        request.withBody(body);
        try {
            RecognizeWebImageResponse response = ocrClient.recognizeWebImage(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 营业执照识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void businessLicense(OcrClient ocrClient, String image) {
        RecognizeBusinessLicenseRequest request = new RecognizeBusinessLicenseRequest();
        BusinessLicenseRequestBody body = new BusinessLicenseRequestBody();
        body.withImage(image);
        request.withBody(body);
        try {
            RecognizeBusinessLicenseResponse response = ocrClient.recognizeBusinessLicense(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 飞机行程单识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void flightItinerary(OcrClient ocrClient, String image) {
        RecognizeFlightItineraryRequest request = new RecognizeFlightItineraryRequest();
        FlightItineraryRequestBody body = new FlightItineraryRequestBody();
        body.withImage(image);
        request.withBody(body);
        try {
            RecognizeFlightItineraryResponse response = ocrClient.recognizeFlightItinerary(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 车牌识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void licensePlate(OcrClient ocrClient, String image) {
        RecognizeLicensePlateRequest request = new RecognizeLicensePlateRequest();
        LicensePlateRequestBody body = new LicensePlateRequestBody();
        body.withImage(image);
        request.withBody(body);
        try {
            RecognizeLicensePlateResponse response = ocrClient.recognizeLicensePlate(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 机动车销售发票识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void mvsInvoice(OcrClient ocrClient, String image) {
        RecognizeMvsInvoiceRequest request = new RecognizeMvsInvoiceRequest();
        MvsInvoiceRequestBody body = new MvsInvoiceRequestBody();
        body.withImage(image);
        request.withBody(body);
        try {
            RecognizeMvsInvoiceResponse response = ocrClient.recognizeMvsInvoice(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 车辆通行费发票识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void tollInvoice(OcrClient ocrClient, String image) {
        RecognizeTollInvoiceRequest request = new RecognizeTollInvoiceRequest();
        TollInvoiceRequestBody body = new TollInvoiceRequestBody();
        body.withImage(image);
        request.withBody(body);
        try {
            RecognizeTollInvoiceResponse response = ocrClient.recognizeTollInvoice(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 出租车发票识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void taxiInvoice(OcrClient ocrClient, String image) {
        RecognizeTaxiInvoiceRequest request = new RecognizeTaxiInvoiceRequest();
        TaxiInvoiceRequestBody body = new TaxiInvoiceRequestBody();
        body.withImage(image);
        request.withBody(body);
        try {
            RecognizeTaxiInvoiceResponse response = ocrClient.recognizeTaxiInvoice(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 道路运输证识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void transportationLicense(OcrClient ocrClient, String image) {
        RecognizeTransportationLicenseRequest request = new RecognizeTransportationLicenseRequest();
        TransportationLicenseRequestBody body = new TransportationLicenseRequestBody();
        body.withImage(image);
        request.withBody(body);
        try {
            RecognizeTransportationLicenseResponse response = ocrClient.recognizeTransportationLicense(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 行驶证识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void vehicleLicense(OcrClient ocrClient, String image) {
        RecognizeVehicleLicenseRequest request = new RecognizeVehicleLicenseRequest();
        VehicleLicenseRequestBody body = new VehicleLicenseRequestBody();
        body.withReturnIssuingAuthority(true);
        body.withImage(image);
        request.withBody(body);
        try {
            RecognizeVehicleLicenseResponse response = ocrClient.recognizeVehicleLicense(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 手写文字识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void handwriting(OcrClient ocrClient, String image) {
        RecognizeHandwritingRequest request = new RecognizeHandwritingRequest();
        HandwritingRequestBody body = new HandwritingRequestBody();
        body.withDetectDirection(true);
        body.withQuickMode(true);
        body.withImage(image);
        request.withBody(body);
        try {
            RecognizeHandwritingResponse response = ocrClient.recognizeHandwriting(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 定额发票识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void quotaInvoice(OcrClient ocrClient, String image) {
        RecognizeQuotaInvoiceRequest request = new RecognizeQuotaInvoiceRequest();
        QuotaInvoiceRequestBody body = new QuotaInvoiceRequestBody();
        body.withImage(image);
        request.withBody(body);
        try {
            RecognizeQuotaInvoiceResponse response = ocrClient.recognizeQuotaInvoice(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 增值税发票识别
     * @param ocrClient
     * @param url 图片文件base64编码
     * https://support.huaweicloud.com/api-ocr/ocr_03_0019.html
     */
    public static VatInvoiceResult vatInvoice(OcrClient ocrClient, String url) {
        RecognizeVatInvoiceRequest request = new RecognizeVatInvoiceRequest();
        VatInvoiceRequestBody body = new VatInvoiceRequestBody();
        body.withUrl(url);
        request.withBody(body);
        try {
            RecognizeVatInvoiceResponse response = ocrClient.recognizeVatInvoice(request);
            return response.getResult();
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
        return null;
    }

    /**
     * 智能分类识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void autoClassification(OcrClient ocrClient, String image) {
        RecognizeAutoClassificationRequest request = new RecognizeAutoClassificationRequest();
        AutoClassificationRequestBody requestBody = new AutoClassificationRequestBody();
        requestBody.withImage(image);
        request.setBody(requestBody);
        try {
            RecognizeAutoClassificationResponse response = ocrClient.recognizeAutoClassification(request);
            System.out.println(response);
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 银行卡识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void bankcard(OcrClient ocrClient, String image) {
        RecognizeBankcardRequest recognizeBankcardRequest = new RecognizeBankcardRequest();
        BankcardRequestBody bankcardRequestBody = new BankcardRequestBody();
        bankcardRequestBody.setImage(image);
        recognizeBankcardRequest.setBody(bankcardRequestBody);
        try {
            RecognizeBankcardResponse response = ocrClient.recognizeBankcard(recognizeBankcardRequest);
            System.out.println(response);
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 身份证识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void idCard(OcrClient ocrClient, String image) {
        RecognizeIdCardRequest request = new RecognizeIdCardRequest();
        IdCardRequestBody body = new IdCardRequestBody();
        body.withReturnVerification(true);
        body.withSide("front");
        body.withImage(image);
        request.withBody(body);
        try {
            RecognizeIdCardResponse response = ocrClient.recognizeIdCard(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 通用表格识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void generalTable(OcrClient ocrClient, String image) {
        RecognizeGeneralTableRequest request = new RecognizeGeneralTableRequest();
        GeneralTableRequestBody requestBody = new GeneralTableRequestBody();
        requestBody.withImage(image);
        request.withBody(requestBody);
        try {
            RecognizeGeneralTableResponse response = ocrClient.recognizeGeneralTable(request);
            System.out.println(response.toString());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

    /**
     * 通用文字识别
     * @param ocrClient
     * @param image 图片文件base64编码
     */
    public static void generalText(OcrClient ocrClient, String image) {
        RecognizeGeneralTextRequest recognizeGeneralTextRequest = new RecognizeGeneralTextRequest();
        GeneralTextRequestBody requestBody = new GeneralTextRequestBody();
        requestBody.setImage(image);
        recognizeGeneralTextRequest.setBody(requestBody);
        try {
            RecognizeGeneralTextResponse textResponse = ocrClient.recognizeGeneralText(recognizeGeneralTextRequest);
            System.out.println(textResponse.getResult());
        } catch (ConnectionException | RequestTimeoutException e) {
            log.error(e.toString());
        } catch (ServiceResponseException e) {
            log.error(String.valueOf(e.getHttpStatusCode()));
            log.error(e.getErrorCode());
            log.error(e.getErrorMsg());
        }
    }

}
