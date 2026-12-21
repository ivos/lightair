package net.sf.lightair;

public class StateAlreadyInitializedException extends RuntimeException {

	public StateAlreadyInitializedException() {
		super("Light Air State has already been initialized. Please call LightAirApi.shutdown() first.");
	}
}
