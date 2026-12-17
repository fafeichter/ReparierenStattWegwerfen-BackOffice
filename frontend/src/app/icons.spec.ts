import { ClarityIcons } from '@clr/angular/icon';
import { registerAppIcons } from './icons';

describe('registerAppIcons', () => {
  beforeAll(() => registerAppIcons());

  it('registers the shapes used in the templates', () => {
    for (const shape of [
      'times',
      'exclamation-triangle',
      'pencil',
      'computer',
      'employee-group',
      'pod',
    ]) {
      expect(ClarityIcons.getIconShape(shape), shape).toBeDefined();
    }
  });

  it('does not load whole icon sets', () => {
    expect(ClarityIcons.getIconShape('bitcoin')).toBeUndefined();
  });
});
