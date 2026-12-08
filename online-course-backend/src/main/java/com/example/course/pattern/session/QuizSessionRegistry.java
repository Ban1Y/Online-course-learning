package com.example.course.pattern.session;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 考试会话注册表（单例 + 内存注册表）
 *
 * <p>需求 Q-06 要求"以提交时间 - 开始时间 &gt; 时长"判超时，但 t_quiz_record 只在交卷时
 * 落库，没有"开考时间"字段。这里用一个应用级单例记录本次开考时间：</p>
 * <ul>
 *   <li>Spring 默认 singleton 作用域，全进程共享一份（{@code @Component}）；</li>
 *   <li>ConcurrentHashMap 保证并发安全；</li>
 *   <li>交卷成功后清除，因此重新取卷会重新计时（用于补考/重考场景）；</li>
 * </ul>
 *
 * <p>已知局限（答辩可讲）：单机内存，不支持多实例集群；服务重启会丢失。
 * 要支持集群应改为 Redis 并设置 TTL。</p>
 *
 * <p>//@Pattern:Singleton
 * //@UseCase:UC-QUIZ-SUBMIT</p>
 */
@Component
public class QuizSessionRegistry {

    private final Map<String, LocalDateTime> startTimes = new ConcurrentHashMap<>();

    /**
     * 开考：只有第一次进入才记录，刷新答题页不会重置计时
     *
     * @return 本次实际使用的开考时间
     */
    public LocalDateTime startIfAbsent(Long quizId, Long studentId, LocalDateTime now) {
        return startTimes.computeIfAbsent(key(quizId, studentId), k -> now);
    }

    /** 查询开考时间，没有记录返回 empty */
    public Optional<LocalDateTime> startTime(Long quizId, Long studentId) {
        return Optional.ofNullable(startTimes.get(key(quizId, studentId)));
    }

    /** 交卷后清理，避免内存无限增长 */
    public void clear(Long quizId, Long studentId) {
        startTimes.remove(key(quizId, studentId));
    }

    private String key(Long quizId, Long studentId) {
        return quizId + ":" + studentId;
    }
}
