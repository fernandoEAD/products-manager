import { CommonModule } from '@angular/common';
import {
  AfterViewInit,
  Component,
  ElementRef,
  OnDestroy,
  ViewChild,
  inject,
} from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';

import { Order } from 'app/core/models/order.model';
import { OrderService } from 'app/core/services/order.service';
import { AuthService } from 'app/core/services/auth.service';
import { ToastService } from 'app/core/services/toast.service';
import { ConfirmationDialogComponent } from 'app/shared/components/confirmation-dialog/confirmation-dialog.component';
import { Subject, Subscription, merge } from 'rxjs';
import { debounceTime, distinctUntilChanged, tap } from 'rxjs/operators';
import { OrderFormComponent } from '../form/order-form.component';

@Component({
  selector: 'app-orders-list',
  standalone: true,
  imports: [
    CommonModule,
    MatTableModule,
    MatPaginatorModule,
    MatSortModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatCardModule,
    MatTooltipModule,
  ],
  templateUrl: './orders-list.component.html',
})
export class OrdersListComponent implements AfterViewInit, OnDestroy {
  public displayedColumns: string[] = [
    'id',
    'buyer',
    'supplier',
    'totalProducts',
    'totalValue',
    'active',
    'createdAt',
    'actions',
  ];
  public dataSource: MatTableDataSource<Order> =
    new MatTableDataSource<Order>();
  public resultsLength: number = 0;
  public isLoadingResults: boolean = true;

  private filterSubject: Subject<string> = new Subject<string>();
  private filterSubscription!: Subscription;
  private sortSubscription!: Subscription;
  private paginatorSubscription!: Subscription;

  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild(MatSort) sort!: MatSort;
  @ViewChild('input') input!: ElementRef;

  private orderService: OrderService = inject(OrderService);
  private dialog: MatDialog = inject(MatDialog);
  private toastService: ToastService = inject(ToastService);
  private authService: AuthService = inject(AuthService);

  public currentUserId: number | null = null;

  public ngAfterViewInit(): void {
    this.authService.me().subscribe({
      next: (user) => {
        this.currentUserId = user.id;
      },
      error: (error) => {
        console.error('Erro ao carregar informações do usuário:', error);
      },
    });

    this.sortSubscription = this.sort.sortChange.subscribe(() => {
      this.paginator.pageIndex = 0;
    });

    this.paginatorSubscription = merge(
      this.sort.sortChange,
      this.paginator.page,
      this.filterSubject.pipe(debounceTime(400), distinctUntilChanged())
    )
      .pipe(tap(() => this.loadOrders()))
      .subscribe();

    this.loadOrders();
  }

  public ngOnDestroy(): void {
    if (this.filterSubscription) {
      this.filterSubscription.unsubscribe();
    }
    if (this.sortSubscription) {
      this.sortSubscription.unsubscribe();
    }
    if (this.paginatorSubscription) {
      this.paginatorSubscription.unsubscribe();
    }
  }

  public loadOrders(): void {
    this.isLoadingResults = true;
    const filterValue = this.input ? this.input.nativeElement.value : '';

    this.orderService
      .getOrders({
        page: this.paginator.pageIndex,
        size: this.paginator.pageSize,
        sort: this.sort.active,
        sortDirection: this.sort.direction,
        search: filterValue,
      })
      .subscribe({
        next: (pageData) => {
          this.isLoadingResults = false;
          this.dataSource.data = pageData.content;
          this.resultsLength = pageData.totalElements;
        },
        error: (error) => {
          this.isLoadingResults = false;
          this.toastService.error('Erro ao carregar pedidos: ' + error.message);
          this.dataSource.data = [];
          this.resultsLength = 0;
        },
      });
  }

  public applyFilter(event: Event): void {
    const filterValue = (event.target as HTMLInputElement).value;
    this.filterSubject.next(filterValue.trim().toLowerCase());
  }

  public openOrderForm(order?: Order): void {
    const dialogRef = this.dialog.open(OrderFormComponent, {
      width: '700px',
      disableClose: true,
      data: { order },
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (result) {
        this.loadOrders();
      }
    });
  }
  public toggleStatus(order: Order): void {
    const dialogRef = this.dialog.open(ConfirmationDialogComponent, {
      data: {
        title: 'Confirmar Ação',
        message: `Deseja realmente ${
          order.active ? 'inativar' : 'ativar'
        } este pedido?`,
      },
    });

    dialogRef.afterClosed().subscribe((confirmed) => {
      if (confirmed) {
        this.orderService.toggleOrderStatus(order.id).subscribe({
          next: () => {
            this.toastService.success('Status do pedido alterado com sucesso!');
            this.loadOrders();
          },
          error: (error) => {
            this.toastService.error('Erro ao alterar status: ' + error.message);
          },
        });
      }
    });
  }
}
