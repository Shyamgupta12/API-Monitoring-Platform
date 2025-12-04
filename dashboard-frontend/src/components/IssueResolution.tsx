'use client';

import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { incidentsApi, Incident } from '@/lib/api';
import { format } from 'date-fns';

export default function IssueResolution() {
  const queryClient = useQueryClient();
  const [selectedIncident, setSelectedIncident] = useState<string | null>(null);

  const { data, isLoading, error } = useQuery({
    queryKey: ['incidents-open'],
    queryFn: () => incidentsApi.getIncidents({ status: 'OPEN', page: 0, size: 10 }),
    refetchInterval: 30000,
    retry: 1,
  });

  const resolveMutation = useMutation({
    mutationFn: (id: string) => incidentsApi.resolveIncident(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['incidents-open'] });
      queryClient.invalidateQueries({ queryKey: ['dashboard-stats'] });
      setSelectedIncident(null);
      alert('Incident resolved successfully!');
    },
    onError: (error: any) => {
      if (error.response?.status === 409) {
        alert('Incident was already resolved by another user. Refreshing...');
        queryClient.invalidateQueries({ queryKey: ['incidents-open'] });
      } else {
        alert('Failed to resolve incident. Please try again.');
      }
    },
  });

  const handleResolve = (incident: Incident) => {
    if (confirm(`Resolve ${incident.incidentType} incident for ${incident.endpoint}?`)) {
      resolveMutation.mutate(incident.id!);
    }
  };

  const getIncidentColor = (type: string) => {
    return type === 'SLOW' ? 'bg-orange-100 text-orange-800' : 'bg-red-100 text-red-800';
  };

  return (
    <div className="bg-white rounded-lg shadow">
      <div className="p-6 border-b">
        <h2 className="text-2xl font-bold text-gray-800">Open Incidents</h2>
      </div>
      <div className="p-6">
        {error && (
          <div className="mb-4 p-3 bg-red-100 border border-red-400 text-red-700 rounded text-sm">
            Error loading incidents
          </div>
        )}
        {isLoading ? (
          <div className="text-center py-12">
            <div className="inline-block animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
          </div>
        ) : (
          <div className="space-y-4">
            {data?.content && data.content.length > 0 ? (
              data.content.map((incident: Incident) => (
                <div
                  key={incident.id}
                  className={`p-4 rounded-lg border ${getIncidentColor(incident.incidentType)}`}
                >
                  <div className="flex items-start justify-between">
                    <div className="flex-1">
                      <div className="flex items-center space-x-2 mb-2">
                        <span className="font-semibold">{incident.incidentType}</span>
                        <span className="text-xs px-2 py-1 bg-white rounded">v{incident.version}</span>
                      </div>
                      <p className="text-sm font-medium">{incident.serviceName}</p>
                      <p className="text-sm opacity-75">{incident.endpoint}</p>
                      <p className="text-xs mt-2 opacity-60">
                        Detected: {format(new Date(incident.detectedAt), 'MMM dd, HH:mm:ss')}
                      </p>
                    </div>
                    <button
                      onClick={() => handleResolve(incident)}
                      disabled={resolveMutation.isPending}
                      className="ml-4 px-4 py-2 bg-green-600 text-white rounded-md hover:bg-green-700 disabled:opacity-50 disabled:cursor-not-allowed"
                    >
                      {resolveMutation.isPending ? 'Resolving...' : 'Resolve'}
                    </button>
                  </div>
                </div>
              ))
            ) : (
              <div className="text-center py-8 text-gray-500">
                No open incidents
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}

