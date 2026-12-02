package com.semple.manager.base.utils;

import com.volcengine.tos.TOSV2;
import com.volcengine.tos.TOSV2ClientBuilder;
import com.volcengine.tos.TosServerException;
import com.volcengine.tos.comm.event.DataTransferStatus;
import com.volcengine.tos.comm.event.DataTransferType;
import com.volcengine.tos.comm.event.UploadEventType;
import com.volcengine.tos.model.object.UploadEvent;
import com.volcengine.tos.model.object.UploadFileV2Input;
import com.volcengine.tos.model.object.UploadFileV2Output;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 验证 TOS 失败回调不会递归上传，并检查未知长度的进度处理。
 *
 * @author  huyao
 * @date    2026/10/29
 */
class FileTosUploadUtilTest {

    /**
     * 四种失败事件均只调用一次上传，向调用方保留原始异常。
     */
    @Test
    void failureCallbacksDoNotUploadRecursively() {
        for (UploadEventType event : new UploadEventType[]{
                UploadEventType.UploadEventCreateMultipartUploadFailed,
                UploadEventType.UploadEventUploadPartFailed,
                UploadEventType.UploadEventUploadPartAborted,
                UploadEventType.UploadEventCompleteMultipartUploadFailed}) {
            TOSV2 client = mock(TOSV2.class);
            TosServerException original = new TosServerException(403).setCode("AccessDenied");
            when(client.uploadFile(any(UploadFileV2Input.class))).thenAnswer(invocation -> {
                UploadFileV2Input input = invocation.getArgument(0);
                input.getUploadEventListener().eventChange(new UploadEvent()
                        .setUploadEventType(event).setTosException(original));
                throw original;
            });
            try (MockedConstruction<TOSV2ClientBuilder> ignored = mockConstruction(TOSV2ClientBuilder.class,
                    (builder, context) -> when(builder.build(anyString(), anyString(), nullable(String.class),
                            nullable(String.class))).thenReturn(client))) {
                assertSame(original, assertThrows(TosServerException.class,
                        () -> FileTosUploadUtil.uploadLargeFile("region", "endpoint", "bucket", "file", "key")));
                verify(client, times(1)).uploadFile(any(UploadFileV2Input.class));
            }
        }
    }

    /**
     * 零长度和未知长度的进度回调不会引发除零异常。
     */
    @Test
    void successfulUploadAcceptsZeroAndUnknownTotalBytes() {
        TOSV2 client = mock(TOSV2.class);
        when(client.uploadFile(any(UploadFileV2Input.class))).thenAnswer(invocation -> {
            UploadFileV2Input input = invocation.getArgument(0);
            for (long total : new long[]{0, -1}) {
                for (DataTransferType type : new DataTransferType[]{
                        DataTransferType.DATA_TRANSFER_RW, DataTransferType.DATA_TRANSFER_FAILED}) {
                    input.getDataTransferListener().dataTransferStatusChange(new DataTransferStatus()
                            .setType(type).setTotalBytes(total).setConsumedBytes(0));
                }
            }
            return new UploadFileV2Output();
        });
        try (MockedConstruction<TOSV2ClientBuilder> ignored = mockConstruction(TOSV2ClientBuilder.class,
                (builder, context) -> when(builder.build(anyString(), anyString(), nullable(String.class),
                        nullable(String.class))).thenReturn(client))) {
            assertDoesNotThrow(() -> FileTosUploadUtil.uploadLargeFile("region", "endpoint", "bucket", "file", "key"));
            verify(client, times(1)).uploadFile(any(UploadFileV2Input.class));
        }
    }
}
