const backendHost = 'localhost';
const backendPort = '8080';

export const environment = {
  production: false,
  oidcIssuerUrl: 'http://localhost:9000/realms/reparieren-statt-wegwerfen-backoffice',
  backendRestUrl: `http://${backendHost}:${backendPort}`,
  backendWebSocketUrl: `ws://${backendHost}:${backendPort}/ws`,
};
