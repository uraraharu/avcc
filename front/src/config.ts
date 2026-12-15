/** Adresses lues dans public/config.js (window.__CONFIG__), avec des valeurs de développement par défaut. */
export interface ConfigFront {
  apiUrl: string
  keycloakUrl: string
  keycloakRealm: string
  keycloakClientId: string
}

declare global {
  interface Window {
    __CONFIG__?: Partial<ConfigFront>
  }
}

const DEFAUTS: ConfigFront = {
  apiUrl: 'http://localhost:8080',
  keycloakUrl: 'http://localhost:8180',
  keycloakRealm: 'acc',
  keycloakClientId: 'acc-front',
}

export const config: ConfigFront = { ...DEFAUTS, ...window.__CONFIG__ }
