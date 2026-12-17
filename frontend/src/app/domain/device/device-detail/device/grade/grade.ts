import { Component, computed, inject, input, output, signal } from '@angular/core';
import {
  DeviceBaseDetailsResponse,
  DeviceGradeControllerService,
  DeviceGradeResponse,
} from '@api/device';
import { OrElsePipe } from '../../../../../pipes/or-else-pipe';
import { ClrFormsModule, ClrIcon, ClrLabel } from '@clr/angular';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';

@Component({
  imports: [OrElsePipe, ClrLabel, ClrIcon, ReactiveFormsModule, ClrFormsModule],
  selector: 'app-grade',
  styleUrl: './grade.css',
  templateUrl: './grade.html',
})
export class Grade {
  readonly device = input.required<DeviceBaseDetailsResponse | undefined>();
  readonly deviceId = computed(() => this.device()?.deviceId as number);
  readonly changed = output();
  deviceGrades = signal<DeviceGradeResponse[]>([]);
  gradeEditModeActive = signal<boolean>(false);
  gradeForm = new FormGroup({
    newGradeId: new FormControl<number | null>(null, [Validators.required]),
  });
  private gradeApi = inject(DeviceGradeControllerService);

  activateGradeEditMode() {
    this.gradeEditModeActive.set(true);
    this.gradeForm.patchValue({
      newGradeId: this.device()?.grade?.id || null,
    });

    this.gradeApi.getAllGrades().subscribe((data) => {
      this.deviceGrades.set(data);
    });
  }

  changeGrade() {
    const newGradeId = Number(this.gradeForm.controls.newGradeId.value!);
    this.gradeApi.updateGrade(this.deviceId(), { gradeId: newGradeId }).subscribe(() => {
      this.gradeEditModeActive.set(false);
      this.changed.emit();
    });
  }
}
