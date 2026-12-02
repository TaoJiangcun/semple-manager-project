package com.semple.manager.out.util;

import com.sun.mail.iap.ProtocolException;
import com.sun.mail.imap.IMAPFolder;
import com.sun.mail.imap.protocol.IMAPProtocol;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;

import javax.mail.MessagingException;

/**
 * @ClassName KeepAliveRunnable
 * @Description 邮件保持活跃
 * @Author aofaming
 * @Date 2024/1/13 12:17
 * @Version 1.0
 */
@Slf4j
public class KeepAliveRunnable implements Runnable {

    private static final long KEEP_ALIVE_FREQ = 300000; // 5 minute

    private IMAPFolder folder;

    public KeepAliveRunnable(IMAPFolder folder) {
        this.folder = folder;
    }

    @Override
    public void run() {
        while (!Thread.interrupted()) {
            try {
                Thread.sleep(KEEP_ALIVE_FREQ);
                if (folder instanceof IMAPFolder) {
                    IMAPFolder f = (IMAPFolder) folder;
                    f.idle();
                } else {
                    log.info("邮件 idle不支持进入轮询");
                    Thread.sleep(5000); // sleep for freq milliseconds
                    // 注意。getMessageCount时会触发监听器
                    folder.getMessageCount();
                }
                folder.getMessageCount();
                log.info("邮件保持活跃！");
            } catch (InterruptedException e) {
                log.error("邮件保持活跃异常，e{}", ExceptionUtils.getThrowables(e));
            }catch (MessagingException e){
                log.warn("Unexpected exception while keeping alive the IDLE connection", e);
            }
        }


    }
}
