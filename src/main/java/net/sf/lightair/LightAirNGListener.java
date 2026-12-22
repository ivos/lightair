package net.sf.lightair;

import net.sf.lightair.annotation.Setup;
import net.sf.lightair.annotation.Verify;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.internal.ConstructorOrMethod;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import static net.sf.lightair.internal.junit.AbstractTestRule.toFileNamesByProfile;
import static net.sf.lightair.internal.junit.util.Factory.getFactory;

/**
 * Light air TestNG listener.
 * <p>
 * To enable Light air on a TestNG test, annotate it as follows:
 *
 * <pre>
 * &#064;Listeners(LightAirNGListener.class)
 * public class MyTest {
 * }
 * </pre>
 * <p>
 * Then use annotations @{@link Setup}, @{@link Verify} to define actions Light
 * air should take on the test.
 */
public class LightAirNGListener implements IInvokedMethodListener, ITestListener {

	static {
		LightAirApi.ensureInitializedWithShutdownOnExit();
	}

	/**
	 * Method executed before every test method handling db setup and base url for JWebUnit
	 */
	public void beforeInvocation(IInvokedMethod iInvokedMethod, ITestResult iTestResult) {
		// light-air is for test methods only
		if (!iInvokedMethod.isTestMethod()) {
			return;
		}
		ConstructorOrMethod constructorOrMethod = iInvokedMethod.getTestMethod().getConstructorOrMethod();
		Method method = constructorOrMethod.getMethod();
		if (method != null) {
			Map<String, List<String>> fileNamesByProfile = toFileNamesByProfile(method, Setup.class, Setup::profile,
				Setup::value);
			for (String profile : fileNamesByProfile.keySet()) {
				List<String> fileNames = fileNamesByProfile.get(profile);
				getFactory().getSetupExecutor().execute(method, profile, fileNames);
			}
		}
	}

	/**
	 * Method executed after every test method handling db verification
	 */
	public void afterInvocation(IInvokedMethod iInvokedMethod, ITestResult iTestResult) {
		// light-air is for test methods only
		if (!iInvokedMethod.isTestMethod()) {
			return;
		}
		ConstructorOrMethod constructorOrMethod = iInvokedMethod.getTestMethod().getConstructorOrMethod();
		Method method = constructorOrMethod.getMethod();
		if (method != null) {
			Map<String, List<String>> fileNamesByProfile = toFileNamesByProfile(method, Verify.class, Verify::profile,
				Verify::value);
			for (String profile : fileNamesByProfile.keySet()) {
				List<String> fileNames = fileNamesByProfile.get(profile);
				getFactory().getVerifyExecutor().execute(method, profile, fileNames);
			}
		}
	}

	// ITestListener's methods
	public void onFinish(ITestContext iTestContext) {
	}

	public void onTestStart(ITestResult iTestResult) {
	}

	public void onTestSuccess(ITestResult iTestResult) {
	}

	public void onTestFailure(ITestResult iTestResult) {
	}

	public void onTestSkipped(ITestResult iTestResult) {
	}

	public void onTestFailedButWithinSuccessPercentage(ITestResult iTestResult) {
	}

	public void onStart(ITestContext iTestContext) {
	}
}
