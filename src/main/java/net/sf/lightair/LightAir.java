package net.sf.lightair;

import net.sf.lightair.annotation.Setup;
import net.sf.lightair.annotation.Verify;
import net.sf.lightair.internal.Keywords;
import net.sf.lightair.internal.junit.AbstractTestRule;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.InvocationInterceptor;
import org.junit.jupiter.api.extension.ReflectiveInvocationContext;

import java.lang.reflect.Method;
import java.util.List;

import static net.sf.lightair.internal.junit.util.Factory.getFactory;

/**
 * Light Air JUnit Jupiter Extension.
 * <p>
 * To enable Light Air on a JUnit test, annotate it as follows:
 * <pre>
 * &#064;ExtendWith(LightAir.class)
 * public class MyTest {
 * }
 * </pre>
 * Then use annotations @{@link Setup}, @{@link Verify} to define actions Light
 * air should take on the test.
 *
 * <p>
 * See <a href="http://lightair.sourceforge.net/write-test.html">http://lightair.sourceforge.net/write-test.html</a>
 * for more info.
 * </p>
 */
public class LightAir implements InvocationInterceptor, Keywords {

	static {
		LightAirApi.ensureInitializedWithShutdownOnExit();
	}

	@Override
	public void interceptTestMethod(
		@NonNull Invocation<Void> invocation,
		ReflectiveInvocationContext<Method> invocationContext,
		@NonNull ExtensionContext extensionContext
	) throws Throwable {
		Method method = invocationContext.getExecutable();
		List<AbstractTestRule<?>> testRules = getFactory().getAllTestRules(method);

		try {
			testRules.forEach(AbstractTestRule::before);
		} catch (Throwable t) {
			invocation.skip(); // Mark invocation as skipped to prevent JUnit from complaining about tests not run.
			throw t;
		}
		invocation.proceed();
		testRules.forEach(AbstractTestRule::after);
	}
}
