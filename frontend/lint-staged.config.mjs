/** @type {import('lint-staged').Configuration} */
export default {
  'src/**/*.ts': ['eslint --fix', 'prettier --write'],
  'src/**/*.html': 'eslint --fix',
};