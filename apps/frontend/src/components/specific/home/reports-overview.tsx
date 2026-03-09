'use client';
import * as React from 'react';
import { PieChart, Pie, Cell, ResponsiveContainer } from 'recharts';
import {
  mockReports,
  processData,
} from '../../../app/(private)/home/mock-report';
import { Icon } from '@/components/ui/icon';
import { Calendar } from '@/components/ui/filterButton/filter-calendar';

export function ReportsOverview() {
  const data = processData(mockReports);
  const totalReports = mockReports.length;
  const [date, setDate] = React.useState('');

  return (
    <div className="flex flex-col gap-4 w-full h-fit">
      <div className="flex justify-between items-center w-full">
        <h2 className="text-white text-xl font-bold tracking-tight">
          Reports overview
        </h2>
        <div className="w-56">
          <Calendar value={date} onChange={(e) => setDate(e.target.value)} />
        </div>
      </div>

      <div className="flex flex-col gap-8 bg-[#202C3F] p-8 rounded-2xl w-full">
        <div className="w-full h-48 relative">
          <ResponsiveContainer width="100%" height="100%">
            <PieChart>
              <Pie
                data={data}
                dataKey="value"
                cx="50%"
                cy="100%"
                startAngle={180}
                endAngle={0}
                innerRadius={110}
                outerRadius={130}
                stroke="none"
                cornerRadius={4}
              >
                {data.map((entry, index) => (
                  <Cell key={`cell-${index}`} fill={entry.color} />
                ))}
              </Pie>
            </PieChart>
          </ResponsiveContainer>

          <div className="absolute bottom-0 left-0 w-full flex flex-col items-center">
            <span className="text-5xl font-bold text-white">
              {totalReports}
            </span>
            <span className="text-gray-300 text-sm mt-1">Reports</span>
          </div>
        </div>

        <div className="flex flex-col w-full mt-6">
          {data.map((item, index) => (
            <div
              key={item.name}
              className={`flex justify-between items-center py-4 ${
                index !== data.length - 1 ? 'border-b border-gray-600/50' : ''
              }`}
            >
              <div className="flex items-center gap-3">
                <div
                  className="w-2.5 h-2.5 rounded-full"
                  style={{ backgroundColor: item.color }}
                />
                <span className="text-gray-200 text-base">{item.name}</span>
              </div>

              <span className="text-white text-lg font-medium">
                {item.value}
              </span>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
