package it.verify.annotation;

import net.sf.lightair.LightAir;
import net.sf.lightair.LightAirNGListener;
import net.sf.lightair.annotation.Verify;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testng.annotations.Listeners;

/**
 * Verify custom file names.
 */
@ExtendWith(LightAir.class)
@Listeners(LightAirNGListener.class)
@Verify("custom-verify-1.xml")
@Verify("custom-verify-2.xml")
@Verify
@Verify("custom-verify-3.xml")
public class MixedVerifyTest extends VerifyTestBase {

	@Test
	@org.testng.annotations.Test
	public void test() {
		fillPersons(5);
	}
}
