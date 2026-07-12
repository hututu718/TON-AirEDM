package model;

import java.util.ArrayList;

public class EdgeServer {
	private Location location = new Location();
	private double radius = 0;
	private double[] capacity=new double[ConstNum.dResource];
	private double[] usedCapacity=new double[ConstNum.dResource];
	private double[] channelPower = new double[ConstNum.nChannel];
	private double[] channelUsedPower = new double[ConstNum.nChannel];
	private ArrayList<ArrayList<Integer>> channleUsers = new ArrayList<>();
	
	public EdgeServer(){}
	public EdgeServer(EdgeServer s) {
		this.location = s.getLocation();
		this.radius = s.getRadius();

		this.capacity = s.getCapacity();
		this.usedCapacity = new double[ConstNum.dResource];
		this.channelPower = new double[ConstNum.nChannel];
		for(int j=0;j<ConstNum.nChannel;j++) {
			channelPower[j] = ConstNum.power;
		}
		this.channelUsedPower = new double[ConstNum.nChannel];

		this.channleUsers = new ArrayList<>();
		for (int i = 0; i < ConstNum.nChannel; i++) {
			this.channleUsers.add(new ArrayList<Integer>());
		}
	}

	public Location getLocation() {
		return location;
	}
	public void setLocation(Location location) {
		this.location = location;
	}

	public double[] getCapacity() {
		return this.capacity;
	}
	public void setCapacity(double[] capacity) {
		this.capacity=capacity;
	}

	public double getRadius() {
		return radius;
	}
	public void setRadius(double radius) {
		this.radius = radius;
	}

	public double[] getUsedCapacity() {
		return usedCapacity;
	}
	public void setUsedCapacity(double[] usedCapacity) {
		this.usedCapacity = usedCapacity;
	}
	public static boolean remainingCapacitiesCheck(EdgeServer server,EdgeUser user) {
		boolean isAva = true;
		for(int i=0;i<ConstNum.dResource;i++) {
			if(server.getCapacity()[i]<server.getUsedCapacity()[i]+user.getResource()[i]) {
				isAva = false;
				break;
			}
		}
		return isAva;
	}
	public static void addUsedCapacities(EdgeServer server,EdgeUser user) {
		double[] usedCapacities = new double[ConstNum.dResource];
		for(int i=0;i<ConstNum.dResource;i++) {
			usedCapacities[i] = server.getUsedCapacity()[i] + user.getResource()[i];  
		}
		server.setUsedCapacity(usedCapacities);
	}
	public static void removeUsedCapacities(EdgeServer server,EdgeUser user) {
		double[] usedCapacities = new double[ConstNum.dResource];
		for(int i=0;i<ConstNum.dResource;i++) {
			usedCapacities[i] = server.getUsedCapacity()[i] - user.getResource()[i];  
		}
		server.setUsedCapacity(usedCapacities);
	}
	public static void resetServerSet(ArrayList<EdgeServer> servers) {
		for(int i=0;i<servers.size();i++) {
			double[] usedCapacity = new double[ConstNum.dResource];
			servers.get(i).setUsedCapacity(usedCapacity);

			double[] usedPower = new double[ConstNum.nChannel];
			servers.get(i).setChannelUsedPower(usedPower);

			for(int j=0;j<ConstNum.nChannel;j++) {
				servers.get(i).getChannleUsers().get(j).clear();
			}
		}
	}

	public static void addUsedPower(EdgeServer server, int channelIndex, double power) {
		double [] usedPower = new double[ConstNum.nChannel];
		for(int i=0;i<ConstNum.nChannel;i++) {
			usedPower[i] = server.getChannelUsedPower()[i]; 
		}
		usedPower[channelIndex] += power;
		server.setChannelUsedPower(usedPower);
	}
	public static void removeUsedPower(EdgeServer server, int channelIndex, double power) {
		double [] usedPower = new double[ConstNum.nChannel];
		for(int i=0;i<ConstNum.nChannel;i++) {
			usedPower[i] = server.getChannelUsedPower()[i]; 
		}
		usedPower[channelIndex] -= power;
		server.setChannelUsedPower(usedPower);
	}
	public double[] getChannelPower() {
		return channelPower;
	}
	public void setChannelPower(double[] channelPower) {
		this.channelPower = channelPower;
	}
	public double[] getChannelUsedPower() {
		return channelUsedPower;
	}
	public void setChannelUsedPower(double[] channelUsedPower) {
		this.channelUsedPower = channelUsedPower;
	}
	public double getRemainingPower( int channelIndex) {
		double remainingPower = 0;
		remainingPower = channelPower[channelIndex] - channelUsedPower[channelIndex];
		return remainingPower;
	}

	public ArrayList<ArrayList<Integer>> getChannleUsers() {
		return channleUsers;
	}
	public void removeChannelUser(int channelIndex, int userId){
		channleUsers.get(channelIndex).remove(Integer.valueOf(userId));
	}

}
