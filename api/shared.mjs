import { createAssistantHandler } from '../backend/server.mjs';

// Each Vercel function instance gets its own handler and in-memory counters.
export const handler = createAssistantHandler();
