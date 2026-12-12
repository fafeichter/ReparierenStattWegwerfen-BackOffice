const backendHost = 'localhost';
const backendProxyPort = '4200';

export const environment = {
  production: false,
  oidcIssuerUrl: 'http://localhost:9000/realms/reparieren-statt-wegwerfen-backoffice',
  backendRestUrl: `http://${backendHost}:${backendProxyPort}`,
  backendWebSocketUrl: `ws://${backendHost}:${backendProxyPort}/ws`,
};
