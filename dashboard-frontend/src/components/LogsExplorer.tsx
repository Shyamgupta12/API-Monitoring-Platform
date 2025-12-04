'use client';

import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { logsApi, ApiLog } from '@/lib/api';
import { format } from 'date-fns';

export default function LogsExplorer() {
  const [filters, setFilters] = useState({
    serviceName: '',
    endpoint: '',
    statusCode: '',
    page: 0,
    size: 20,
  });

  const { data, isLoading, error, refetch } = useQuery({
    queryKey: ['logs', filters],
    queryFn: () => logsApi.getLogs({
      serviceName: filters.serviceName || undefined,
      endpoint: filters.endpoint || undefined,
      statusCode: filters.statusCode ? parseInt(filters.statusCode) : undefined,
      page: filters.page,
      size: filters.size,
    }),
    retry: 1,
  });

  const getStatusColor = (statusCode: number) => {
    if (statusCode >= 500) return 'bg-red-100 text-red-800';
    if (statusCode >= 400) return 'bg-yellow-100 text-yellow-800';
    if (statusCode >= 300) return 'bg-blue-100 text-blue-800';
    return 'bg-green-100 text-green-800';
  };

  return (
    <div className="bg-white rounded-lg shadow">
      <div className="p-6 border-b">
        <h2 className="text-2xl font-bold text-gray-800">Logs Explorer</h2>
      </div>
      <div className="p-6">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6">
          <input
            type="text"
            placeholder="Service Name"
            value={filters.serviceName}
            onChange={(e) => setFilters({ ...filters, serviceName: e.target.value, page: 0 })}
            className="px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500"
          />
          <input
            type="text"
            placeholder="Endpoint"
            value={filters.endpoint}
            onChange={(e) => setFilters({ ...filters, endpoint: e.target.value, page: 0 })}
            className="px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500"
          />
          <input
            type="text"
            placeholder="Status Code"
            value={filters.statusCode}
            onChange={(e) => setFilters({ ...filters, statusCode: e.target.value, page: 0 })}
            className="px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500"
          />
          <button
            onClick={() => refetch()}
            className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700"
          >
            Refresh
          </button>
        </div>

        {error && (
          <div className="mb-4 p-4 bg-red-100 border border-red-400 text-red-700 rounded">
            <p className="font-semibold">Error loading logs</p>
            <p className="text-sm mt-1">
              {error instanceof Error ? error.message : 'Unable to fetch logs. Check if the collector service is running.'}
            </p>
          </div>
        )}
        {isLoading ? (
          <div className="text-center py-12">
            <div className="inline-block animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
            <p className="mt-2 text-gray-600">Loading logs...</p>
          </div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Timestamp
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Service
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Endpoint
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Method
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Status
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Latency
                    </th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                  {data?.content.map((log: ApiLog) => (
                    <tr key={log.id || log.requestId} className="hover:bg-gray-50">
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {format(new Date(log.timestamp), 'MMM dd, HH:mm:ss')}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                        {log.serviceName}
                      </td>
                      <td className="px-6 py-4 text-sm text-gray-500">
                        {log.endpoint}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        <span className="px-2 py-1 bg-gray-100 rounded">{log.method}</span>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <span className={`px-2 py-1 rounded text-xs font-medium ${getStatusColor(log.statusCode)}`}>
                          {log.statusCode}
                        </span>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {log.latency > 500 ? (
                          <span className="text-orange-600 font-semibold">{log.latency}ms</span>
                        ) : (
                          <span>{log.latency}ms</span>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <div className="mt-4 flex items-center justify-between">
              <p className="text-sm text-gray-600">
                Showing {data?.content.length || 0} of {data?.totalElements || 0} logs
              </p>
              <div className="flex space-x-2">
                <button
                  onClick={() => setFilters({ ...filters, page: Math.max(0, filters.page - 1) })}
                  disabled={filters.page === 0}
                  className="px-4 py-2 border border-gray-300 rounded-md disabled:opacity-50"
                >
                  Previous
                </button>
                <button
                  onClick={() => setFilters({ ...filters, page: filters.page + 1 })}
                  disabled={!data || data.content.length < filters.size}
                  className="px-4 py-2 border border-gray-300 rounded-md disabled:opacity-50"
                >
                  Next
                </button>
              </div>
            </div>
          </>
        )}
      </div>
    </div>
  );
}

