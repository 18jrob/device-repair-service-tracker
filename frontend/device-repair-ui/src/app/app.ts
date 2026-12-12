import { Component, OnInit, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { CustomerService, Customer } from './services/customer.service';
import { DeviceService, Device } from './services/device.service';
import { RepairTicketService, RepairTicket } from './services/repair-ticket.service';
import { FormsModule } from '@angular/forms';

@Component({
  imports: [RouterOutlet, FormsModule],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App implements OnInit {

  protected customers = signal<Customer[]>([]);
  protected devices = signal<Device[]>([]);
  protected repairTickets = signal<RepairTicket[]>([]);
  protected showCustomerForm = signal(false);
  protected editingCustomerId = signal<number | null>(null);
  protected newCustomer = {
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    active: true
  };

  constructor(
    private customerService: CustomerService,
    private deviceService: DeviceService,
    private repairTicketService: RepairTicketService
  ) { }

  ngOnInit(): void {
    this.customerService.getAllCustomers().subscribe({
      next: (customers) => {
        this.customers.set(customers);
        console.log('Customers loaded:', customers);
      },
      error: (error) => {
        console.error('Error loading customers:', error);
      }
    });
    this.deviceService.getAllDevices().subscribe({
      next: (devices) => {
        this.devices.set(devices);
        console.log('Devices loaded:', devices);
      },
      error: (error) => {
        console.error('Error loading devices:', error);
      }
    });
    this.repairTicketService.getAllRepairTickets().subscribe({
      next: (repairTickets) => {
        this.repairTickets.set(repairTickets);
        console.log('Repair tickets loaded:', repairTickets);
      },
      error: (error) => {
        console.error('Error loading repair tickets:', error);
      }
    });
  }

  saveCustomer(): void {
    const customerId = this.editingCustomerId();

    const request = customerId === null
      ? this.customerService.createCustomer(this.newCustomer)
      : this.customerService.updateCustomer(customerId, {
        id: customerId,
        ...this.newCustomer
      });

    request.subscribe({
      next: (customer) => {
        this.customers.update(customers => {
          if (customerId === null) {
            return [...customers, customer];
          }

          return customers.map(existingCustomer =>
            existingCustomer.id === customer.id ? customer : existingCustomer
          );
        });

        this.newCustomer = {
          firstName: '',
          lastName: '',
          email: '',
          phone: '',
          active: true
        };

        this.editingCustomerId.set(null);
        this.showCustomerForm.set(false);

        console.log('Customer saved:', customer);
      },
      error: (error) => {
        console.error('Error saving customer:', error);
      }
    });
  }

  editCustomer(customer: Customer): void {
    this.newCustomer = {
      firstName: customer.firstName,
      lastName: customer.lastName,
      email: customer.email,
      phone: customer.phone,
      active: customer.active
    };

    this.editingCustomerId.set(customer.id);
    this.showCustomerForm.set(true);
  }

  archiveCustomer(customer: Customer): void {
    const confirmed = confirm(
      `Are you sure you want to archive ${customer.firstName} ${customer.lastName}?`
    );

    if (!confirmed) {
      return;
    }

    this.customerService.archiveCustomer(customer.id).subscribe({
      next: () => {
        this.customers.update(customers =>
          customers.map(existingCustomer =>
            existingCustomer.id === customer.id
              ? { ...existingCustomer, active: false }
              : existingCustomer
          )
        );

        console.log('Customer archived:', customer.id);
      },
      error: (error) => {
        console.error('Error archiving customer:', error);
      }
    });
  }

}