package model;

public class Decision {
	private int server = 0;
	private int channel = 0;
	private double power = 0;
	private double dataRate = 0;
	
	public int getServer() {
		return server;
	}
	public void setServer(int server) {
		this.server = server;
	}

	public int getChannel() {
		return channel;
	}
	public void setChannel(int channel) {
		this.channel = channel;
	}
	
	public Decision() {}
	public Decision(int server, int channel) {
		this.server = server;
		this.channel = channel;
	}
	public Decision(Decision decision) {
		this.server = decision.getServer();
		this.channel = decision.getChannel();
		this.power = decision.getPower();
		this.dataRate = decision.getDataRate();
	}
	
	public static boolean isUnallocated(Decision decision) {
		boolean isUnallocated = true;
		if(decision.getServer() != -1 || decision.getChannel() != -1) {
			isUnallocated = false;
		}
		return isUnallocated;
	}

	public double getPower() {
		return power;
	}
	public void setPower(double power) {
		this.power = power;
	}

	public double getDataRate() {
		return dataRate;
	}
	public void setDataRate(double dataRate) {
		this.dataRate = dataRate;
	}

}
