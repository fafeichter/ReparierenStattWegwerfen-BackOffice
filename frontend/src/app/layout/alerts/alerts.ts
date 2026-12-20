import { Component } from '@angular/core';
import { NgTemplateOutlet } from '@angular/common';
import { ClrAlertModule } from '@clr/angular';
import { BackendDownAlert } from '../../system-info/alerts/backend-down-alert/backend-down-alert';
import { AsyncEventErrorAlert } from '../../system-info/alerts/async-event-error-alert/async-event-error-alert';

@Component({
  imports: [BackendDownAlert, AsyncEventErrorAlert, ClrAlertModule, NgTemplateOutlet],
  selector: 'app-alerts',
  styleUrl: './alerts.css',
  templateUrl: './alerts.html',
})
export class Alerts {}
