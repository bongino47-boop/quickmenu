package de.quickmenu;

/** Ein gespeicherter Ort in der Welt. */
public class Waypoint {
	public String name = "";
	public int x;
	public int y;
	public int z;

	public Waypoint() {
	}

	public Waypoint(String name, int x, int y, int z) {
		this.name = name;
		this.x = x;
		this.y = y;
		this.z = z;
	}
}
