import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { TicketService } from '../../../core/ticket.service';
import { GroupService } from '../../../core/group.service';
import { Group } from '../../../core/models';

@Component({
  selector: 'app-ticket-form',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './ticket-form.html',
  styleUrl: './ticket-form.scss',
})
export class TicketForm implements OnInit {
  private fb = inject(FormBuilder);
  private ticketService = inject(TicketService);
  private groupService = inject(GroupService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);

  loading = signal(false);
  errorMessage = signal<string | null>(null);
  editingId = signal<number | null>(null);
  groups = signal<Group[]>([]);

  form = this.fb.group({
    title: ['', Validators.required],
    description: [''],
    priority: ['MEDIUM', Validators.required],
    category: [''],
    groupId: [null as number | null],
  });

  ngOnInit(): void {
    this.groupService.loadAll().subscribe((groups) => this.groups.set(groups));

    const groupIdParam = this.route.snapshot.queryParamMap.get('groupId');
    if (groupIdParam) {
      this.form.patchValue({ groupId: Number(groupIdParam) });
    }

    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      const id = Number(idParam);
      this.editingId.set(id);
      this.loading.set(true);
      this.ticketService.get(id).subscribe({
        next: (ticket) => {
          this.form.patchValue({
            title: ticket.title,
            description: ticket.description ?? '',
            priority: ticket.priority,
            category: ticket.category ?? '',
            groupId: ticket.groupId,
          });
          this.loading.set(false);
        },
        error: () => this.loading.set(false),
      });
    }
  }

  submit(): void {
    if (this.form.invalid) {
      return;
    }
    this.loading.set(true);
    this.errorMessage.set(null);
    const value = this.form.getRawValue();
    const request = {
      title: value.title!,
      description: value.description || null,
      priority: value.priority as any,
      category: value.category || null,
      groupId: value.groupId,
    };

    const id = this.editingId();
    const obs = id ? this.ticketService.update(id, request) : this.ticketService.create(request);

    obs.subscribe({
      next: (ticket) => {
        this.loading.set(false);
        this.router.navigate(['/tickets', ticket.id]);
      },
      error: (err) => {
        this.loading.set(false);
        this.errorMessage.set(err?.error?.message ?? 'Erreur lors de l\'enregistrement');
      },
    });
  }
}
