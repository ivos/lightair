package it.setup.annotation;

import net.sf.lightair.LightAir;
import net.sf.lightair.LightAirNGListener;
import net.sf.lightair.annotation.Setup;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testng.annotations.Listeners;

/**
 * Test class is annotated @Setup.
 */
@ExtendWith(LightAir.class)
@Listeners(LightAirNGListener.class)
@Setup
public class DefaultClassSetupTest extends SetupTestBase {

	/**
	 * Loads setup '&lt;test class name>.xml'.
	 */
	@Test
	@org.testng.annotations.Test
	public void classNameXml() {
		verifyPersons("dcc1a", "dcc1b");
	}

	/**
	 * Loads setup '&lt;test class name>.&lt;test method name>.xml'.
	 */
	@Test
	@org.testng.annotations.Test
	public void classNameMethodNameXml() {
		verifyPersons("dccm1a", "dccm1b", "dccm1c");
	}

	/**
	 * Loads setup '&lt;test method name>.xml'.
	 */
	@Test
	@org.testng.annotations.Test
	public void methodNameXml() {
		verifyPersons("dm1a", "dm1b", "dm1c");
	}
}
