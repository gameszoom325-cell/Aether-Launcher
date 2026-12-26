import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { LauncherProvider } from './state/launcherStore';
import { App } from './App';
import './index.css';

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <LauncherProvider>
      <App />
    </LauncherProvider>
  </StrictMode>,
);
