package com.fugs.eat.interceptor;

import com.fugs.eat.common.exception.BusinessException;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;

import java.util.Locale;

/**
 * 无 WHERE 防护：UPDATE / DELETE 没有 WHERE 时直接拦截，避免误伤全表。
 * 这是最后一道保险，正常业务 SQL 都应带主键或用户条件。
 */
@Intercepts({
        @Signature(type = Executor.class, method = "update",
                args = {MappedStatement.class, Object.class})
})
public class SqlGuardInterceptor implements Interceptor {

    /**
     * 基于 BoundSql 的最终 SQL 判断（动态标签、参数占位均已展开），
     * 避免只检查 XML 原文被 &lt;if&gt; 拼接绕过。
     */
    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        Object[] args = invocation.getArgs();
        MappedStatement statement = (MappedStatement) args[0];
        BoundSql boundSql = statement.getBoundSql(args[1]);
        if (dangerous(boundSql.getSql())) {
            throw new BusinessException("危险 SQL 被拦截：禁止无 WHERE 的 UPDATE/DELETE");
        }
        return invocation.proceed();
    }

    /**
     * 供单元测试直接验证，不依赖 MyBatis 上下文。
     * 先折叠空白并转大写，再做前缀与 WHERE 关键字判断，降低大小写/换行绕过风险。
     */
    public static boolean dangerous(String sql) {
        if (sql == null) {
            return false;
        }
        String normalized = sql.trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
        boolean writeAll = normalized.startsWith("UPDATE ") || normalized.startsWith("DELETE ");
        return writeAll && !normalized.contains(" WHERE ");
    }
}
