package method;

import java.util.ArrayList;
import java.util.Random;

import model.*;

public class A_PD_AirEDM {
	public static Result GetBest(ArrayList<EdgeServer> servers,ArrayList<EdgeUser> users,double [][] chi,double Xi) {

		Result result = new Result();
		Random rad = new Random();
		double timeStart = System.nanoTime();

		// Preparation
		int [][][] a = new int[users.size()][servers.size()][ConstNum.nChannel];
		for(int i=0;i<users.size();i++) {
			for(int j=0;j<servers.size();j++) {
				for(int k=0;k<ConstNum.nChannel;k++) {
					a[i][j][k] = 0;
				}
			}
		}

		double[] phi = new double[users.size()];
		for(int i=0;i<users.size();i++) {
			phi[i] = 0;
		}

		//for each arrival end-user
		for(int i=0;i<users.size();i++) {
			EdgeUser u = users.get(i);
			if(u.isProcessed()&&u.getLifetime()!=0){
				continue; }

			double bestV = Double.POSITIVE_INFINITY ;
			double remainingPower =0;

			// Tier 1: Select server
			int bestServerID = -1;
			int bestChannelID = -1;
			double maxRemainingCapacity = -1.0;

			for(int j=0;j<servers.size();j++) {
				EdgeServer s = servers.get(j);
				if (EdgeServer.remainingCapacitiesCheck(s, u)) {
					double totalRemainingRatio = 0;
					for (int r = 0; r < ConstNum.dResource; r++) {
						totalRemainingRatio += (s.getCapacity()[r] - s.getUsedCapacity()[r]) / s.getCapacity()[r];
					}
					double avgRemaining = totalRemainingRatio / ConstNum.dResource;

					if (avgRemaining > maxRemainingCapacity) {
						maxRemainingCapacity = avgRemaining;
						bestServerID = j;
					}
				}
			}

			// Tier 2: Select channel
			if (bestServerID != -1) {
				for (int k = 0; k < ConstNum.nChannel; k++) {
					remainingPower = servers.get(bestServerID).getRemainingPower(k);
					if (remainingPower > ConstNum.Pmin) {
						if (chi[bestServerID][k] < bestV) {
							bestV = chi[bestServerID][k];
							bestChannelID = k;
						}
					}
				}

			}

			// simply the NOMA calculation (power alloacation)
			double alloPower = 0;
			if(bestServerID!=-1 && bestChannelID!=-1){
				 alloPower = servers.get(bestServerID).getRemainingPower(bestChannelID);
				if(alloPower>ConstNum.Pmax){
					alloPower = ConstNum.Pmax;
				}
			}

			if(alloPower!=0 && bestV < 1 + ConstNum.penalty * ConstNum.Pmax / alloPower) {
				a[i][bestServerID][bestChannelID] = 1;
				u.getDecision().setServer(bestServerID);
				u.getDecision().setChannel(bestChannelID);
				u.getDecision().setPower(alloPower);

				// update the used resources
				EdgeServer.addUsedCapacities(servers.get(bestServerID), users.get(i));
				// update the used power
				EdgeServer.addUsedPower(servers.get(bestServerID), bestChannelID, alloPower);
				// add channel user
				servers.get(bestServerID).getChannleUsers().get(bestChannelID).add(u.getUserId());
				// update state
				users.get(i).setProcessed(true);

				phi[i] = alloPower * ( 1 - bestV);
				chi[bestServerID][bestChannelID] = chi[bestServerID][bestChannelID] * (1 + alloPower/ servers.get(bestServerID).getChannelPower()[bestChannelID]) + alloPower/(servers.size() * Xi * servers.get(bestServerID).getChannelPower()[bestChannelID]);

			}else {
				phi[i] = -ConstNum.Pmax * ConstNum.penalty;
				u.getDecision().setServer(-1);
				u.getDecision().setChannel(-1);
				u.getDecision().setPower(0);
				u.getDecision().setDataRate(0);
			}
		}

		for(int i=0; i<users.size(); i++) {
			if(users.get(i).isProcessed()) {
				Decision d = users.get(i).getDecision();
				int sID = d.getServer();
				int cID = d.getChannel();

				if(sID != -1 && cID != -1) {
					double newRate = NOMA.getDataRate(servers, users, users.get(i), sID, cID);
					d.setDataRate(newRate);
				}
			}
		}

		//the number of allocated users
		int totalUsersPhase1 = Result.getNumofAlloUsers(users);
		result.setnAlloUsers(totalUsersPhase1);
				
		//overall data rate
		double overallDataRate1 = Result.getOverallDataRate(users);
		result.setDataRate(overallDataRate1);

		//overall TrasmissionLatency
		double overallTranssionLatency = Result.calTrasmissionLatency(users,0,overallDataRate1);
		result.setTrasmissionLatency(overallTranssionLatency);

		//QoE
		double overallQoE = Result.calQoE(users);
		result.setQoE(overallQoE);
		
		//the time consumption
		double timeEnd = System.nanoTime();
		result.setTimeConsumption((timeEnd - timeStart) / 1000000.0);
		
		return result;
	}
}
