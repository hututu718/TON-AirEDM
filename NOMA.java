package model;

import java.util.ArrayList;
import java.util.Random;

public class NOMA {

	public static double getPower(double dataRate, ArrayList<EdgeServer> servers, ArrayList<EdgeUser> users, EdgeUser user, int serverIndex, int channelIndex) {
		double power = 0;
		// Path distance
		double dist = Location.GetDist(servers.get(serverIndex).getLocation(), user.getLocation());
		// Channel gain
		double hRandom = user.getH2Random(); 
		double h2Pow = Math.pow(dist, ConstNum.pathLossAlphaNOMA);
		double h2 = hRandom * hRandom * ConstNum.frequencyDependceNOMA*h2Pow;
		// IntraCellInterference
		double interference = NOMA.getIntraCellInterference(servers.get(serverIndex), users, user.getUserId(), channelIndex);
		// InterCellInterference
		double I = NOMA.getInterCellInterference(servers, user, serverIndex,channelIndex);
		double powZhiShu = dataRate/ConstNum.bandwidth;
		// calculate power
		power = (Math.pow(2, powZhiShu) - 1) * (interference + I + ConstNum.nosieNOMA) / h2;
		return power;
	}
	
	public static double GetLog2(double x) {
		double log2 = 0;
		log2 = Math.log(x)/Math.log(2);
		return log2;
	}

	// Compute the actual user rate
	public static double getDataRate(ArrayList<EdgeServer> servers, ArrayList<EdgeUser> users, EdgeUser user, int serverIndex, int channelIndex) {
		double dataRate = 0;
		double dist = Location.GetDist(servers.get(serverIndex).getLocation(), user.getLocation());
		double hRandom = user.getH2Random();
		double h2 = hRandom * hRandom * ConstNum.frequencyDependceNOMA*Math.pow(dist, ConstNum.pathLossAlphaNOMA);

		double inteference = NOMA.getIntraCellInterference(servers.get(serverIndex), users, user.getUserId(), channelIndex);
		//System.out.print("IntraCellInterference:" + inteference);
		double I = NOMA.getInterCellInterference(servers, user, serverIndex,channelIndex);
		//System.out.print(" InterCellInterference:" + I);

		double power = user.getDecision().getPower();
		//System.out.print(" Power:" + power);

		double SNR = NOMA.GetLog2(1 + (h2*power)/(inteference + I + ConstNum.nosieNOMA));
		//System.out.println(" SNR:" + SNR);
		dataRate = ConstNum.bandwidth * SNR;

		if(dataRate > ConstNum.Rmax) {
			dataRate = ConstNum.Rmax;
		}
		
		return dataRate;
	}

	// Intra-cell interference
	public static double getIntraCellInterference(EdgeServer server, ArrayList<EdgeUser> users, int userIndex, int channelIndex) {
		double interference = 0;
		ArrayList<Integer> channelUserIds = server.getChannleUsers().get(channelIndex);

		ArrayList<EdgeUser> currentChannelUsers = new ArrayList<>();
		EdgeUser currentUser = null;

		for (int uid : channelUserIds) {
			EdgeUser u = users.stream().filter(user -> user.getUserId() == uid).findFirst().orElse(null);
			if (u != null) {
				currentChannelUsers.add(u);
				if (uid == userIndex) {
					currentUser = u;
				}
			}
		}

		if (currentUser == null) return 0;

		currentChannelUsers.sort((u1, u2) -> {
			double d1 = Location.GetDist(server.getLocation(), u1.getLocation());
			double h2_u1 = u1.getH2Random() * u1.getH2Random() * ConstNum.frequencyDependceNOMA * Math.pow(d1, ConstNum.pathLossAlphaNOMA);

			double d2 = Location.GetDist(server.getLocation(), u2.getLocation());
			double h2_u2 = u2.getH2Random() * u2.getH2Random() * ConstNum.frequencyDependceNOMA * Math.pow(d2, ConstNum.pathLossAlphaNOMA);

			return Double.compare(h2_u1, h2_u2);
		});

		double distance = Location.GetDist(server.getLocation(), currentUser.getLocation());
		double ChannelGain = currentUser.getH2Random() * currentUser.getH2Random() * ConstNum.frequencyDependceNOMA * Math.pow(distance, ConstNum.pathLossAlphaNOMA);
		// System.out.println(ChannelGain);

		boolean foundSelf = false;
		for (EdgeUser targetUser : currentChannelUsers) {
			if (targetUser.getUserId() == userIndex) {
				foundSelf = true;
				continue;
			}

			if (foundSelf) {
				interference += ChannelGain * targetUser.getDecision().getPower();
			}
		}

		return interference;
	}

	// InterCellInterference
	public static double getInterCellInterference(ArrayList<EdgeServer> servers, EdgeUser user, int serverIndex, int cID) {
		double I = 0;
		for(int i=0;i<user.getCoveredserver().size();i++) {
			if(serverIndex == user.getCoveredserver().get(i)) {
				continue;
			}

			double distance = Location.GetDist(servers.get(i).getLocation(), user.getLocation());
			double ChannelGain = user.getH2Random() * user.getH2Random() * ConstNum.frequencyDependceNOMA * Math.pow(distance, ConstNum.pathLossAlphaNOMA);
			// System.out.println(ChannelGain);

			I += ChannelGain * servers.get(user.getCoveredserver().get(i)).getChannelUsedPower()[cID];

		}
		return I;
	}

}
