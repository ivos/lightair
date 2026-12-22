package net.sf.lightair;

public class StateNotInitializedException extends RuntimeException {

	public StateNotInitializedException() {
		super("Light Air State has not been initialized. Please call LightAirApi.initialize() first.");
	}
}
