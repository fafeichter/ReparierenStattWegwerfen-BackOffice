import {
  Component,
  DestroyRef,
  effect,
  inject,
  input,
  linkedSignal,
  OnInit,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  ClrAlertModule,
  ClrCardModule,
  ClrCommonFormsModule,
  ClrDropdownModule,
  ClrFileInputModule,
  ClrIcon,
  ClrLabel,
  ClrSpinnerModule,
} from '@clr/angular';
import {
  FormControl,
  FormGroup,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { OrElsePipe } from '../../../../pipes/or-else-pipe';
import {
  BusinessPartnerAddressExtractionControllerService,
  BusinessPartnerAddressResponse,
  BusinessPartnerCompanyResponse,
  BusinessPartnerControllerService,
  BusinessPartnerDetailResponse,
  BusinessPartnerNameResponse,
  BusinessPartnerPersonDetailResponse,
} from '@api/businesspartner';
import { ActivatedRoute, Router } from '@angular/router';
import { NavItem } from '../../../../clarity-addons/scrollspy/scrollspy';
import { StompService } from '../../../../websocket/stomp-service';
import { HeaderActions } from './header-actions/header-actions';

@Component({
  imports: [
    ClrCommonFormsModule,
    ClrFileInputModule,
    ClrIcon,
    FormsModule,
    OrElsePipe,
    ReactiveFormsModule,
    ClrLabel,
    ClrCardModule,
    ClrSpinnerModule,
    ClrAlertModule,
    ClrDropdownModule,
    HeaderActions,
  ],
  selector: 'app-contact',
  styleUrl: './contact.css',
  templateUrl: './contact.html',
})
export class Contact implements OnInit {
  businessPartnerId = input.required<number>();
  navItem = input.required<NavItem>();
  form = new FormGroup({
    shippingLabelImage: new FormControl<FileList | null>(null, [Validators.required]),
  });
  isLoading = signal<boolean>(false);
  success = signal<boolean>(false);
  protected readonly BusinessPartnerCompanyResponse = BusinessPartnerCompanyResponse;
  protected readonly BusinessPartnerPersonDetailResponse = BusinessPartnerPersonDetailResponse;
  private businessPartnerAdressExtractionApi = inject(
    BusinessPartnerAddressExtractionControllerService,
  );
  private router = inject(Router);
  private readonly businessPartnerResource = inject(
    BusinessPartnerControllerService,
  ).getBusinessPartnerDetailsResource(() => ({ businessPartnerId: this.businessPartnerId() }));
  readonly businessPartner = linkedSignal<BusinessPartnerDetailResponse | undefined>(() =>
    this.businessPartnerResource.hasValue() ? this.businessPartnerResource.value() : undefined,
  );
  private route = inject(ActivatedRoute);
  addressEditModeActive = signal<boolean>(
    this.route.snapshot.queryParamMap.get('editAddress') === 'true',
  );
  deviceId = signal(Number(this.route.snapshot.queryParamMap.get('deviceId')) || undefined);

  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  constructor() {
    effect(() => {
      if (this.addressEditModeActive()) {
        this.success.set(false);
      }
    });
  }

  ngOnInit(): void {
    this.webSocket
      .stream<boolean>(`/topic/businesspartner/${this.businessPartnerId()}/scammer`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((scammer) => {
        this.businessPartner.update(
          (businessPartner) => businessPartner && { ...businessPartner, scammer },
        );
      });

    this.webSocket
      .stream<BusinessPartnerNameResponse>(
        `/topic/businesspartner/${this.businessPartnerId()}/name`,
      )
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(({ firstName, lastName }) => {
        this.businessPartner.update(
          (businessPartner) => businessPartner && { ...businessPartner, firstName, lastName },
        );
      });

    this.webSocket
      .stream<BusinessPartnerAddressResponse>(
        `/topic/businesspartner/${this.businessPartnerId()}/address`,
      )
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((address) => {
        this.businessPartner.update(
          (businessPartner) => businessPartner && { ...businessPartner, address },
        );
      });
  }

  updateAddress() {
    const shippingLabelImage: File = this.form.controls.shippingLabelImage.value![0];

    if (shippingLabelImage) {
      this.isLoading.set(true);
      this.businessPartnerAdressExtractionApi
        .extractAddressFromImage(this.businessPartnerId()!, shippingLabelImage)
        .subscribe(() => {
          this.success.set(true);
          this.resetForm();
        });
    } else {
      this.resetForm();
    }
  }

  cancelForm() {
    if (!this.deviceId()) {
      this.addressEditModeActive.set(false);
      this.isLoading.set(false);
    } else {
      this.router.navigate(['/devices', this.deviceId()]);
    }
  }

  private resetForm() {
    this.isLoading.set(false);
    this.form.reset();
    this.form.markAsUntouched();
  }
}
