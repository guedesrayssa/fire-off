/**
 * Dados mockados de estatísticas do dashboard
 * Usado na página: /home
 */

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
}

/**
 * Estatísticas para os cards do dashboard
 */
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
  }
};

/**
 * Nome padrão do usuário (temporário)
 */
export const mockUserName = "Usuário";
