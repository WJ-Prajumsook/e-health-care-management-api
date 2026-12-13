/**
 * Single place where the SPA learns where its APIs live and how to
 * authenticate against them.
 *
 * Service base URLs come from the environment (CRA inlines `REACT_APP_*`
 * variables at build time) so a deployment never needs a code change:
 *
 *   REACT_APP_PATIENT_SERVICE_URL=http://localhost:8080
 *   REACT_APP_DOCTOR_SERVICE_URL=http://localhost:8080
 *   ...
 *
 * The access token is kept in localStorage under AUTH_TOKEN_KEY. A real
 * deployment would replace this with an OIDC authorization-code flow.
 */

import { DataManager, WebApiAdaptor } from '@syncfusion/ej2-data';

const DEFAULT_ORIGIN = 'http://localhost:8080';

export const AUTH_TOKEN_KEY = 'ehealthcare.authToken';

const serviceUrl = (envVar: string, fallback: string = DEFAULT_ORIGIN): string => {
  const configured = process.env[envVar];
  return (configured && configured.length > 0 ? configured : fallback).replace(/\/+$/, '');
};

const endpoint = (envVar: string, path: string, fallback?: string) =>
  `${serviceUrl(envVar, fallback)}/ehealthcare/v1/${path}`;

export const API = {
  patients: endpoint('REACT_APP_PATIENT_SERVICE_URL', 'patients'),
  medicalHistories: endpoint('REACT_APP_PATIENT_SERVICE_URL', 'medicshistory'),
  doctors: endpoint('REACT_APP_DOCTOR_SERVICE_URL', 'doctors'),
  specializations: endpoint('REACT_APP_DOCTOR_SERVICE_URL', 'specs'),
  appointments: endpoint('REACT_APP_APPOINTMENT_SERVICE_URL', 'appointments'),
  laboratories: endpoint('REACT_APP_LABORATORY_SERVICE_URL', 'labs'),
  labTypes: endpoint('REACT_APP_LABORATORY_SERVICE_URL', 'labtypes'),
  medications: endpoint('REACT_APP_MEDICATION_SERVICE_URL', 'medications'),
};

export const getToken = (): string | null => window.localStorage.getItem(AUTH_TOKEN_KEY);

export const setToken = (token: string): void => window.localStorage.setItem(AUTH_TOKEN_KEY, token);

export const clearToken = (): void => window.localStorage.removeItem(AUTH_TOKEN_KEY);

export const authHeaders = (): Record<string, string> => {
  const token = getToken();
  return token ? { Authorization: `Bearer ${token}` } : {};
};

/**
 * fetch() wrapper that attaches the bearer token and drops a stale token when
 * the API answers 401.
 */
export const apiFetch = async (url: string, init: RequestInit = {}): Promise<Response> => {
  const headers: Record<string, string> = { ...authHeaders() };
  if (init.body !== undefined) {
    headers['Content-Type'] = 'application/json';
  }

  const response = await fetch(url, {
    ...init,
    headers: { ...headers, ...((init.headers as Record<string, string>) ?? {}) },
  });

  if (response.status === 401) {
    clearToken();
  }

  return response;
};

/**
 * Syncfusion DataManager bound to one of the API endpoints, with the bearer
 * token attached. Its typings declare `headers?: Object[]` while the runtime
 * consumes a plain name -> value map, hence the cast.
 */
export const apiDataManager = (url: string): DataManager =>
  new DataManager({
    adaptor: new WebApiAdaptor(),
    url,
    headers: authHeaders() as unknown as Object[],
  });
