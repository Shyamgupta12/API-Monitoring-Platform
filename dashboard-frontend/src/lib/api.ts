import axios from 'axios';

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080';

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add token to requests
apiClient.interceptors.request.use((config) => {
  if (typeof window !== 'undefined') {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
  }
  return config;
});

// Add error handling
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response) {
      // Server responded with error
      console.error('API Error:', error.response.status, error.response.data);
    } else if (error.request) {
      // Request made but no response
      console.error('Network Error:', error.message);
    } else {
      // Something else happened
      console.error('Error:', error.message);
    }
    return Promise.reject(error);
  }
);

export interface ApiLog {
  id?: string;
  serviceName: string;
  endpoint: string;
  method: string;
  requestSize: number;
  responseSize: number;
  statusCode: number;
  timestamp: string;
  latency: number;
  requestId: string;
}

export interface Alert {
  id?: string;
  serviceName: string;
  endpoint: string;
  alertType: string;
  severity: string;
  detectedAt: string;
  resolvedAt?: string;
  metadata: Record<string, any>;
}

export interface Incident {
  id?: string;
  serviceName: string;
  endpoint: string;
  incidentType: string;
  detectedAt: string;
  resolvedAt?: string;
  resolvedBy?: string;
  status: string;
  version: number;
}

export interface DashboardStats {
  slowApiCount: number;
  brokenApiCount: number;
  rateLimitViolations: number;
  averageLatency: number;
  topSlowestEndpoints: Array<{
    endpoint: string;
    serviceName: string;
    averageLatency: number;
    maxLatency: number;
  }>;
  errorRate: number;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  username: string;
  roles: string[];
}

export const authApi = {
  login: async (credentials: LoginRequest): Promise<LoginResponse> => {
    const response = await apiClient.post<LoginResponse>('/api/auth/login', credentials);
    return response.data;
  },
};

export const logsApi = {
  getLogs: async (params?: {
    serviceName?: string;
    endpoint?: string;
    startTime?: string;
    endTime?: string;
    statusCode?: number;
    page?: number;
    size?: number;
  }) => {
    const response = await apiClient.get<{
      content: ApiLog[];
      totalElements: number;
      totalPages: number;
      number: number;
      size: number;
    }>('/api/logs', { params });
    return response.data;
  },
  getSlowApis: async (params?: {
    startTime?: string;
    endTime?: string;
    page?: number;
    size?: number;
  }) => {
    const response = await apiClient.get<{
      content: ApiLog[];
      totalElements: number;
      totalPages: number;
    }>('/api/logs/slow', { params });
    return response.data;
  },
  getBrokenApis: async (params?: {
    startTime?: string;
    endTime?: string;
    page?: number;
    size?: number;
  }) => {
    const response = await apiClient.get<{
      content: ApiLog[];
      totalElements: number;
      totalPages: number;
    }>('/api/logs/broken', { params });
    return response.data;
  },
};

export const alertsApi = {
  getAlerts: async (params?: {
    alertType?: string;
    startTime?: string;
    endTime?: string;
    page?: number;
    size?: number;
  }) => {
    const response = await apiClient.get<{
      content: Alert[];
      totalElements: number;
      totalPages: number;
    }>('/api/alerts', { params });
    return response.data;
  },
  getUnresolvedAlerts: async (params?: { page?: number; size?: number }) => {
    const response = await apiClient.get<{
      content: Alert[];
      totalElements: number;
      totalPages: number;
    }>('/api/alerts/unresolved', { params });
    return response.data;
  },
};

export const incidentsApi = {
  getIncidents: async (params?: {
    serviceName?: string;
    status?: string;
    page?: number;
    size?: number;
  }) => {
    const response = await apiClient.get<{
      content: Incident[];
      totalElements: number;
      totalPages: number;
    }>('/api/incidents', { params });
    return response.data;
  },
  resolveIncident: async (id: string): Promise<Incident> => {
    const response = await apiClient.post<Incident>(`/api/incidents/${id}/resolve`);
    return response.data;
  },
  getResolutionHistory: async (id: string) => {
    const response = await apiClient.get<Array<{
      id?: string;
      incidentId: string;
      resolvedBy: string;
      resolvedAt: string;
      previousStatus: string;
      newStatus: string;
    }>>(`/api/incidents/${id}/history`);
    return response.data;
  },
};

export const statsApi = {
  getDashboardStats: async (serviceName?: string): Promise<DashboardStats> => {
    const response = await apiClient.get<DashboardStats>('/api/stats/dashboard', {
      params: serviceName ? { serviceName } : {},
    });
    return response.data;
  },
};

export default apiClient;

