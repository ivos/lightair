package it.verify.annotation;

import net.sf.lightair.LightAir;
import net.sf.lightair.LightAirNGListener;
import net.sf.lightair.annotation.Verify;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testng.annotations.Listeners;

/**
 * Method annotation overrides Verify.List annotation on class.
 */
@ExtendWith(LightAir.class)
@Listeners(LightAirNGListener.class)
@Verify.List({
	@Verify("ignored-1.xml"),
	@Verify("ignored-2.xml")
})
public class MethodVsClassVerifyListTest extends VerifyTestBase {

	/**
	 * Method with Verify.
	 */
	@Test
	@org.testng.annotations.Test
	@Verify({"custom-verify-1.xml", "custom-verify-2.xml"})
	public void classNameXml() {
		fillPersons(2);
	}

	/**
	 * Method with Verify.List.
	 */
	@Test
	@org.testng.annotations.Test
	@Verify.List({
		@Verify("custom-verify-1.xml"),
		@Verify("custom-verify-2.xml")
	})
	public void methodVerifyList() {
		fillPersons(2);
	}

	/**
	 * Method with multiple Verify annotations.
	 */
	@Test
	@org.testng.annotations.Test
	@Verify("custom-verify-1.xml")
	@Verify("custom-verify-2.xml")
	public void methodVerifyMultiple() {
		fillPersons(2);
	}
}
