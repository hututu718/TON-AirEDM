package model;

public class ConstNum {
	public static int attackNum = 2; // 1, 2, 3, 4, 5, 6
	public static int attackVolume = 200;	// 150, 175, 200, 225, 250, 275
	public static int nLargeServers = 50; // 30, 40, 50, 60, 70, 80
	public static int nLargeUsers = 300; // 100, 200, 300, 400, 500, 600
	public static int nLargeCapacity = 10; // 8, 9, 10, 11, 12, 13
	public static int nChannel = 5; // 3, 4, 5, 6, 7, 8
	public static int dResource = 3;
	public static int nTimes = 100;
	public static double bandwidth = 400;// MHz
	public static double penalty = 0;
	public static final double EARTH_RADIUS = 6378137;
	public static double pathLossAlphaNOMA = -2;
	public static double frequencyDependceNOMA = 1e-5;
	public static double nosieNOMA = 1e-14; // -100dBm = 10^-14 watts
	public static int power = 40;
	public static double Pstatic = 2;
	public static double Rmax = 100;
	public static double Pmin = 0.5;
	public static double Pmax = 2;
	public static double U_mean = 1.0;
	public static double U_stdDev = 0.3;
	public static double U_minResourse = 0.1;
	public static int nTimeSlots = 300;
	public static double maxTaskSize = 5;
	public static double minTaskSize = 0.5;
	public static double MAX_TIMEOUT_LIMIT = 5;
}
