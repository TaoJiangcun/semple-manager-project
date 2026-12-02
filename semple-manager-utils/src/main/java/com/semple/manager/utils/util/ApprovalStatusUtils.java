package com.semple.manager.utils.util;

/**
 * @author feilong
 * @date 2025年11月18日 15:53
 * @description
 */
public class ApprovalStatusUtils {
    public static String convertApprovalStatus(String status) {
        switch (status) {
            case "PENDING":
                return "PENDING_APPROVAL";
            case "REJECTED":
                return "REJECTED_APPROVAL";
            case "APPROVED":
                return "APPROVED_APPROVAL";
            case "CANCELED":
                return "CANCELED_APPROVAL";
            case "DELETED":
                return "DELETED_APPROVAL";
            case "OVERTIME_CLOSE":
                return "OVERTIME_CLOSE_APPROVAL";
            case "OVERTIME_RECOVER":
                return "OVERTIME_RECOVER_APPROVAL";
            default:
                return "";
        }
    }
}
