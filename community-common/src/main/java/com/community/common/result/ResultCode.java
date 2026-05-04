package com.community.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    ERROR(500, "系统异常"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权访问"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),

    VENUE_NOT_FOUND(1001, "场地不存在"),
    VENUE_NOT_AVAILABLE(1002, "场地不可用"),
    VENUE_BOOKING_CONFLICT(1003, "场地预约时间冲突"),
    VENUE_BOOKING_TIME_INVALID(1004, "预约时间不在开放时间内"),
    VENUE_BOOKING_CANCEL_TIME_EXCEEDED(1005, "预约时间前24小时内不可取消"),
    VENUE_CAPACITY_EXCEEDED(1006, "参加人数超过场地容量"),

    ACTIVITY_NOT_FOUND(2001, "活动不存在"),
    ACTIVITY_NOT_OPEN(2002, "活动未开放报名"),
    ACTIVITY_FULL(2003, "活动报名人数已满"),
    ACTIVITY_ALREADY_REGISTERED(2004, "您已报名该活动"),
    ACTIVITY_CLOSED(2005, "活动已截止报名"),
    ACTIVITY_CANCELLED(2006, "活动已取消"),

    BOOKING_NOT_FOUND(3001, "预约不存在"),
    BOOKING_STATUS_INVALID(3002, "预约状态无效"),

    REGISTRATION_NOT_FOUND(4001, "报名记录不存在"),

    USER_NOT_FOUND(5001, "用户不存在"),
    USER_NOT_VERIFIED(5002, "用户未实名认证"),
    ;

    private final Integer code;
    private final String message;
}
