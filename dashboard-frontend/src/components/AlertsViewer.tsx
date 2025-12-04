'use client';

import { useQuery } from '@tanstack/react-query';
import { alertsApi, Alert } from '@/lib/api';
import { format } from 'date-fns';

export default function AlertsViewer() {
  const { data, isLoading, error } = useQuery({
    queryKey: ['alerts-unresolved'],
    queryFn: () => alertsApi.getUnresolvedAlerts({ page: 0, size: 10 }),
    refetchInterval: 30000,
    retry: 1,
  });

  const getAlertColor = (alertType: string) => {
    switch (alertType) {
      case 'HIGH_LATENCY':
        return 'bg-orange-100 text-orange-800 border-orange-300';
      case 'ERROR':
        return 'bg-red-100 text-red-800 border-red-300';
      case 'RATE_LIMIT':
        return 'bg-yellow-100 text-yellow-800 border-yellow-300';
      default:
        return 'bg-gray-100 text-gray-800 border-gray-300';
    }
  };

  const getSeverityBadge = (severity: string) => {
    const colors = {
      HIGH: 'bg-red-500',
      MEDIUM: 'bg-yellow-500',
      LOW: 'bg-blue-500',
    };
    return colors[severity as keyof typeof colors] || 'bg-gray-500';
  };

  return (
    <div className="bg-white rounded-lg shadow">
      <div className="p-6 border-b">
        <h2 className="text-2xl font-bold text-gray-800">Active Alerts</h2>
      </div>
      <div className="p-6">
        {error && (
          <div className="mb-4 p-3 bg-red-100 border border-red-400 text-red-700 rounded text-sm">
            Error loading alerts
          </div>
        )}
        {isLoading ? (
          <div className="text-center py-12">
            <div className="inline-block animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
          </div>
        ) : (
          <div className="space-y-4">
            {data?.content && data.content.length > 0 ? (
              data.content.map((alert: Alert) => (
                <div
                  key={alert.id}
                  className={`p-4 rounded-lg border ${getAlertColor(alert.alertType)}`}
                >
                  <div className="flex items-start justify-between">
                    <div className="flex-1">
                      <div className="flex items-center space-x-2 mb-2">
                        <span className={`w-3 h-3 rounded-full ${getSeverityBadge(alert.severity)}`}></span>
                        <span className="font-semibold">{alert.alertType.replace('_', ' ')}</span>
                        <span className="text-xs opacity-75">({alert.severity})</span>
                      </div>
                      <p className="text-sm font-medium">{alert.serviceName}</p>
                      <p className="text-sm opacity-75">{alert.endpoint}</p>
                      <p className="text-xs mt-2 opacity-60">
                        {format(new Date(alert.detectedAt), 'MMM dd, HH:mm:ss')}
                      </p>
                    </div>
                  </div>
                </div>
              ))
            ) : (
              <div className="text-center py-8 text-gray-500">
                No active alerts
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}

