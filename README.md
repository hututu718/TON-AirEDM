# TON-AirEDM
This repository contains the official Java implementation for the paper: "AirEDM: Mitigating DDoS Requests On the Fly in NOMA-assisted Edge Computing Systems"

The core source code is organized as follows:

```text
├── src/
│   ├── dataOp/
│   │   └── DataProcess.java       # Handles dataset loading (Melbourne CBD) and user/bot generation
│   ├── method/
│   │   ├── A_PD_AirEDM.java       # Primal-Dual algorithm implementation (Core logic)
│   │   └── R_PD_AirEDM.java       # Main simulation entry point and time-slot loop
│   └── model/
│       ├── ConstNum.java          # Hyperparameters and simulation parameters (Bandwidth, Power, etc.)
│       ├── EdgeServer.java        # Edge server model (Capacity, channels, used power)
│       ├── EdgeUser.java          # Edge user model (Task size, target rate, lifetime)
│       ├── Location.java          # Geographical coordinates and Haversine distance calculator
│       ├── NOMA.java              # NOMA channel gain and interference equations
│       ├── Decision.java          # Offloading decisions (Server, Channel, Power, Rate)
│       └── Result.java            # Metrics evaluation (Latency, QoE, Throughput)
└── README.md
