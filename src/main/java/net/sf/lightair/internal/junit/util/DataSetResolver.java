package net.sf.lightair.internal.junit.util;

import net.sf.lightair.internal.Keywords;
import net.sf.lightair.internal.TestFileResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Resolves dataset files by their file names relative to the class declaring
 * the test method.
 */
public class DataSetResolver implements Keywords {

	private static final Logger log = LoggerFactory.getLogger(DataSetResolver.class);

	private static final String DATA_SET_FILE_EXTENSION = ".xml";

	private final TestFileResolver testFileResolver;

	public DataSetResolver(TestFileResolver testFileResolver) {
		this.testFileResolver = testFileResolver;
	}

	public List<URL> resolve(String profile, Method testMethod, String suffix, List<String> fileNames) {
		log.debug("Resolving dataset for method {} with suffix [{}] and configured file names {}.",
			testMethod, suffix, fileNames);
		try {
			List<URL> resources = new ArrayList<>();
			addFiles(testMethod, suffix, fileNames, resources);
			return resources;
		} catch (RuntimeException e) {
			throw new RuntimeException("Dataset not found: " + fileNames + ".", e);
		}
	}

	/**
	 * Get the default test class and test method file name of the form
	 * <code>[TestClassName].[testMethodName][suffix].xml</code>.
	 *
	 * @param testMethod Test method
	 * @param testClass  Test class
	 * @param suffix     Suffix
	 * @return Default test method file name
	 */
	private String getDefaultClassMethodFileName(Method testMethod, Class<?> testClass, String suffix) {
		return testClass.getSimpleName() + '.' + testMethod.getName() + suffix + DATA_SET_FILE_EXTENSION;
	}

	/**
	 * Get the default test method file name of the form
	 * <code>[TestClassName].[testMethodName][suffix].xml</code>.
	 *
	 * @param testMethod Test method
	 * @param suffix     Suffix
	 * @return Default test method file name
	 */
	private String getDefaultMethodFileName(Method testMethod, String suffix) {
		return testMethod.getName() + suffix + DATA_SET_FILE_EXTENSION;
	}

	/**
	 * Get the default test class file name of the form
	 * <code>[TestClassName][suffix].xml</code>.
	 *
	 * @param testClass Test class
	 * @param suffix    Suffix
	 * @return Default test class file name
	 */
	private String getDefaultClassFileName(Class<?> testClass, String suffix) {
		return testClass.getSimpleName() + suffix + DATA_SET_FILE_EXTENSION;
	}

	/**
	 * Add the resolved default test method file to the list of resources.
	 * <p>
	 * Resolve the default test method dataset file if it exists. If it does not
	 * exist, resolve the default class dataset file.
	 *
	 * @param testMethod Test method
	 * @param suffix     File name suffix
	 * @param resources  Default file is added to this list
	 */
	private void addDefaultFile(Method testMethod, String suffix, List<URL> resources) {
		Class<?> testClass = testMethod.getDeclaringClass();
		String dataSetName = getDefaultClassMethodFileName(testMethod, testClass, suffix);
		Optional<URL> url = testFileResolver.resolveIfExists(testClass, dataSetName);
		if (url.isEmpty()) {
			dataSetName = getDefaultMethodFileName(testMethod, suffix);
			url = testFileResolver.resolveIfExists(testClass, dataSetName);
			if (url.isEmpty()) {
				dataSetName = getDefaultClassFileName(testClass, suffix);
				url = Optional.of(testFileResolver.resolve(testClass, dataSetName));
			}
		}
		resources.add(url.get());
	}

	/**
	 * Add resolved explicit files to the list of files.
	 *
	 * @param testMethod Test method
	 * @param suffix     File name suffix
	 * @param fileNames  Names of explicit files
	 * @param resources  Resolved explicit files are added to this list
	 */
	private void addFiles(Method testMethod, String suffix, List<String> fileNames, List<URL> resources) {
		for (String fileName : fileNames) {
			if (fileName == null) {
				addDefaultFile(testMethod, suffix, resources);
			} else {
				URL resource = testFileResolver.resolve(testMethod.getDeclaringClass(), fileName);
				resources.add(resource);
			}
		}
	}
}
