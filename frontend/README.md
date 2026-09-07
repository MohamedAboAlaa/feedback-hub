# Feedback Hub Frontend

The Feedback Hub frontend is a Next.js App Router application that provides the browser experience for authentication, dashboards, projects, feedback, and user profiles. It consumes the Spring Boot REST API and intentionally keeps business rules in the backend.

## Stack

- Next.js 15
- React 19
- TypeScript
- Tailwind CSS 3
- Axios
- Lucide React icons
- Sonner notifications

## Main Pages

- `/login` — Sign in
- `/register` — Create an account
- `/dashboard` — User dashboard
- `/projects` — Active-project listing
- `/projects/new` — Create a project
- `/projects/[publicId]` — Project detail and feedback workflow
- `/projects/[publicId]/edit` — Edit an owned project
- `/my-projects` — Current user's projects
- `/my-feedback` — Current user's submitted feedback
- `/all-projects` — Administrator project listing
- `/feedbacks/[publicId]` — Feedback detail
- `/users/[publicId]` — Public user profile
- `/profile` — Current user profile

## Folder Structure

```text
src/
├── app/
│   ├── (auth)/             # Login and registration routes
│   ├── (dashboard)/        # Protected dashboard routes
│   ├── globals.css
│   ├── layout.tsx
│   └── page.tsx
├── components/
│   ├── feedback/
│   ├── layout/
│   ├── projects/
│   └── ui/
├── context/
│   └── auth-context.tsx    # Client-side session state
├── lib/
│   ├── axios.ts            # Axios instance and JWT interceptor
│   └── utils.ts
├── services/
│   └── api.ts              # Typed API client
└── types/
    └── index.ts            # API-aligned TypeScript types
```

## Local Development

Prerequisites:

- Node.js 18 or later
- npm

```bash
cd frontend/feedback-hub
npm install
npm run dev
```

Open <http://localhost:3000>.

Other commands:

```bash
npm run typecheck
npm run build
npm run start
```

## API Configuration

The Axios client reads the API URL from `NEXT_PUBLIC_API_URL` and otherwise defaults to:

```text
http://localhost:8080/api/v1
```

Create an untracked `.env.local` file for a custom API location:

```bash
NEXT_PUBLIC_API_URL=http://localhost:8080/api/v1
```

The client automatically reads the JWT from browser local storage and sends it as an `Authorization: Bearer <token>` header.

> The current Docker Compose file sets `NEXT_PUBLIC_API_BASE_URL`, but the frontend code reads `NEXT_PUBLIC_API_URL`. For a non-default deployment, update Compose to use `NEXT_PUBLIC_API_URL` and provide it at image build time, since `NEXT_PUBLIC_*` values are embedded by Next.js during the build.