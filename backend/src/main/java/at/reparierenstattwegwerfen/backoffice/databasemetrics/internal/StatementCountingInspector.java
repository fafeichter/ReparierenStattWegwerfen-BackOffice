package at.reparierenstattwegwerfen.backoffice.databasemetrics.internal;

import org.hibernate.resource.jdbc.spi.StatementInspector;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public class StatementCountingInspector implements StatementInspector {

	private static final ThreadLocal<AtomicInteger> COUNTER = ThreadLocal.withInitial(AtomicInteger::new);

	public static void reset() {
		COUNTER.get().set(0);
	}

	public static int currentCount() {
		return COUNTER.get().get();
	}

	@Override
	public String inspect(String sql) {
		COUNTER.get().incrementAndGet();

		return sql;
	}
}