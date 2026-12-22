package it.setup.annotation;

import net.sf.lightair.LightAir;
import net.sf.lightair.LightAirNGListener;
import net.sf.lightair.annotation.Setup;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testng.annotations.Listeners;

/**
 * Test class is not annotated. Test methods are annotated @Setup.
 */
@ExtendWith(LightAir.class)
@Listeners(LightAirNGListener.class)
public class DefaultMethodSetupTest extends SetupTestBase {

	/**
	 * Loads setup '&lt;test class name>.xml'.
	 */
	@Test
	@org.testng.annotations.Test
	@Setup
	public void classNameXml() {
		verifyPersons("dmc1a", "dmc1b");
	}

	/**
	 * Loads setup '&lt;test class name>.&lt;test method name>.xml'.
	 */
	@Test
	@org.testng.annotations.Test
	@Setup
	public void classNameMethodNameXml() {
		verifyPersons("dmcm1a", "dmcm1b", "dmcm1c");
	}

	/**
	 * Loads setup '&lt;test method name>.xml'.
	 */
	@Test
	@org.testng.annotations.Test
	@Setup
	public void methodNameXml() {
		verifyPersons("dm1a", "dm1b", "dm1c");
	}
}
