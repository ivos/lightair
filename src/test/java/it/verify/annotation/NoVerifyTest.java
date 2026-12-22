package it.verify.annotation;

import net.sf.lightair.LightAir;
import net.sf.lightair.LightAirNGListener;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testng.annotations.Listeners;

/**
 * Verify custom file names.
 */
@ExtendWith(LightAir.class)
@Listeners(LightAirNGListener.class)
public class NoVerifyTest extends VerifyTestBase {

	@Test
	@org.testng.annotations.Test
	public void test() {
		fillPersons(0);
	}
}
