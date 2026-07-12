package method;

import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Random;

import dataOp.DataProcess;
import model.*;

public class R_PD_AirEDM {

	public static void main(String[] args) {
		// TODO Auto-generated method stub	
		largeScale();
	}
	
	public static void largeScale() {
		ArrayList<EdgeUser> users=new ArrayList<EdgeUser>();
		ArrayList<EdgeServer> servers=new ArrayList<EdgeServer>();

		//CBD
		String userpString = "melb_cbd_user.csv";
		String serverpString = "melb_cbd_station.csv";

		users = DataProcess.GetUsers(userpString);
		servers = DataProcess.GetServers(serverpString);
		
		Random rad = new Random();

		// select different experiments
		// Servers set
		setTest(servers, users, rad, 0,0);
		
		// Users set
		//setTest(servers, users, rad, 1, 0);

		// Capacities Set
		//setTest(servers, users, rad, 2, 0);
		
		//channel set
		//setTest(servers, users, rad, 3, 0);
		
		// attack server set
		//setTest(servers, users, rad, 4, 0);

		// attack volume set
		// setTest(servers, users, rad, 5, 0);
		
	}
	
	public static void setTest(ArrayList<EdgeServer> servers, ArrayList<EdgeUser> users, Random rad, int isSUCBC, int attackeType) {
		for(int i=0;i<6;i++) {
			int Users = 0;
			int Servers = 0;
			int Capacities = 0;
			int nAttack = 0;
			int nVolume = 0;

			if(isSUCBC == 0) { // server set
				Users = (int)(ConstNum.nLargeUsers);
				Servers = (int)(30 + 10 * i);
				Capacities = ConstNum.nLargeCapacity;
				ConstNum.nChannel = 5;
				nAttack=ConstNum.attackNum;
				nVolume=ConstNum.attackVolume;
				System.out.println("Server Set" + Servers);

			}else if(isSUCBC == 1) { // user set
				Users = (int) (100 + 100 * i);
				Servers = ConstNum.nLargeServers;
				Capacities = ConstNum.nLargeCapacity;
				ConstNum.nChannel = 5;
				nAttack=ConstNum.attackNum;
				nVolume=ConstNum.attackVolume;
				System.out.println("User Set" + Users);

			}else if(isSUCBC ==2) { // capacity set
				Users = (int)(ConstNum.nLargeUsers);
				Servers = ConstNum.nLargeServers;
				Capacities = (int) (8 + i);
				ConstNum.nChannel = 5;
				nAttack=ConstNum.attackNum;
				nVolume=ConstNum.attackVolume;
				System.out.println("Capacity Set" + Capacities);

			}else if(isSUCBC ==3) {	//	channel set
				Users = (int)(ConstNum.nLargeUsers);
				Servers = ConstNum.nLargeServers;
				Capacities = ConstNum.nLargeCapacity;
				ConstNum.nChannel = i + 3;
				nAttack=ConstNum.attackNum;
				nVolume=ConstNum.attackVolume;
				System.out.println("channel Set" + ConstNum.nChannel );

			}else if(isSUCBC ==4) {	//	attack server set
				Users = (int)(ConstNum.nLargeUsers);
				Servers = ConstNum.nLargeServers;
				Capacities = ConstNum.nLargeCapacity;
				ConstNum.nChannel = 5;
				nAttack = i + 1;
				nVolume = ConstNum.attackVolume;
				System.out.println("AttackNum Set" + nAttack );

			}else if(isSUCBC == 5){ //	attack volume set
				Users = (int)(ConstNum.nLargeUsers);
				Servers = ConstNum.nLargeServers;
				Capacities = ConstNum.nLargeCapacity;
				ConstNum.nChannel = 5;
				nAttack = ConstNum.attackNum;
				nVolume = 150+i*25;
				System.out.println("channel Set" + nVolume );
			}
			
			try {
				String EDMOnlineNUsersCSV = "src/data/Set1/AirEDM/S_" + Servers + "_U_" + Users + "_C_" + Capacities + "_Ch_" + ConstNum.nChannel + "_AN_" + nAttack + "_AV_" + nVolume + "_nAllocatedUser.csv";
				String EDMOnlineDataRateCSV = "src/data/Set1/AirEDM/S_" + Servers + "_U_" + Users + "_C_" + Capacities + "_Ch_" + ConstNum.nChannel + "_AN_" + nAttack + "_AV_" + nVolume + "_DataRate.csv";
				String EDMOnlineTimeCSV = "src/data/Set1/AirEDM/S_" + Servers + "_U_" + Users + "_C_" + Capacities + "_Ch_" + ConstNum.nChannel + "_AN_" + nAttack + "_AV_" + nVolume + "_Time.csv";
				String EDMOnlineCommunicationLatencyCSV = "src/data/Set1/AirEDM/S_" + Servers + "_U_" + Users + "_C_" + Capacities + "_Ch_" + ConstNum.nChannel + "_AN_" + nAttack + "_AV_" + nVolume + "_CommunicationLatency.csv";
				String EDMOnlineQoECSV = "src/data/Set1/AirEDM/S_" + Servers + "_U_" + Users + "_C_" + Capacities + "_Ch_" + ConstNum.nChannel + "_AN_" + nAttack + "_AV_" + nVolume + "_QoE.csv";

				FileWriter EDMOnlineNUserWriter = new FileWriter(EDMOnlineNUsersCSV);
				FileWriter EDMOnlineDataRateWriter = new FileWriter(EDMOnlineDataRateCSV);
			    FileWriter EDMOnlineTimeWriter = new FileWriter(EDMOnlineTimeCSV);
				FileWriter EDMOnlineCommunicationLatencyWriter = new FileWriter(EDMOnlineCommunicationLatencyCSV);
				FileWriter EDMOnlineQoEWriter = new FileWriter(EDMOnlineQoECSV);

				for(int k=0;k<ConstNum.nTimes;k++) {
					ArrayList<EdgeUser> subUsers = DataProcess.GetSubUsers(users, Users, rad);
					ArrayList<EdgeServer> subServers = DataProcess.GetSubSetServers(servers, Servers,isSUCBC, rad);
					DataProcess.SetServerCapacity(subServers, Capacities, rad);

					ArrayList<Integer> attackIndices = new ArrayList<>();
					ArrayList<EdgeServer> attackServers = DataProcess.GetAttackServers(nAttack,attackIndices,subServers,rad);
					Result EDMOnlineResult = new Result();

					// initialize channel price
					double [][] chi = new double[subServers.size()][ConstNum.nChannel];
					for(int ii=0;ii<subServers.size();ii++) {
						for(int jj=0;jj<ConstNum.nChannel;jj++) {
							chi[ii][jj] = 0;
						}
					}

					// Calculate Xi
					double Bmax = Double.NEGATIVE_INFINITY;
					for(int ii=0;ii<subServers.size();ii++) {
						for(int jj=0;jj<ConstNum.nChannel;jj++) {
							double B = ConstNum.Pmax / subServers.get(ii).getChannelPower()[jj];
							if(B > Bmax) {
								Bmax = B;
							}
						}
					}
					double epsilon = rad.nextDouble();
					double Xi = Bmax/epsilon;

					double nAllocatedUser = 0, dataRate = 0, timeConsumption = 0, communicationLatency = 0, userQoE = 0;

					for(int j=0;j<ConstNum.nTimeSlots;j++) {
						if(j!=0){subUsers.addAll(DataProcess.GetSubUsers(users, Users, rad));}

						ArrayList<EdgeUser> subAttackUsers = DataProcess.GetAttackUsers(attackServers, nVolume, attackeType, i, k, j, rad);
						subUsers.addAll(subAttackUsers);

						DataProcess.GetNeighbourServers(subServers, subUsers);

						// run PD-AirEDM
						EDMOnlineResult = A_PD_AirEDM.GetBest(subServers, subUsers,chi,Xi);

						// calculate result
						int allUsers = subUsers.size();
						int nAllocatedUsers = EDMOnlineResult.getnAlloUsers();
						nAllocatedUser += nAllocatedUsers;
						double avgRate =  (nAllocatedUsers != 0) ? EDMOnlineResult.getDataRate()/allUsers : 0;
						dataRate += avgRate;
						timeConsumption += EDMOnlineResult.getTimeConsumption();
						double comm = EDMOnlineResult.getTrasmissionLatency();
						communicationLatency += comm;
						double oneuserQoE = EDMOnlineResult.getQoE()/allUsers;
						userQoE += oneuserQoE;

						System.out.println("Slot:" + j + " Users:" + subUsers.size() + " Allocated:" + nAllocatedUsers + " Rate:" + avgRate + " Comm:" + comm  + " QoE:" + oneuserQoE + " Time:" + EDMOnlineResult.getTimeConsumption());
//						for(int ii=0;ii<subServers.size();ii++) {
//							System.out.print(" Server:" + ii );
//							for(int jj=0;jj<ConstNum.nChannel;jj++) {
//								System.out.print(" Channel:" + jj +" Price:" + chi[ii][jj]);
//							}
//							System.out.println();
//						}

						// release resources
						int nUsers = subUsers.size();
						for (int u = nUsers - 1; u >= 0; u--) {
							EdgeUser uu = subUsers.get(u);
							Decision dd = uu.getDecision();

							int s = dd.getServer();
							int c = dd.getChannel();
							if (s != -1 && c != -1) {
								uu.resetLifetime();
								EdgeServer ss = subServers.get(s);
								if (uu.getLifetime() == 0) {
									EdgeServer.removeUsedPower(ss, c, dd.getPower());
									EdgeServer.removeUsedCapacities(ss, uu);
									ss.removeChannelUser(c,uu.getUserId());
									subUsers.remove(u);

									chi[s][c] = (Math.exp(ss.getChannelUsedPower()[c] / ss.getChannelPower()[c])-1) / (subServers.size() * Xi);
								}
							}else {
								if (!uu.isProcessed()) {
									subUsers.remove(u);
								}
							}

						}
					}

					EDMOnlineNUserWriter.write(nAllocatedUser/ConstNum.nTimeSlots+"\r\n");
					EDMOnlineDataRateWriter.write(dataRate/ConstNum.nTimeSlots+"\r\n");
					EDMOnlineTimeWriter.write(timeConsumption/ConstNum.nTimeSlots+"\r\n");
					EDMOnlineCommunicationLatencyWriter.write(communicationLatency/ConstNum.nTimeSlots + "\r\n");
					EDMOnlineQoEWriter.write(userQoE/ConstNum.nTimeSlots + "\r\n");

					subServers.clear();
					subUsers.clear();
				}
				EDMOnlineNUserWriter.close();
				EDMOnlineDataRateWriter.close();
				EDMOnlineTimeWriter.close();
				EDMOnlineCommunicationLatencyWriter.close();
				EDMOnlineQoEWriter.close();
				
				
			}catch (Exception e) {
				// TODO: handle exception
				e.printStackTrace();
			}	
		}
	}

}
