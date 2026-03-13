export interface DashboardStatistics {
  unattendedOccurrences: {
    count: number;
    trend: { value: string; isPositive: boolean };
  };
  ongoingOccurrences: {
    count: number;
  };
  resourcesInUse: {
    count: number;
    percentage: string;
  };
  availableResources: {
    count: number;
  };
  reportsOverview: { name: string; value: number; color: string }[];
  responseTime: { time: string; value: number }[];
}

export const mockDashboardStatistics: DashboardStatistics = {
  unattendedOccurrences: {
    count: 13,
    trend: { value: "10.1%", isPositive: true }
  },
  ongoingOccurrences: {
    count: 9
  },
  resourcesInUse: {
    count: 22,
    percentage: "40%"
  },
  availableResources: {
    count: 64
  },
  reportsOverview: [
    { name: 'Telefonema', value: 126, color: '#00D194' },
    { name: 'Câmeras de vigilância', value: 79, color: '#00E8C6' },
    { name: 'Satélite', value: 181, color: '#008375' }
  ],
  responseTime: [
    { time: '06 AM', value: 10 },
    { time: '12 PM', value: 20 },
    { time: '18 PM', value: 15 },
    { time: '00 AM', value: 35 },
    { time: '06 AM', value: 20 },
    { time: '12 PM', value: 10 }
  ]
};

export const mockUserName = "Bruna Mayer";
