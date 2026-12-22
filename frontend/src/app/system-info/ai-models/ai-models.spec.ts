import { TestBed } from '@angular/core/testing';
import { SystemInfoControllerService } from '@api/system';
import { fakeResource } from '../../../testing/fake-resource';
import { NAV_ITEM, textOf } from '../../../testing/card';
import { AiModels } from './ai-models';

describe('AiModels', () => {
  function render(systemInfo?: object) {
    TestBed.configureTestingModule({
      providers: [
        {
          provide: SystemInfoControllerService,
          useValue: { getSystemInfoResource: () => fakeResource(systemInfo) },
        },
      ],
    });

    const fixture = TestBed.createComponent(AiModels);
    fixture.componentRef.setInput('navItem', NAV_ITEM);
    fixture.detectChanges();

    return fixture;
  }

  it('shows the navigation item as card title', () => {
    const fixture = render();

    expect(fixture.nativeElement.querySelector('clr-card').id).toBe('card-id');
    expect(textOf(fixture)).toContain('Card Label');
  });

  it('does not break without system info', () => {
    expect(() => render(undefined)).not.toThrow();
  });

  it('shows both configured models', () => {
    const fixture = render({
      aiModels: {
        openAiModel: {
          model: 'gpt-5',
          reasoningEffort: 'low',
          temperature: 0.2,
          serviceTier: 'flex',
        },
        geminiModel: {
          model: 'gemini-3',
          thinkingLevel: 'high',
          temperature: 1,
          serviceTier: 'standard',
        },
      },
    });

    const text = textOf(fixture);
    expect(text).toContain('Model: gpt-5');
    expect(text).toContain('Reasoning Effort: low');
    expect(text).toContain('Service Tier: flex');
    expect(text).toContain('Model: gemini-3');
    expect(text).toContain('Thinking Level: high');
  });
});
