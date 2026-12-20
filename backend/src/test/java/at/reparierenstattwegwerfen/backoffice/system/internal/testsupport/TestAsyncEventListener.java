package at.reparierenstattwegwerfen.backoffice.system.internal.testsupport;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
public class TestAsyncEventListener {

	public static final String LISTENER_ID =
		TestAsyncEventListener.class.getName() + ".on(" + TestAsyncEvent.class.getName() + ")";

	void on(TestAsyncEvent event) {
	}
}