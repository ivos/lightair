package it.setup.annotation;

import net.sf.lightair.LightAir;
import net.sf.lightair.LightAirNGListener;
import net.sf.lightair.annotation.Setup;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testng.annotations.Listeners;

/**
 * Method annotation overrides Setup annotation on class.
 */
@ExtendWith(LightAir.class)
@Listeners(LightAirNGListener.class)
@Setup({"ignored-1.xml", "ignored-2.xml"})
public class MethodVsClassSetupTest extends SetupTestBase {

	/**
	 * Method with Setup.
	 */
	@Test
	@org.testng.annotations.Test
	@Setup({"custom-setup-1.xml", "custom-setup-2.xml"})
	public void methodSetup() {
		verifyPersons("c1a", "c2a", "c2b");
	}

	/**
	 * Method with Setup.List.
	 */
	@Test
	@org.testng.annotations.Test
	@Setup.List({
		@Setup("custom-setup-1.xml"),
		@Setup("custom-setup-2.xml")
	})
	public void methodSetupList() {
		verifyPersons("c1a", "c2a", "c2b");
	}

	/**
	 * Method with multiple Setups.
	 */
	@Test
	@org.testng.annotations.Test
	@Setup("custom-setup-1.xml")
	@Setup("custom-setup-2.xml")
	public void methodSetupMultiple() {
		verifyPersons("c1a", "c2a", "c2b");
	}

	/**
	 * Method with Setup.List and Setup.
	 */
	@Test
	@org.testng.annotations.Test
	@Setup.List({
		@Setup("custom-setup-1.xml"),
		@Setup("custom-setup-2.xml")
	})
	@Setup({"custom-setup-3.xml", "custom-setup-4.xml"})
	public void methodSetupListMultiple() {
		verifyPersons("c1a", "c2a", "c2b", "c3a", "c4a", "c4b");
	}
}
