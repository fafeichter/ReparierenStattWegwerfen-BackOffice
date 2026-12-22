import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Scrollspy } from './scrollspy';

describe('Scrollspy', () => {
  const items = [
    { id: 'first', label: 'First', icon: 'home' },
    { id: 'second', label: 'Second', icon: 'host' },
  ];

  function render() {
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    const fixture = TestBed.createComponent(Scrollspy);
    fixture.componentRef.setInput('items', items);
    fixture.detectChanges();

    return fixture;
  }

  afterEach(() => {
    document.body.innerHTML = '';
  });

  it('links to every section', () => {
    const fixture = render();

    const links = Array.from<HTMLAnchorElement>(fixture.nativeElement.querySelectorAll('a'));
    expect(links.map((link) => link.textContent.trim())).toEqual(['First', 'Second']);
    expect(links.map((link) => link.getAttribute('href'))).toEqual(['/#first', '/#second']);
  });

  it('scrolls smoothly to the section', () => {
    const section = document.createElement('div');
    section.id = 'first';
    section.scrollIntoView = vi.fn();
    document.body.appendChild(section);

    render().componentInstance.scrollToSection('first');

    expect(section.scrollIntoView).toHaveBeenCalledWith({ behavior: 'smooth' });
  });

  it('ignores sections that do not exist', () => {
    expect(() => render().componentInstance.scrollToSection('missing')).not.toThrow();
  });
});
