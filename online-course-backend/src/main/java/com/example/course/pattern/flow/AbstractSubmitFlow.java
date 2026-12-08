package com.example.course.pattern.flow;

/**
 * 提交流程骨架（模板方法模式 Template Method）
 *
 * <p>作业提交与测试交卷都属于"校验 → 落库 → 收尾"三步，但每步的实现完全不同。
 * 父类固定算法骨架与调用顺序（也固定了事务边界），子类只实现变化的部分。</p>
 *
 * <p>//@Pattern:TemplateMethod
 * //@UseCase:UC-HOMEWORK-SUBMIT / UC-QUIZ-SUBMIT</p>
 *
 * @param <C> 上下文类型
 * @param <R> 返回值类型
 */
public abstract class AbstractSubmitFlow<C, R> {

    /**
     * 提交（模板方法）：定义不可变的执行顺序
     *
     * <p>注意：事务注解加在具体子类上，确保 prepare + execute 在同一个事务里，
     * 且 CGLIB 代理能拦截到这个 public 方法。</p>
     */
    public R submit(C context) {
        prepare(context);
        R result = execute(context);
        complete(context, result);
        return result;
    }

    /** 步骤 1：前置校验（存在性、权限、截止时间、重复提交等） */
    protected abstract void prepare(C context);

    /** 步骤 2：写库并组装返回结果 */
    protected abstract R execute(C context);

    /** 步骤 3：可选收尾（默认空实现，子类按需覆盖） */
    protected void complete(C context, R result) {
        // 默认什么都不做
    }
}
