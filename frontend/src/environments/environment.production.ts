const backendHost = 'office.fabian-feichter.at';
const backendPort = '8080';

export const environment = {
  production: true,
  oidcIssuerUrl: 'https://iam.fabian-feichter.at/realms/reparieren-statt-wegwerfen-backoffice',
  backendRestUrl: `https://${backendHost}:${backendPort}`,
  backendWebSocketUrl: `ws://${backendHost}:${backendPort}/ws`,
};
