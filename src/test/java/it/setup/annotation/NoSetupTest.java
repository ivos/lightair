package it.setup.annotation;

import net.sf.lightair.LightAir;
import net.sf.lightair.LightAirNGListener;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testng.annotations.Listeners;

@ExtendWith(LightAir.class)
@Listeners(LightAirNGListener.class)
public class NoSetupTest extends SetupTestBase {

	@Test
	@org.testng.annotations.Test
	public void test() {
		verifyPersons();
	}
}
