const backendHost = 'office.fabian-feichter.at';

export const environment = {
  production: true,
  oidcIssuerUrl: 'https://iam.fabian-feichter.at/realms/reparieren-statt-wegwerfen-backoffice',
  backendRestUrl: `https://${backendHost}`,
  backendWebSocketUrl: `wss://${backendHost}/ws`,
};
