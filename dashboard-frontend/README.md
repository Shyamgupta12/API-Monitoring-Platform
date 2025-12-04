# Dashboard Frontend

Next.js dashboard for visualizing API monitoring data.

## Features

- JWT-based authentication
- Real-time dashboard with auto-refresh
- Logs explorer with filtering
- Alerts viewer
- Issue resolution panel
- Responsive design with TailwindCSS

## Pages

### Login (`/login`)
- JWT authentication
- Token stored in localStorage

### Dashboard (`/dashboard`)
- Overview widgets (slow APIs, broken APIs, rate limits, latency)
- Top 5 slowest endpoints
- Error rate visualization
- Active alerts
- Open incidents with resolution

### Logs Explorer
- Filter by service, endpoint, status code
- Pagination
- Real-time updates

## Getting Started

```bash
npm install
npm run dev
```

Visit `http://localhost:3000`

## Configuration

Create `.env.local`:

```
NEXT_PUBLIC_API_URL=http://localhost:8080
```

## Features

- **Auto-refresh**: Dashboard refreshes every 30 seconds
- **Optimistic Updates**: UI updates immediately on actions
- **Error Handling**: Graceful error messages
- **Responsive**: Works on mobile and desktop

## Technology Stack

- Next.js 14 (App Router)
- TypeScript
- TailwindCSS
- React Query (TanStack Query)
- Axios for API calls

