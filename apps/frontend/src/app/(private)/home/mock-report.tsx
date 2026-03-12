export enum ReportSource {
  PHONE = 'Telefonema',
  CAMERA = 'Câmeras de vigilância',
  SATELLITE = 'Satélite',
  DRONE = 'Vigilância Aérea',
}

export interface FireReport {
  id: string;
  source: ReportSource;
}

export const mockReports: FireReport[] = [
  {
    id: '1',
    source: ReportSource.PHONE,
  },
  {
    id: '2',
    source: ReportSource.CAMERA,
  },
  {
    id: '3',
    source: ReportSource.SATELLITE,
  },
  {
    id: '4',
    source: ReportSource.DRONE,
  },
];

const COLORS: Record<string, string> = {
  [ReportSource.PHONE]: '#00D194',
  [ReportSource.CAMERA]: '#00E8C6',
  [ReportSource.SATELLITE]: '#008375',
  [ReportSource.DRONE]: '#008375',
  DEFAULT: '#A3A3A3',
};

export const processData = (reports: FireReport[]) => {
  const counts = reports.reduce(
    (acc, report) => {
      acc[report.source] = (acc[report.source] || 0) + 1;
      return acc;
    },
    {} as Record<string, number>,
  );

  return Object.entries(counts).map(([name, value]) => ({
    name,
    value,
    color: COLORS[name] || COLORS.DEFAULT,
  }));
};
