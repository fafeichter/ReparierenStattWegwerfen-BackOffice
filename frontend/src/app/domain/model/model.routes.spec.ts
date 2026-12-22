import { ModelDetail } from './model-detail/model-detail';
import { Models } from './models-list/models';
import { MODEL_ROUTES } from './model.routes';

describe('MODEL_ROUTES', () => {
  it('lists the models at the root', () => {
    expect(MODEL_ROUTES.find((route) => route.path === '')?.component).toBe(Models);
  });

  it('shows the detail page of a model with a title', () => {
    const route = MODEL_ROUTES.find((entry) => entry.path === ':modelId');

    expect(route?.component).toBe(ModelDetail);
    expect(typeof route?.data?.['title']).toBe('function');
  });
});
