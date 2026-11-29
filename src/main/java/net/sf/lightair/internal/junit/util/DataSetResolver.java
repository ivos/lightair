package net.sf.lightair.internal.junit.util;

import net.sf.lightair.internal.Keywords;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Resolves dataset files by their file names relative to the class declaring
 * the test method.
 */
public class DataSetResolver implements Keywords {

	private final Logger log = LoggerFactory.getLogger(getClass());

	private static final String DATA_SET_FILE_EXTENSION = ".xml";

	private static String testSourcesDirectory;

	{
		testSourcesDirectory = System.getenv(ENV_TEST_SOURCES_DIRECTORY);
		if (testSourcesDirectory != null) {
			log.info("Set up test sources directory from system property {}, reading dataset files from [{}].",
				ENV_TEST_SOURCES_DIRECTORY, testSourcesDirectory);
		} else {
			log.info("System property {} is not set, reading dataset files from classpath.",
				ENV_TEST_SOURCES_DIRECTORY);
		}
	}

	public List<URL> resolve(String profile, Method testMethod, String suffix, String... fileNames) {
		log.debug("Resolving dataset for method {} with suffix [{}] and configured file names {}.",
			testMethod, suffix, fileNames);
		try {
			List<URL> resources = new ArrayList<>();
			if (fileNames.length == 0) {
				fileNames = addDefaultFile(testMethod, suffix, resources);
			} else {
				addExplicitFiles(testMethod, fileNames, resources);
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
		String dataSetName = getDefaultClassMethodFileName(testMethod,
			testClass, suffix);
		URL url = resolveIfExists(testMethod, dataSetName);
		if (null == url) {
			dataSetName = getDefaultMethodFileName(testMethod, suffix);
			url = resolveIfExists(testMethod, dataSetName);
			if (null == url) {
				dataSetName = getDefaultClassFileName(testClass, suffix);
				url = resolve(testMethod, dataSetName);
			}
		}
		resources.add(url);
		return new String[]{dataSetName};
	}

	/**
	 * Add resolved explicit files to the list of files.
	 *
	 * @param testMethod Test method
	 * @param fileNames  Names of explicit files
	 * @param files      Resolved explicit files are added to this list
	 */
	private void addExplicitFiles(Method testMethod, String[] fileNames, List<URL> files) {
		for (String fileName : fileNames) {
			URL resource = resolve(testMethod, fileName);
			files.add(resource);
		}
	}

	/**
	 * Resolve a file by its name relative to a class declaring the test method.
	 *
	 * @param testMethod Test method
	 * @param fileName   File name to resolve
	 * @return Resolved file
	 */
	public URL resolve(Method testMethod, String fileName) {
		URL url = resolveIfExists(testMethod, fileName);
		if (null == url) {
			throw new RuntimeException("Data set not found [" + fileName + "].");
		}
		return url;
	}

	/**
	 * Resolve a file by its name relative to a class declaring the test method.
	 *
	 * @param testMethod Test method
	 * @param fileName   File name to resolve
	 * @return Resolved file or null if no such file exists
	 */
	public URL resolveIfExists(Method testMethod, String fileName) {
		Class<?> testClass = testMethod.getDeclaringClass();

		if (testSourcesDirectory != null) {
			log.trace("Resolving dataset file [{}] from test sources [{}] relative to class [{}].",
				fileName, testSourcesDirectory, testClass);
			String relativePath = fileName.startsWith("/") ? fileName.substring(1) : fileName;
			Path candidate = Path.of(testSourcesDirectory)
				.resolve(testClass.getPackageName().replace('.', '/'))
				.resolve(relativePath);
			if (Files.isRegularFile(candidate)) {
				try {
					return candidate.toUri().toURL();
				} catch (MalformedURLException e) {
					throw new RuntimeException("Invalid URL for dataset file [" + candidate + "].", e);
				}
			}
			return null;
		}

		log.trace("Resolving dataset file [{}] from classpath relative to class [{}].", fileName, testClass);
		return testClass.getResource(fileName);
	}
}
