package net.sf.lightair.internal;

import net.sf.lightair.StateAlreadyInitializedException;
import net.sf.lightair.StateNotInitializedException;
import net.sf.lightair.internal.auto.Index;
import net.sf.lightair.internal.db.Structure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.util.Map;
import java.util.Optional;

public class State {

	private static final Logger log = LoggerFactory.getLogger(State.class);

	private String propertiesFileName;
	private Map<String, Map<String, String>> properties;
	private Map<String, Connection> connections;
	private Map<String, Map<String, Map<String, Map<String, Object>>>> structures;
	private Map<String, String> index;

	private static State state = null;

	private State() {
	}

	public static Optional<State> state() {
		if (state == null) {
			return Optional.empty();
		}
		return Optional.of(state);
	}

	public static State getState() {
		return state()
			.orElseThrow(StateNotInitializedException::new);
	}

	public static void initialize(String propertiesFileName) {
		if (state != null) {
			throw new StateAlreadyInitializedException();
		}
		State theState = new State();
		theState.propertiesFileName = propertiesFileName;
		theState.performInitialization();
		state = theState;
		log.debug("Light Air has initialized.");
	}

	public static void shutdown() {
		log.debug("Shutting down Light Air.");
		state.performShutdown();
		state = null;
		log.info("Light Air has shut down.");
	}

	public static void reInitialize() {
		log.info("Re-initializing Light Air.");
		state.performShutdown();
		state.performInitialization();
		log.debug("Light Air has re-initialized.");
	}

	private void performInitialization() {
		properties = Properties.load(propertiesFileName);
		connections = Connections.open(properties);
		structures = Structure.loadAll(properties, connections);
		index = Index.readAndUpdate(properties, structures);
	}

	private void performShutdown() {
		Connections.close(connections);
		index = null;
		structures = null;
		connections = null;
		properties = null;
	}

	public Map<String, Map<String, String>> getProperties() {
		return properties;
	}

	public Map<String, Connection> getConnections() {
		return connections;
	}

	public Map<String, Map<String, Map<String, Map<String, Object>>>> getStructures() {
		return structures;
	}

	public Map<String, String> getIndex() {
		return index;
	}
}
