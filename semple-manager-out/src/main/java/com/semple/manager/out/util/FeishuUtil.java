package com.semple.manager.out.util;

import com.lark.oapi.event.EventDispatcher;
import com.lark.oapi.service.im.ImService;
import com.lark.oapi.service.im.v1.model.EventMessage;
import com.lark.oapi.service.im.v1.model.EventSender;
import com.lark.oapi.service.im.v1.model.P2MessageReceiveV1;
import com.lark.oapi.service.im.v1.model.UserId;
import com.lark.oapi.ws.Client;
import com.semple.manager.out.vo.req.MessageCallbackReqVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @ClassName: FeishuUtil
 * @Description:
 * @Author: qinjing
 * @Date:2024/5/16 18:16
 * @Version: 1.0
 */
@Component
@Slf4j
public class FeishuUtil{

    /**
     * @author feilong
     * @description // 飞书事件或回调签名校验
     * @date  2024/7/12 下午1:45
     * @param timestamp
     * @param noce
     * @param encryptKey
     * @param bodyString
     * @param signature
     * @return * @return {@link boolean }
     **/
    public static boolean EventOrCallbackSignCheck(String timestamp, String noce, String encryptKey, String bodyString, String signature){
        try {
            StringBuilder content = new StringBuilder();
            content.append(timestamp).append(noce).append(encryptKey).append(bodyString);
            MessageDigest alg = MessageDigest.getInstance("SHA-256");
            String sign = Hex.encodeHexString(alg.digest(content.toString().getBytes()));
            if (signature.equals(sign)){
                return true;
            }
            return false;
        } catch (NoSuchAlgorithmException e){
            log.error("飞书验签失败", e);
            return false;
        }

    }

    /**
     * @author feilong
     * @description //飞书事件或回调界面
     * @date  2024/7/12 下午2:37
     * @param encryptKey
     * @param content
     * @return * @return {@link String }
     **/
    public static String EventOrCallbackDecrypt(String encryptKey, String content)  {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] keyBytes = digest.digest(encryptKey.getBytes(StandardCharsets.UTF_8));
            byte[] base64Bytes = Base64.getDecoder().decode(content);
            Cipher cipher = Cipher.getInstance("AES/CBC/NOPADDING");
            byte[] iv = new byte[16];
            System.arraycopy(base64Bytes, 0,iv,0,16);
            byte[] data = new byte[base64Bytes.length - 16];
            System.arraycopy(base64Bytes, 16, data, 0, data.length);
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(keyBytes, "AES"), new IvParameterSpec(iv));
            byte[] r = cipher.doFinal(data);
            if (r.length > 0) {
                int p = r.length - 1;
                for (; p >= 0 && r[p] <= 16; p--) {
                }
                if (p != r.length - 1) {
                    byte[] rr = new byte[p + 1];
                    System.arraycopy(r, 0, rr, 0, p + 1);
                    r = rr;
                }
            }
            return new String(r, StandardCharsets.UTF_8);
        } catch (Exception e){
            log.error("飞书事件回调解密失败", e);
            return "";
        }
    }
}
