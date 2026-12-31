import { Component, DestroyRef, inject, input, linkedSignal, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  DeviceBaseDetailsResponse,
  DeviceGradeControllerService,
  DeviceGradeResponse,
  NamedIdResponse,
} from '@api/device';
import { OrElsePipe } from '../../../../../pipes/or-else-pipe';
import { ClrFormsModule, ClrIcon, ClrLabel } from '@clr/angular';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { StompService } from '../../../../../websocket/stomp-service';

@Component({
  imports: [OrElsePipe, ClrLabel, ClrIcon, ReactiveFormsModule, ClrFormsModule],
  selector: 'app-grade',
  styleUrl: './grade.css',
  templateUrl: './grade.html',
})
export class Grade implements OnInit {
  readonly deviceId = input.required<number>();
  readonly device = input.required<DeviceBaseDetailsResponse | undefined>();
  readonly grade = linkedSignal<NamedIdResponse | undefined>(() => this.device()?.grade);
  deviceGrades = signal<DeviceGradeResponse[]>([]);
  gradeEditModeActive = signal<boolean>(false);
  gradeForm = new FormGroup({
    newGradeId: new FormControl<number | null>(null, [Validators.required]),
  });
  private gradeApi = inject(DeviceGradeControllerService);
  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.webSocket
      .stream<NamedIdResponse>(`/topic/devices/${this.deviceId()}/grade`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((grade) => {
        this.grade.set(grade);
      });
  }

  activateGradeEditMode() {
    this.gradeEditModeActive.set(true);
    this.gradeForm.patchValue({
      newGradeId: this.grade()?.id || null,
    });

    this.gradeApi.getAllGrades().subscribe((data) => {
      this.deviceGrades.set(data);
    });
  }

  changeGrade() {
    const newGradeId = Number(this.gradeForm.controls.newGradeId.value!);
    this.gradeApi.updateGrade(this.deviceId(), { gradeId: newGradeId }).subscribe(() => {
      this.gradeEditModeActive.set(false);
    });
  }
}
