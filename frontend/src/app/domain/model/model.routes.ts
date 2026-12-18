import { Routes } from '@angular/router';
import { ModelDetail, modelTitle } from './model-detail/model-detail';
import { Models } from './models-list/models';

export const MODEL_ROUTES: Routes = [
  {
    path: '',
    component: Models,
  },
  {
    path: ':modelId',
    component: ModelDetail,
    data: { title: modelTitle },
  },
];
