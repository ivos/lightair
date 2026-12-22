package net.sf.lightair;

import net.sf.lightair.internal.Awaiting;
import net.sf.lightair.internal.Compare;
import net.sf.lightair.internal.Convert;
import net.sf.lightair.internal.Keywords;
import net.sf.lightair.internal.Properties;
import net.sf.lightair.internal.Report;
import net.sf.lightair.internal.State;
import net.sf.lightair.internal.Xml;
import net.sf.lightair.internal.Xsd;
import net.sf.lightair.internal.db.Delete;
import net.sf.lightair.internal.db.ExecuteQuery;
import net.sf.lightair.internal.db.ExecuteUpdate;
import net.sf.lightair.internal.db.Insert;
import net.sf.lightair.internal.db.Select;
import net.sf.lightair.internal.junit.util.Factory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.time.Clock;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static net.sf.lightair.internal.State.getState;
import static net.sf.lightair.internal.State.state;

/**
 * Light Air's programmatic API.
 * <p>
 * The general contract is to {@link LightAirApi#initialize(String)} and {@link LightAirApi#shutdown()}
 * and in between perform either {@link LightAirApi#generateXsd()} call
 * or (a series of) {@link LightAirApi#setup(Map)} and {@link LightAirApi#verify(Map)} or
 * {@link LightAirApi#await(Map)} calls.
 * <p>
 * To generate XSD files:
 * <pre>
 * Api.initialize(Api.getPropertiesFileName());
 * Api.generateXsd();
 * Api.shutdown();
 * </pre>
 * <p>
 * To set up and verify database:
 * <pre>
 * Map&lt;String, List&lt;String&gt;&gt; fileNames = new HashMap&lt;&gt;();
 * fileNames.put(Keywords.DEFAULT_PROFILE, Arrays.asList("my-dataset-1.xml", "my-dataset-2.xml"));
 *
 * Api.initialize(Api.getPropertiesFileName());
 * Api.setup(fileNames);
 * // ...execute function under test...
 * Api.verify(fileNames);
 * // ...or for asynchronous functionality:
 * Api.await(fileNames);
 * // ...possibly repeat setup and verify / await for other tests...
 * Api.shutdown();
 * </pre>
 */
public class LightAirApi implements Keywords {

	private static final Logger log = LoggerFactory.getLogger(LightAirApi.class);

	private static Clock clock = Clock.systemDefaultZone();

	/**
	 * Get the file name of the main properties file.
	 *
	 * @return file name
	 */
	public static String getPropertiesFileName() {
		return System.getProperty(ENV_PROPERTIES_PROPERTY_NAME, DEFAULT_PROPERTIES_FILE_NAME);
	}

	/**
	 * Initialize Light Air.
	 * <p>
	 * NOTE: ALWAYS call {@link LightAirApi#shutdown()} after initialize() to properly release resources.
	 *
	 * @param propertiesFileName file name of the main Light Air properties
	 */
	public static void initialize(String propertiesFileName) {
		State.initialize(propertiesFileName);
		Factory.initialize(getState().getProperties());
	}

	/**
	 * Initialize Light Air using the default properties file name.
	 * <p>
	 * NOTE: ALWAYS call {@link LightAirApi#shutdown()} after initialize() to properly release resources.
	 */
	public static void initialize() {
		initialize(getPropertiesFileName());
	}

	/**
	 * Shutdown previously initialized Light Air to properly release resources, like DB connections.
	 */
	public static void shutdown() {
		State.shutdown();
	}

	/**
	 * Re-initialize already initialized Light Air.
	 * <p>
	 * Reloads the properties file(s) and cleanly re-initializes Light Air.
	 * <p>
	 * NOTE: ALWAYS call {@link LightAirApi#shutdown()} after initialize() to properly release resources.
	 */
	public static void reInitialize() {
		State.reInitialize();
		Factory.initialize(getState().getProperties());
	}

	/**
	 * Initialize Light Air if it is not initialized already.
	 *
	 * @param propertiesFileName file name of the main Light Air properties
	 */
	public static void ensureInitialized(String propertiesFileName) {
		log.trace("Ensuring Light Air has been initialized.");
		if (state().isEmpty()) {
			initialize(propertiesFileName);
		}
	}

	/**
	 * Shutdown Light Air to properly release resources, like DB connections, if it is not shutdown already.
	 */
	public static void ensureShutdown() {
		log.trace("Ensuring Light Air has been shutdown.");
		if (state().isPresent()) {
			shutdown();
		}
	}

	/**
	 * Ensure a clean shutdown on JVM exit.
	 */
	public static void ensureShutdownOnExit() {
		Runtime.getRuntime().addShutdownHook(new Thread(LightAirApi::ensureShutdown));
	}

	/**
	 * Initialize Light Air if it is not initialized already using the default properties file name,
	 * ensuring clean shutdown on JVM exit.
	 */
	public static void ensureInitializedWithShutdownOnExit() {
		ensureInitialized(getPropertiesFileName());
		ensureShutdownOnExit();
	}

	/**
	 * Generate XSD files from the database structure.
	 */
	public static void generateXsd() {
		Xsd.generate(getState().getProperties(), getState().getStructures());
	}

	/**
	 * Setup database.
	 *
	 * @param fileNames map of profile names to lists of names of setup dataset files for the profile
	 */
	public static void setup(Map<String, List<String>> fileNames) {
		log.info("Performing setup for files {}.", fileNames);
		Map<String, List<Map<String, Object>>> xmlDatasets = Xml.read(fileNames);
		Map<String, List<Map<String, Object>>> datasets = Convert.convert(clock, getState().getStructures(),
			getState().getIndex(), xmlDatasets);

		for (String profile : datasets.keySet()) {
			Map<String, String> profileProperties = getState().getProperties().get(profile);
			Map<String, Map<String, Map<String, Object>>> profileStructure = getState().getStructures().get(profile);
			List<Map<String, Object>> dataset = datasets.get(profile);
			Connection connection = getState().getConnections().get(profile);

			List<Map<String, Object>> statements = new ArrayList<>();
			statements.addAll(Delete.create(profileProperties, profileStructure, dataset));
			statements.addAll(Insert.create(profileProperties, profileStructure, dataset));

			ExecuteUpdate.run(connection, statements);
		}
		log.debug("Finished setup for files {}.", fileNames);
	}

	/**
	 * Verify database.
	 *
	 * @param fileNames map of profile names to lists of names of verification dataset files for the profile
	 */
	public static void verify(Map<String, List<String>> fileNames) {
		log.info("Performing verify for files {}.", fileNames);

		String report = generateReport(fileNames);

		if (!report.isEmpty()) {
			throw new AssertionError(report);
		}
		log.debug("Finished verify for files {}.", fileNames);
	}

	/**
	 * Verify database after an asynchronous test.
	 * <p>
	 * Verifies the database repeatedly until either the result is successful or timeout has expired.
	 *
	 * @param fileNames map of profile names to lists of names of verification dataset files for the profile
	 */
	public static void await(Map<String, List<String>> fileNames) {
		log.info("Performing await for files {}.", fileNames);
		Map<String, String> defaultProfileProperties = getState().getProperties().get(DEFAULT_PROFILE);
		long defaultProfileLimit = Properties.getLimit(defaultProfileProperties);

		String report = Awaiting.awaitEmpty(defaultProfileLimit, () -> generateReport(fileNames));

		if (!report.isEmpty()) {
			throw new AssertionError(report);
		}
		log.debug("Finished await for files {}.", fileNames);
	}

	private static String generateReport(Map<String, List<String>> fileNames) {
		Map<String, List<Map<String, Object>>> xmlDatasets = Xml.read(fileNames);
		Map<String, List<Map<String, Object>>> expectedDatasets =
			Convert.convert(clock, getState().getStructures(), getState().getIndex(), xmlDatasets);

		Map<String, Map<String, List<Map<String, Object>>>> actualDatasets = new LinkedHashMap<>();
		for (String profile : expectedDatasets.keySet()) {
			Map<String, String> profileProperties = getState().getProperties().get(profile);
			Map<String, Map<String, Map<String, Object>>> profileStructure = getState().getStructures().get(profile);
			List<Map<String, Object>> expectedDataset = expectedDatasets.get(profile);
			Connection connection = getState().getConnections().get(profile);

			List<Map<String, Object>> statements = Select.create(profileProperties, profileStructure, expectedDataset);
			actualDatasets.put(profile, ExecuteQuery.run(connection, statements));
		}
		actualDatasets = Collections.unmodifiableMap(actualDatasets);

		Map<String, String> defaultProfileProperties = getState().getProperties().get(DEFAULT_PROFILE);
		Map<String, Map<String, Map<String, List<?>>>> differences =
			Compare.compare(defaultProfileProperties, expectedDatasets, actualDatasets);
		return Report.report(differences);
	}

	/**
	 * Set the clock to be used for time-based data types processing.
	 *
	 * @param clock Clock instance to be used
	 */
	public static void setClock(Clock clock) {
		log.info("Setting clock to {}.", clock);
		LightAirApi.clock = clock;
	}

	/**
	 * Set a fixed time to be used for time-based data types processing.
	 *
	 * @param fixedTime Time to fix
	 */
	public static void setFixedTime(ZonedDateTime fixedTime) {
		setClock(Clock.fixed(fixedTime.toInstant(), fixedTime.getZone()));
	}

	/**
	 * Reset the clock to be used for time-based data types processing
	 * to system time in the system default time zone.
	 */
	public static void resetClock() {
		setClock(Clock.systemDefaultZone());
	}
}
