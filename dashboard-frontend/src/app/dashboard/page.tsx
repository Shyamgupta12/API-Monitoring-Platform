'use client';

import { useQuery } from '@tanstack/react-query';
import { statsApi } from '@/lib/api';
import { useRouter } from 'next/navigation';
import { useEffect } from 'react';
import { isAuthenticated, removeToken } from '@/lib/auth';
import DashboardWidgets from '@/components/DashboardWidgets';
import LogsExplorer from '@/components/LogsExplorer';
import AlertsViewer from '@/components/AlertsViewer';
import IssueResolution from '@/components/IssueResolution';

export default function DashboardPage() {
  const router = useRouter();

  useEffect(() => {
    if (!isAuthenticated()) {
      router.push('/login');
    }
  }, [router]);

  const { data: stats, isLoading, error: statsError } = useQuery({
    queryKey: ['dashboard-stats'],
    queryFn: () => statsApi.getDashboardStats(),
    refetchInterval: 30000, // Refresh every 30 seconds
    retry: 1,
  });

  const handleLogout = () => {
    removeToken();
    router.push('/login');
  };

  if (!isAuthenticated()) {
    return null;
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <nav className="bg-white shadow-sm border-b">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between h-16">
            <div className="flex items-center">
              <h1 className="text-xl font-bold text-gray-800">API Monitoring Dashboard</h1>
            </div>
            <div className="flex items-center space-x-4">
              <button
                onClick={handleLogout}
                className="px-4 py-2 text-sm font-medium text-gray-700 hover:text-gray-900"
              >
                Logout
              </button>
            </div>
          </div>
        </div>
      </nav>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {statsError && (
          <div className="mb-4 p-4 bg-red-100 border border-red-400 text-red-700 rounded">
            <p className="font-semibold">Error loading dashboard data</p>
            <p className="text-sm mt-1">
              {statsError instanceof Error ? statsError.message : 'Unable to connect to API. Make sure the collector service is running on http://localhost:8080'}
            </p>
            <p className="text-xs mt-2">Check browser console (F12) for more details.</p>
          </div>
        )}
        {isLoading ? (
          <div className="text-center py-12">
            <div className="inline-block animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
            <p className="mt-4 text-gray-600">Loading dashboard...</p>
          </div>
        ) : (
          <>
            <DashboardWidgets stats={stats} />
            <div className="mt-8 grid grid-cols-1 lg:grid-cols-2 gap-6">
              <AlertsViewer />
              <IssueResolution />
            </div>
            <div className="mt-8">
              <LogsExplorer />
            </div>
          </>
        )}
      </main>
    </div>
  );
}

