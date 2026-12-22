package net.sf.lightair.internal.junit;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Abstract base class for test rules.
 *
 * @param <T> Type of annotation that configures the test rule
 */
public abstract class AbstractTestRule<T extends Annotation> {

	private final Method testMethod;
	private final Map<String, List<String>> fileNamesByProfile;

	/**
	 * Constructor.
	 *
	 * @param testMethod     Java reflection method on which the test rule is being applied
	 * @param annotationType Type of annotation that configures the test rule
	 * @param toProfile      Reads the profile name from an annotation
	 * @param toFileNames    Reads the file names from an annotation
	 */
	public AbstractTestRule(Method testMethod, Class<T> annotationType,
		Function<T, String> toProfile, Function<T, String[]> toFileNames
	) {
		this.testMethod = testMethod;
		this.fileNamesByProfile = toFileNamesByProfile(testMethod, annotationType, toProfile, toFileNames);
	}

	/**
	 * Executes before the test method.
	 */
	public void before() {
	}

	/**
	 * Executes after the test method.
	 */
	public void after() {
	}

	/**
	 * Return the test method on which the test rule is applied.
	 *
	 * @return Test method
	 */
	public Method getTestMethod() {
		return testMethod;
	}

	/**
	 * Return the dataset file names collected from the annotations, keyed by profile.
	 * Profiles and file names keep the order in which they are declared.
	 *
	 * @return File names by profile, empty if there are no annotations
	 */
	public Map<String, List<String>> getFileNamesByProfile() {
		return fileNamesByProfile;
	}

	public static <T extends Annotation> Map<String, List<String>> toFileNamesByProfile(Method testMethod,
		Class<T> annotationType, Function<T, String> toProfile, Function<T, String[]> toFileNames
	) {
		T[] annotations = testMethod.getAnnotationsByType(annotationType);
		if (0 == annotations.length) {
			annotations = testMethod.getDeclaringClass().getAnnotationsByType(annotationType);
		}

		Map<String, List<String>> map = new LinkedHashMap<>();
		for (T annotation : annotations) {
			String[] fileNames = toFileNames.apply(annotation);
			Collections.addAll(
				map.computeIfAbsent(toProfile.apply(annotation), key -> new ArrayList<>()),
				fileNames.length == 0 ? new String[]{null} : fileNames
			);
		}
		return Collections.unmodifiableMap(map);
	}
}
