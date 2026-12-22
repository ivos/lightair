package it.setup.annotation;

import net.sf.lightair.LightAir;
import net.sf.lightair.LightAirNGListener;
import net.sf.lightair.annotation.Setup;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testng.annotations.Listeners;

@ExtendWith(LightAir.class)
@Listeners(LightAirNGListener.class)
@Setup("custom-setup-1.xml")
@Setup("custom-setup-2.xml")
@Setup
@Setup("custom-setup-3.xml")
public class MixedSetupTest extends SetupTestBase {

	@Test
	@org.testng.annotations.Test
	public void test() {
		verifyPersons("c1a", "c2a", "c2b", "mx1a", "mx1b", "c3a");
	}
}
