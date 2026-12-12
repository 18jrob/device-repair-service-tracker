import { Component, OnInit, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { CustomerService, Customer } from './services/customer.service';
import { DeviceService, Device } from './services/device.service';
import { RepairTicketService, RepairTicket } from './services/repair-ticket.service';

@Component({
  imports: [RouterOutlet],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App implements OnInit {

  protected customers = signal<Customer[]>([]);
  protected devices = signal<Device[]>([]);
  protected repairTickets = signal<RepairTicket[]>([]);

  constructor(
  private customerService: CustomerService,
  private deviceService: DeviceService,
  private repairTicketService: RepairTicketService
) {}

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
}