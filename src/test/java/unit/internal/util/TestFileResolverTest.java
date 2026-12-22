package unit.internal.util;

import net.sf.lightair.internal.Keywords;
import net.sf.lightair.internal.TestFileResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.net.URL;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class TestFileResolverTest implements Keywords {

	TestFileResolver r = new TestFileResolver(Map.of(DEFAULT_PROFILE, Map.of()));
	Class<?> testClass;
	String fileName = "file.txt";

	public void aMethod() {
	}

	@BeforeEach
	public void before() throws Exception {
		testClass = TestFileResolverTest.class.getDeclaredMethod("aMethod", (Class<?>[]) null)
			.getDeclaringClass();
	}

	@Test
	public void resolveIfExists_Exists() {
		Optional<URL> url = r.resolveIfExists(testClass, fileName);
		assertTrue(url.isPresent());
		assertEquals(fileName, new File(url.get().getPath()).getName());
	}

	@Test
	public void resolveIfExists_NotExists() {
		assertTrue(r.resolveIfExists(testClass, "nonexistent").isEmpty());
	}

	@Test
	public void resolve_Exists() {
		assertEquals(fileName, new File(r.resolve(testClass, fileName).getPath()).getName());
	}

	@Test
	public void resolve_NotExists() {
		try {
			r.resolve(testClass, "nonexistent");
			fail("Should throw");
		} catch (RuntimeException e) {
			assertEquals("Data set not found [nonexistent].", e.getMessage());
		}
	}
}
