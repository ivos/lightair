package net.sf.lightair.internal.junit.util;

import net.sf.lightair.internal.TestFileResolver;
import net.sf.lightair.internal.junit.AbstractTestRule;
import net.sf.lightair.internal.junit.AwaitExecutor;
import net.sf.lightair.internal.junit.AwaitListTestRule;
import net.sf.lightair.internal.junit.AwaitTestRule;
import net.sf.lightair.internal.junit.SetupExecutor;
import net.sf.lightair.internal.junit.SetupListTestRule;
import net.sf.lightair.internal.junit.SetupTestRule;
import net.sf.lightair.internal.junit.VerifyExecutor;
import net.sf.lightair.internal.junit.VerifyListTestRule;
import net.sf.lightair.internal.junit.VerifyTestRule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Factory class for JUnit test rules.
 */
public class Factory {

	private final Logger log = LoggerFactory.getLogger(Factory.class);

	private TestFileResolver testFileResolver;
	private DataSetResolver dataSetResolver;
	private SetupExecutor setupExecutor;
	private VerifyExecutor verifyExecutor;
	private AwaitExecutor awaitExecutor;

	private Factory() {
	}

	private static Factory factory = null;

	public static Factory getFactory() {
		if (factory == null) {
			throw new IllegalStateException("Factory not initialized.");
		}
		return factory;
	}

	public static void initialize(Map<String, Map<String, String>> properties) {
		Factory theFactory = new Factory();
		theFactory.performInitialization(properties);
		factory = theFactory;
	}

	private void performInitialization(Map<String, Map<String, String>> properties) {
		log.debug("Initializing factory.");
		testFileResolver = new TestFileResolver(properties);
		dataSetResolver = new DataSetResolver(testFileResolver);
		setupExecutor = new SetupExecutor(dataSetResolver);
		verifyExecutor = new VerifyExecutor(dataSetResolver);
		awaitExecutor = new AwaitExecutor(dataSetResolver);
	}

	public TestFileResolver getTestFileResolver() {
		return testFileResolver;
	}

	public DataSetResolver getDataSetResolver() {
		return dataSetResolver;
	}

	public SetupExecutor getSetupExecutor() {
		return setupExecutor;
	}

	public VerifyExecutor getVerifyExecutor() {
		return verifyExecutor;
	}

	public AwaitExecutor getAwaitExecutor() {
		return awaitExecutor;
	}

	// getters for classes always newly instantiated

	public SetupTestRule getSetupTestRule(Method testMethod) {
		SetupTestRule rule = new SetupTestRule(testMethod);
		rule.setSetupExecutor(setupExecutor);
		return rule;
	}

	public SetupListTestRule getSetupListTestRule(Method testMethod) {
		SetupListTestRule rule = new SetupListTestRule(testMethod);
		rule.setSetupExecutor(setupExecutor);
		return rule;
	}

	public VerifyTestRule getVerifyTestRule(Method testMethod) {
		VerifyTestRule rule = new VerifyTestRule(testMethod);
		rule.setVerifyExecutor(verifyExecutor);
		return rule;
	}

	public VerifyListTestRule getVerifyListTestRule(Method testMethod) {
		VerifyListTestRule rule = new VerifyListTestRule(testMethod);
		rule.setVerifyExecutor(verifyExecutor);
		return rule;
	}

	public AwaitTestRule getAwaitTestRule(Method testMethod) {
		AwaitTestRule rule = new AwaitTestRule(testMethod);
		rule.setAwaitExecutor(awaitExecutor);
		return rule;
	}

	public AwaitListTestRule getAwaitListTestRule(Method testMethod) {
		AwaitListTestRule rule = new AwaitListTestRule(testMethod);
		rule.setAwaitExecutor(awaitExecutor);
		return rule;
	}

	public List<AbstractTestRule<?>> getAllTestRules(Method testMethod) {
		return Arrays.asList(
			getSetupTestRule(testMethod),
			getSetupListTestRule(testMethod),
			getVerifyTestRule(testMethod),
			getVerifyListTestRule(testMethod),
			getAwaitTestRule(testMethod),
			getAwaitListTestRule(testMethod)
		);
	}
}
