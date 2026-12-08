package com.example.course.pattern.validation;

import com.example.course.common.BizException;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * 责任链节点：答题时间校验（对应业务规则 Q-06）。
 * <p>
 * 后端以「交卷时间 - 开考时间」和试卷限时比对，客户端倒计时只用于提示，
 * 真正的判定权在服务端。开考时间由 {@code QuizSessionRegistry} 记录，
 * 因此刷新页面不会重置计时。留 15 秒宽限，避免网络抖动误伤。
 * <p>
 * 节点顺序：重复交卷(10) → 答题时间(20) → 答案完整性(30)。
 * 先判断「能不能交」，再判断「交得对不对」，报错信息才能准确。
 *
 * @author 后端B
 */
@Component
@Order(20)
public class TimeLimitCheck implements SubmitCheck {

    /** 网络延迟宽限（秒），避免最后一秒提交被误判超时。 */
    static final long GRACE_SECONDS = 15;

    @Override
    public String rule() {
        return "TIME_LIMIT";
    }

    @Override
    public void check(QuizSubmitContext ctx) {
        // 没有开考记录（例如教师预览试卷）时不设限
        if (ctx.getStartedAt() == null || ctx.getQuiz() == null || ctx.getQuiz().getDuration() == null) {
            return;
        }
        long elapsedSeconds = Duration.between(ctx.getStartedAt(), ctx.getNow()).getSeconds();
        long limitSeconds = ctx.getQuiz().getDuration() * 60L + GRACE_SECONDS;
        if (elapsedSeconds > limitSeconds) {
            throw new BizException(400, "答题时间已结束（限时 " + ctx.getQuiz().getDuration()
                    + " 分钟），本次交卷无效");
        }
    }
}
