package unit.internal.util;

import net.sf.lightair.internal.junit.util.DataSetResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.net.URL;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.fail;

public class DataSetResolverTest {

	DataSetResolver r = new DataSetResolver();
	Class<?> testClass;
	String fileName = "file.txt";

	public void aMethod() {
	}

	@BeforeEach
	public void before() throws Exception {
		testClass = DataSetResolverTest.class.getDeclaredMethod("aMethod", (Class<?>[]) null)
			.getDeclaringClass();
	}

	@Test
	public void resolveIfExists_Exists() {
		URL url = r.resolveIfExists(testClass, fileName);
		assertNotNull(url);
		assertEquals(fileName, new File(url.getPath()).getName());
	}

	@Test
	public void resolveIfExists_NotExists() {
		assertNull(r.resolveIfExists(testClass, "nonexistent"));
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
