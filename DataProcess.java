package dataOp;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

import model.*;


public class DataProcess {
	// Read all users from the file
	public static ArrayList<EdgeUser> GetUsers(String filep){
		ArrayList<EdgeUser> users = new ArrayList<>();
		Random rad = new Random();
		
		System.out.println(filep);
		
		File file = new File(Thread.currentThread().getContextClassLoader().getResource(filep).getFile());
		
		try{
			BufferedReader reader = new BufferedReader(new FileReader(file));
			reader.readLine();
			String line = null;
			int i=0;
			while ((line = reader.readLine())!= null) {
				users.add(new EdgeUser());
				
				String item[]=line.split(",");

				double[] loc=new double[2];
				loc[0]=Double.parseDouble(item[0]);
				loc[1]=Double.parseDouble(item[1]);
				users.get(i).setLocation(new Location(loc));

				// Target Rate Generation (Log-Normal Distribution)
				double rate = Math.exp(rad.nextGaussian() * 0.8 + 3);
				rate = Math.min(50, Math.max(1, rate));
				users.get(i).setTargetRate(rate);

				// Requirement Allocation (Gaussian Distribution)
				double [] QoS = new double[ConstNum.dResource];
				for(int j=0;j<QoS.length;j++) {
					QoS[j] = ConstNum.U_mean + ConstNum.U_stdDev * rad.nextGaussian();
					if(QoS[j] < 0.1) {
						QoS[j] = 0.1;
					}
				}
				users.get(i).setResource(QoS);
				users.get(i).setDataSize((ConstNum.minTaskSize + ConstNum.maxTaskSize)/2 + rad.nextGaussian() * 0.75);

				// Task Lifetime (Discretized Exponential Distribution)
				double lambda = 0.5;
				int lifetime = 1 + (int)(-Math.log(1 - rad.nextDouble()) / lambda);
				lifetime = Math.min(6, lifetime);
				users.get(i).setLifetime(lifetime);

				// Channel Coefficient (Rayleigh Distribution)
				double h2Random = Math.sqrt(-2 * Math.log(rad.nextDouble())); // 瑞利分布
				users.get(i).setH2Random(h2Random);

				users.get(i).setUserId(i);
				i++;
			  }
			  reader.close();
			} catch (Exception e) {
		      e.printStackTrace(); 
		    }
		return users;
	}

	// Read all servers from the file
	public static ArrayList<EdgeServer> GetServers(String filep){
		ArrayList<EdgeServer> servers = new ArrayList<>();
		Random rad = new Random();

		File file = new File(Thread.currentThread().getContextClassLoader().getResource(filep).getFile());
		
		try{
			BufferedReader reader = new BufferedReader(new FileReader(file));
			reader.readLine();
			String line = null;
			int i=0;
			while ((line = reader.readLine())!= null) {
				servers.add(new EdgeServer());
				
				String item[]=line.split(",");

				double[] loc=new double[2];
				loc[0]=Double.parseDouble(item[0]);
				loc[1]=Double.parseDouble(item[1]);
				servers.get(i).setLocation(new Location(loc));
				double radius = Double.parseDouble(item[2]);
				servers.get(i).setRadius(radius);
				
				//channel power
				double[] power = new double[ConstNum.nChannel];
				for(int j=0;j<ConstNum.nChannel;j++) {
					power[j] = ConstNum.power;
				}
				servers.get(i).setChannelPower(power);
				
				//channel user
				for(int j=0;j<ConstNum.nChannel;j++) {
					servers.get(i).getChannleUsers().add(new ArrayList<Integer>());
				}

				i++;
			  }
			  reader.close();
			} catch (Exception e) {
		      e.printStackTrace();
		    }
		
		return servers;
	}

	// Select a subset of users
	public static ArrayList<EdgeUser> GetSubUsers(ArrayList<EdgeUser>users,int userNum,Random rad) {
		ArrayList<Integer> indices = new ArrayList<>();
		for (int i = 0; i < users.size(); i++) {
			indices.add(i);
		}
		java.util.Collections.shuffle(indices, rad);

		ArrayList<EdgeUser> subUsers = new ArrayList<>();
		for (int i = 0; i < userNum; i++) {
			subUsers.add(new EdgeUser(users.get(indices.get(i)), rad));
		}
		return subUsers;
	}

	// Select a subset of servers
	public static ArrayList<EdgeServer> GetSubSetServers(ArrayList<EdgeServer> servers,int serversNum,int exp,Random rad){

		ArrayList<Integer> indices = new ArrayList<>();
		for (int i = 0; i < servers.size(); i++) {
			indices.add(i);
		}
		java.util.Collections.shuffle(indices, rad);

		ArrayList<EdgeServer> subServers = new ArrayList<>();
		if(exp==3) {
			for (int i = 0; i < serversNum; i++) {
				EdgeServer newS = new EdgeServer(servers.get(indices.get(i)));
				//calculate channel power
				double[] power = new double[ConstNum.nChannel];
				for (int j = 0; j < ConstNum.nChannel; j++) {
					power[j] = ConstNum.power;
				}
				newS.setChannelPower(power);
				subServers.add(newS);
			}
		}else{
			for (int i = 0; i < serversNum; i++) {
				subServers.add(new EdgeServer(servers.get(indices.get(i))));
			}
		}
		return subServers;
	}

	// set capacities of servers
	public static void SetServerCapacity(ArrayList<EdgeServer> servers,int mean,Random rad) {
		for(int i=0;i<servers.size();i++) {
			double[] capacity = new double[ConstNum.dResource];
			for(int j=0;j<ConstNum.dResource;j++) {
				while(true) {
					capacity[j] = rad.nextGaussian()+mean;
					if(capacity[j]>0) {
						break;
					}
				}
				 
			}
			servers.get(i).setCapacity(capacity);

		}
		
	}

	// Construct the topological network
	public static void GetNeighbourServers(ArrayList<EdgeServer> servers,ArrayList<EdgeUser>users) {
		for(int i=0;i<users.size();i++) {
			users.get(i).getCoveredserver().clear();
			for(int j=0;j<servers.size();j++) {
				if(Location.GetDist(users.get(i).getLocation(), servers.get(j).getLocation()) <= servers.get(j).getRadius()) {
					users.get(i).getCoveredserver().add(new Integer(j));
				}
			}
		}
	}

	// Select the set of attacked servers
	public static ArrayList<EdgeServer> GetAttackServers(int nAttack, ArrayList<Integer> selectedIndices, ArrayList<EdgeServer> subServers, Random rad){
		ArrayList<EdgeServer> selectedServers = new ArrayList<>();

		for(int ind=0; ind<nAttack; ind++) {
			int index = 0;
			while(true) {
				index = rad.nextInt(subServers.size());
				boolean alreadySelected = false;

				for(int j=0; j<selectedIndices.size(); j++) {
					if(index == selectedIndices.get(j)) {
						alreadySelected = true;
						break;
					}
				}

				if(!alreadySelected) {
					break;
				}
			}
			selectedIndices.add(index);
			selectedServers.add(new EdgeServer(subServers.get(index)));
		}

		return selectedServers;
	}

	// Generate attack traffic(users)
	public static ArrayList<EdgeUser> GetAttackUsers(ArrayList<EdgeServer> selectedServers, int usersPerServer, int attackType, int i, int k, int j, Random rad) {
		ArrayList<EdgeUser> allUsers = new ArrayList<>();

		for (int s = 0; s < selectedServers.size(); s++) {
			if (attackType == 0) { // Volume-based
				// A single request is very small, but the concurrency is extremely high
				EdgeServer server = selectedServers.get(s);

				for (int u = 0; u < usersPerServer; u++) {
					EdgeUser bot = new EdgeUser();

					// generate locations
					// Malicious bots intentionally position themselves or are located at the cell
					// edge (e.g., 70% to 100% of the radius) to exploit low SNR vulnerabilities.
					double[] loc = new double[2];
					double angle = rad.nextDouble() * 2 * Math.PI;
					double minEdgeRadius = server.getRadius() * 0.7;
					double r = minEdgeRadius + (server.getRadius() - minEdgeRadius) * rad.nextDouble();
					loc[0] = server.getLocation().getLat() + r * Math.cos(angle);
					loc[1] = server.getLocation().getLng() + r * Math.sin(angle);
					bot.setLocation(new Location(loc));

					// Generate resource requirements (Minimal Computational Footprint)
					double[] QoS = new double[ConstNum.dResource];
					for (int a = 0; a < QoS.length; a++) {
						QoS[a] = ConstNum.U_minResourse;
					}
					bot.setResource(QoS);

					// Channel Coefficient (Rayleigh Fading)
					// Note: Because bots are at the cell edge, their large-scale path loss (calculated
					// later via distance) will naturally severely degrade this channel gain.
					bot.setH2Random(Math.sqrt(-2 * Math.log(rad.nextDouble())));

					// Minimal baseline transmission rate per packet
					bot.setTargetRate(1.0);

					// Initialize other system attributes
					bot.setLifetime(1);
					bot.setDataSize(ConstNum.minTaskSize);
					bot.setDecision(new Decision(-1,-1));
					int id = (i << 25) | (k << 18) | (j << 10) | u;
					bot.setUserId(id);

					allUsers.add(bot);
				}

			}
			else if (attackType == 1) { // Computation Intensive
				EdgeServer server = selectedServers.get(s);
				for (int u = 0; u < ConstNum.nLargeUsers / 20; u++) {
					EdgeUser bot = new EdgeUser();

					// Distributed within 0% to 70% of the radius to guarantee a stable uplink channel
					double[] loc = new double[2];
					double angle = rad.nextDouble() * 2 * Math.PI;
					double r = server.getRadius() * 0.7 * Math.sqrt(rad.nextDouble());
					loc[0] = server.getLocation().getLat() + r * Math.cos(angle);
					loc[1] = server.getLocation().getLng() + r * Math.sin(angle);
					bot.setLocation(new Location(loc));

					double[] QoS = {10 * ConstNum.U_mean, ConstNum.U_mean, ConstNum.U_mean};
					bot.setResource(QoS);

					bot.setH2Random(Math.sqrt(-2 * Math.log(rad.nextDouble())));

					bot.setTargetRate(12.0);

					double lambdaHeavy = 0.22;
					int lifetime = 1 + (int)(-Math.log(1 - rad.nextDouble()) / lambdaHeavy);
					lifetime = Math.min(10, lifetime); // Higher cap to allow longer resource monopoly
					bot.setLifetime(lifetime);

					bot.setDataSize(ConstNum.maxTaskSize);

					bot.setDecision(new Decision(-1,-1));
					int id = (i << 25) | (k << 18) | (j << 10) | u;
					bot.setUserId(id);

					allUsers.add(bot);
				}

			}
			else if (attackType == 2) { // Slowloris
				// Requests are very lightweight, but have an extremely long lifetime
				EdgeServer server = selectedServers.get(s);
				for (int u = 0; u < ConstNum.nLargeUsers / 5; u++) {
					EdgeUser bot = new EdgeUser();

					// Slowloris is independent of physical distance since it relies on protocol
					// timeouts rather than signal strength. Standard uniform distribution is perfect.
					double[] loc = new double[2];
					double angle = rad.nextDouble() * 2 * Math.PI;
					double r = server.getRadius() * Math.sqrt(rad.nextDouble());
					loc[0] = server.getLocation().getLat() + r * Math.cos(angle);
					loc[1] = server.getLocation().getLng() + r * Math.sin(angle);
					bot.setLocation(new Location(loc));

					double[] QoS = {ConstNum.U_mean / 10, 5 * ConstNum.U_mean, ConstNum.U_mean / 10};
					bot.setResource(QoS);

					bot.setH2Random(Math.sqrt(-2 * Math.log(rad.nextDouble())));

					double expectedMean = ConstNum.nTimeSlots * 0.4; // e.g., if total is 20, mean is 8
					double lambdaSlow = 1.0 / expectedMean;

					// Clamped at half of the total simulation timeline to avoid infinite blocks
					int lifetime = 1 + (int)(-Math.log(1 - rad.nextDouble()) / lambdaSlow);
					//lifetime = Math.min(ConstNum.nTimeSlots / 2, lifetime);
					bot.setLifetime(lifetime);

					bot.setDataSize(ConstNum.minTaskSize);

					bot.setDecision(new Decision(-1,-1));
					int id = (i << 25) | (k << 18) | (j << 10) | u;
					bot.setUserId(id);

					allUsers.add(bot);
				}
			}
		}

		return allUsers;
	}
}
