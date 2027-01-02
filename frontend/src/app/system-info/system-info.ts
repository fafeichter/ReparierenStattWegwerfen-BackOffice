import { Component } from '@angular/core';
import { ClrCardModule } from '@clr/angular';
import { PageSidebar } from '../clarity-addons/page-sidebar/page-sidebar';
import { NavItem, Scrollspy } from '../clarity-addons/scrollspy/scrollspy';
import { Built } from './built/built';
import { Backend } from './backend/backend';
import { Frontend } from './frontend/frontend';
import { Database } from './database/database';
import { Websocket } from './websocket/websocket';
import { AiModels } from './ai-models/ai-models';
import { AsyncEvents } from './async-events/async-events';
import { Authentication } from './authentication/authentication';
import { UserInfo } from './user-info/user-info';

@Component({
  selector: 'app-system-info',
  imports: [
    ClrCardModule,
    PageSidebar,
    Scrollspy,
    Built,
    Backend,
    Frontend,
    Database,
    Websocket,
    AiModels,
    AsyncEvents,
    Authentication,
    UserInfo,
  ],
  templateUrl: './system-info.html',
  styleUrl: './system-info.css',
})
export class SystemInfo {
  navItems: NavItem[] = [
    { id: 'build', label: 'Build', icon: 'code' },
    { id: 'backend', label: 'Backend', icon: 'host' },
    { id: 'frontend', label: 'Frontend', icon: 'application' },
    { id: 'database', label: 'Database', icon: 'storage' },
    { id: 'websocket', label: 'WebSocket', icon: 'envelope' },
    { id: 'aimodels', label: 'AI Models', icon: 'cpu' },
    { id: 'asyncevents', label: 'Async Events', icon: 'inbox' },
    { id: 'userinfo', label: 'User Info', icon: 'id-badge' },
    { id: 'authentication', label: 'Authentication', icon: 'key' },
  ];
}
