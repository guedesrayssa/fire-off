'use client';
import * as React from 'react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, ResponsiveContainer } from 'recharts';

interface ResponseTimeChartProps {
  data: { time: string; value: number }[];
}

export function ResponseTimeChart({ data }: ResponseTimeChartProps) {
  const [date, setDate] = React.useState('');
  // Just show mock value for today
  const averageValue = "45 min";

  return (
    <div className="flex flex-col gap-4 w-full h-full">
      <div className="flex justify-between items-center w-full">
        <h2 className="text-white text-xl font-bold tracking-tight">
          Tempo médio de resposta
        </h2>
      </div>

      <div className="flex flex-col gap-6 bg-[#202C3F] p-8 rounded-2xl w-full h-full min-h-[300px] relative">
        <div className="flex items-center gap-2 mb-2">
          <div className="w-2.5 h-2.5 rounded-full bg-white opacity-80" />
          <span className="text-2xl font-bold text-white">{averageValue}</span>
        </div>

        <div className="w-full h-full flex-1">
          <ResponsiveContainer width="100%" height="100%">
            <LineChart data={data} margin={{ top: 10, right: 10, left: -20, bottom: 0 }}>
              <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#32445E" />
              <XAxis 
                dataKey="time" 
                axisLine={false}
                tickLine={false}
                tick={{ fill: '#9ca3af', fontSize: 12 }}
                dy={10}
              />
              <YAxis 
                axisLine={false}
                tickLine={false}
                tick={{ fill: '#9ca3af', fontSize: 12 }}
                dx={-10}
              />
              <Line 
                type="monotone" 
                dataKey="value" 
                stroke="#00D194" 
                strokeWidth={3} 
                dot={false}
                activeDot={{ r: 6, fill: '#00D194', stroke: '#fff', strokeWidth: 2 }} 
              />
            </LineChart>
          </ResponsiveContainer>
        </div>
        
        <div className="absolute bottom-6 right-8 text-xs font-semibold text-[#00D194]">
          VOLÁTIL
        </div>
      </div>
    </div>
  );
}
