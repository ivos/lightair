package net.sf.lightair.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;

public class TestFileResolver implements Keywords {

	private static final Logger log = LoggerFactory.getLogger(TestFileResolver.class);

	private final String testSourcesDirectory;

	public TestFileResolver(Map<String, Map<String, String>> properties) {
		testSourcesDirectory = properties.get(DEFAULT_PROFILE).get(TEST_SOURCES_DIRECTORY);

		if (testSourcesDirectory != null) {
			log.info("Set up test sources directory, reading dataset files from [{}].", testSourcesDirectory);
		} else {
			log.info("Test sources directory is not set, reading dataset files from classpath.");
		}
	}

	/**
	 * Resolve a file by its name relative to a test class.
	 *
	 * @param testClass Test class
	 * @param fileName  File name to resolve
	 * @return Resolved file
	 */
	public URL resolve(Class<?> testClass, String fileName) {
		return resolveIfExists(testClass, fileName)
			.orElseThrow(() -> new RuntimeException("Data set not found [" + fileName + "]."));
	}

	/**
	 * Resolve a file by its name relative to a test class.
	 *
	 * @param testClass Test class
	 * @param fileName  File name to resolve
	 * @return Resolved file or empty Optional if no such file exists
	 */
	public Optional<URL> resolveIfExists(Class<?> testClass, String fileName) {
		if (testSourcesDirectory != null) {
			log.trace("Resolving dataset file [{}] from test sources [{}] relative to class [{}].",
				fileName, testSourcesDirectory, testClass);
			String relativePath = fileName.startsWith("/") ? fileName.substring(1) : fileName;
			Path candidate = Path.of(testSourcesDirectory)
				.resolve(testClass.getPackageName().replace('.', '/'))
				.resolve(relativePath);
			if (Files.isRegularFile(candidate)) {
				try {
					return Optional.of(candidate.toUri().toURL());
				} catch (MalformedURLException e) {
					throw new RuntimeException("Invalid URL for dataset file [" + candidate + "].", e);
				}
			}
			return Optional.empty();
		}

		log.trace("Resolving dataset file [{}] from classpath relative to class [{}].", fileName, testClass);
		return Optional.ofNullable(testClass.getResource(fileName));
	}
}
