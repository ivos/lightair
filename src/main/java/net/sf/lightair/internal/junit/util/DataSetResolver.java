package net.sf.lightair.internal.junit.util;

import net.sf.lightair.internal.Keywords;
import net.sf.lightair.internal.TestFileResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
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

	public List<URL> resolve(String profile, Method testMethod, String suffix, String... fileNames) {
		log.debug("Resolving dataset for method {} with suffix [{}] and configured file names {}.",
			testMethod, suffix, fileNames);
		try {
			List<URL> resources = new ArrayList<>();
			if (fileNames.length == 0) {
				fileNames = addDefaultFile(testMethod, suffix, resources);
			} else {
				addExplicitFiles(testMethod.getDeclaringClass(), fileNames, resources);
			}
			return resources;
		} catch (RuntimeException e) {
			String datasetName = fileNames.length == 0 ? "<default>" : Arrays.toString(fileNames);
			throw new RuntimeException("Data set not found: " + datasetName + ".", e);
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
		return testClass.getSimpleName() + '.' + testMethod.getName() + suffix
			+ DATA_SET_FILE_EXTENSION;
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
	 * @return Default dataset file name as a 1-sized array
	 */
	private String[] addDefaultFile(Method testMethod, String suffix, List<URL> resources) {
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
		return new String[]{dataSetName};
	}

	/**
	 * Add resolved explicit files to the list of files.
	 *
	 * @param testClass Test class
	 * @param fileNames Names of explicit files
	 * @param files     Resolved explicit files are added to this list
	 */
	private void addExplicitFiles(Class<?> testClass, String[] fileNames, List<URL> files) {
		for (String fileName : fileNames) {
			URL resource = testFileResolver.resolve(testClass, fileName);
			files.add(resource);
		}
	}
}
