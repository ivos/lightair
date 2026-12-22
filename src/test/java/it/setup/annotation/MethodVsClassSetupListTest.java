package it.setup.annotation;

import net.sf.lightair.LightAir;
import net.sf.lightair.LightAirNGListener;
import net.sf.lightair.annotation.Setup;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testng.annotations.Listeners;

/**
 * Method annotation overrides Setup.List annotation on class.
 */
@ExtendWith(LightAir.class)
@Listeners(LightAirNGListener.class)
@Setup.List({
	@Setup("ignored-1.xml"),
	@Setup("ignored-2.xml")
})
public class MethodVsClassSetupListTest extends SetupTestBase {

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
		@Setup("custom-setup-2.xml"),
		@Setup("custom-setup-3.xml")
	})
	public void methodSetupList() {
		verifyPersons("c2a", "c2b", "c3a");
	}

	/**
	 * Method with multiple Setup annotations.
	 */
	@Test
	@org.testng.annotations.Test
	@Setup("custom-setup-2.xml")
	@Setup("custom-setup-3.xml")
	public void methodSetupMultiple() {
		verifyPersons("c2a", "c2b", "c3a");
	}
}
