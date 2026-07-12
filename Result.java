package model;

import java.util.ArrayList;

public class Result {
	private int nAlloUsers = 0;
	private double timeConsumption = 0;
	private double dataRate = 0;
	private double trasmissionLatency = 0;
	private double QoE = 0;

	public int getnAlloUsers() {
		return nAlloUsers;
	}
	public void setnAlloUsers(int nAlloUsers) {
		this.nAlloUsers = nAlloUsers;
	}

	public double getTimeConsumption() {
		return timeConsumption;
	}
	public void setTimeConsumption(double timeConsumption) {
		this.timeConsumption = timeConsumption;
	}

	public Result() {}

	public static int getNumofAlloUsers(ArrayList<EdgeUser> users) {
		int num = 0;
		for(int i=0;i<users.size();i++) {
			if(!Decision.isUnallocated(users.get(i).getDecision())) {
				num++;
			}
		}
		return num;
	}

	public static double getOverallDataRate(ArrayList<EdgeUser> users) {
		double dataRate = 0;
		for(int i=0;i<users.size();i++) {
			dataRate += users.get(i).getDecision().getDataRate();
		}
		return dataRate;
	}

	// communication latency
	public static double calTrasmissionLatency( ArrayList<EdgeUser> users, int droppedRequestsFromPrev, double totalRate) {
		double overallLatency = 0;
		double totalSize = 0;

		for(int i = 0; i < users.size(); i++) {
			totalSize += users.get(i).getDataSize();
		}

		// For non-online algorithms, a penalty is imposed on the requests
		// discarded from the previous time slotthat were left unprocessed.
		overallLatency = (totalSize + ConstNum.MAX_TIMEOUT_LIMIT*droppedRequestsFromPrev*(ConstNum.minTaskSize + ConstNum.maxTaskSize)/2)/totalRate;
		return overallLatency;
	}
	public double getTrasmissionLatency() {
		return trasmissionLatency;
	}
	public void setTrasmissionLatency(double trasmissionLatency) {
		this.trasmissionLatency = trasmissionLatency;
	}

	public double getDataRate() {
		return dataRate;
	}
	public void setDataRate(double dataRate) {
		this.dataRate = dataRate;
	}

	public static double calQoE(ArrayList<EdgeUser> users){
		double totalQoE = 0;

		for(EdgeUser u:users){
			double dataSize = u.getDataSize();
			double rate = u.getDecision().getDataRate();

			if (rate <= 0 || dataSize <= 0) {
				totalQoE += 0;
				continue;
			}

			totalQoE += (0.775/Math.sqrt(dataSize))*Math.log(rate) + 1.268;
		}

		return totalQoE;
	}
	public double getQoE() {
		return QoE;
	}
	public void setQoE(double qoE) {
		QoE = qoE;
	}
}
