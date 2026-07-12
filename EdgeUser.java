package model;

import java.util.ArrayList;
import java.util.Random;

public class EdgeUser {
	private int userId; // Unique identifier
	private double dataSize;
	private double targetRate;
    private double[] resource=new double[ConstNum.dResource];
	private ArrayList<Integer> coveredserver=new ArrayList<Integer>();
	private Location location = new Location();
	private int lifetime = 1;
	private double h2Random = 0; // for NOMA
	private boolean isProcessed = false;
	private Decision decision = new Decision(-1, -1);

	public EdgeUser(){ }
	public EdgeUser(EdgeUser u, Random rad) {
		this.location = u.getLocation();
		this.h2Random = u.getH2Random();
		this.dataSize = (ConstNum.minTaskSize + ConstNum.maxTaskSize)/2 + rad.nextGaussian() * 0.75;
		double lambda = 0.5;
		int lifetime = 1 + (int)(-Math.log(1 - rad.nextDouble()) / lambda);
		lifetime = Math.min(6, lifetime);
		this.lifetime = lifetime;
		this.isProcessed = false;

		this.resource = u.getResource().clone();
		this.decision = new Decision(-1,-1);
		this.coveredserver = (u.getCoveredserver() != null) ? new ArrayList<>(u.getCoveredserver()) : new ArrayList<>();
	}

	public int getUserId() {
		return userId;
	}
	public void setUserId(int userId) {
		this.userId = userId;
	}

	public double getDataSize() {
		return dataSize;
	}
	public void setDataSize(double dataSize) {
		dataSize = dataSize;
	}

	public double getTargetRate() {
		return targetRate;
	}
	public void setTargetRate(double targetRate) {
		this.targetRate = targetRate;
	}

	public Decision getDecision() {
		return decision;
	}
	public void setDecision(Decision decision) {
		this.decision = decision;
	}

	public int getLifetime() {
		return lifetime;
	}
	public void setLifetime(int lifetime) {
		this.lifetime = lifetime;
	}
	public void resetLifetime(){
		this.lifetime--;
	}

	public boolean isProcessed() {
		return isProcessed;
	}
	public void setProcessed(boolean processed) {
		isProcessed = processed;
	}

	public double[] getResource(){
		return resource;
	}
	public void setResource(double res[]){
		resource=res;
	}

	public ArrayList<Integer> getCoveredserver() {
		return this.coveredserver;
	}

	public Location getLocation() {
		return location;
	}
	public void setLocation(Location location) {
		this.location = location;
	}

	public double getH2Random() {
		return h2Random;
	}
	public void setH2Random(double h2Random) {
		this.h2Random = h2Random;
	}

}
