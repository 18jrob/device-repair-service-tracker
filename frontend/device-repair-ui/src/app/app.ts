import { Component, OnInit, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterOutlet } from '@angular/router';
import { CustomerService, Customer } from './services/customer.service';
import { DeviceService, Device } from './services/device.service';
import {
  RepairTicketService,
  RepairTicket,
  RepairStatusHistory
} from './services/repair-ticket.service';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs/internal/Observable';

@Component({
  imports: [RouterOutlet, FormsModule, DatePipe],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App implements OnInit {

  protected customers = signal<Customer[]>([]);
  protected activeSection = signal('dashboard');
  protected customerSearch = signal('');
  protected customerSort = signal<'name' | 'newest'>('name');
  protected activeCustomers = () =>
    this.customers().filter(customer => customer.active);
  protected archivedCustomers = () =>
    this.customers().filter(customer => !customer.active);

  protected filteredCustomers = () => {
    const search = this.customerSearch().trim().toLowerCase();

    const filtered = this.activeCustomers().filter(customer => {
      const fullName =
        `${customer.firstName} ${customer.lastName}`.toLowerCase();

      return (
        fullName.includes(search) ||
        (customer.email ?? '').toLowerCase().includes(search) ||
        (customer.phone ?? '').toLowerCase().includes(search)
      );
    });

    return filtered.sort((a, b) => {
      if (this.customerSort() === 'name') {
        return `${a.firstName} ${a.lastName}`.localeCompare(
          `${b.firstName} ${b.lastName}`
        );
      }

      return b.id - a.id;
    });
  };

  protected devices = signal<Device[]>([]);
  protected deviceSearch = signal('');
  protected deviceSort = signal<'manufacturer' | 'newest'>('manufacturer');
  protected selectedTicketCustomerId = signal<number>(0);

  protected activeDevicesForTicket = () =>
    this.devices().filter(device =>
      device.active &&
      device.customerId === this.selectedTicketCustomerId()
    );
  protected archivedDevices = () =>
    this.devices().filter(device => !device.active);
  protected activeDevices = () => {
    const search = this.deviceSearch().trim().toLowerCase();

    const filtered = this.devices().filter(device => {
      if (!device.active) {
        return false;
      }

      return (
        (device.manufacturer ?? '').toLowerCase().includes(search) ||
        (device.model ?? '').toLowerCase().includes(search) ||
        (device.deviceType ?? '').toLowerCase().includes(search) ||
        (device.serialNumber ?? '').toLowerCase().includes(search)
      );
    });

    return filtered.sort((a, b) => {
      if (this.deviceSort() === 'manufacturer') {
        return `${a.manufacturer} ${a.model}`.localeCompare(
          `${b.manufacturer} ${b.model}`
        );
      }

      return b.id - a.id;
    });
  };
  protected archivedRepairTickets = () =>
    this.repairTickets().filter(ticket => !ticket.active);
  protected filteredRepairTickets = () => {
    const search = this.repairTicketSearch().trim().toLowerCase();

    const filtered = this.repairTickets().filter(ticket => {
      if (!ticket.active) {
        return false;
      }

      const device = this.devices().find(
        existingDevice => existingDevice.id === ticket.deviceId
      );

      const customer = this.customers().find(
        existingCustomer => existingCustomer.id === device?.customerId
      );

      const customerName = customer
        ? `${customer.firstName} ${customer.lastName}`.toLowerCase()
        : '';

      const deviceName = device
        ? `${device.manufacturer} ${device.model}`.toLowerCase()
        : '';

      return (
        ticket.id.toString().includes(search) ||
        (ticket.problemDescription ?? '').toLowerCase().includes(search) ||
        (ticket.status ?? '').toLowerCase().includes(search) ||
        customerName.includes(search) ||
        deviceName.includes(search)
      );
    });

    return filtered.sort((a, b) => {
      if (this.repairTicketSort() === 'oldest') {
        return a.id - b.id;
      }

      if (this.repairTicketSort() === 'status') {
        return a.status.localeCompare(b.status);
      }

      return b.id - a.id;
    });
  };
  protected repairTickets = signal<RepairTicket[]>([]);
  protected archivedTab = signal<'tickets' | 'customers' | 'devices'>('tickets');
  protected repairTicketSearch = signal('');
  protected repairTicketSort = signal<'newest' | 'oldest' | 'status'>('newest');
  protected showCustomerForm = signal(false);
  protected showDeviceForm = signal(false);
  protected showTopRepairTicketForm = signal(false);
  protected showBottomRepairTicketForm = signal(false);
  protected editingRepairTicketId = signal<number | null>(null);
  protected selectedRepairTicket = signal<RepairTicket | null>(null);
  protected repairStatusHistory = signal<RepairStatusHistory[]>([]);
  protected editingDeviceId = signal<number | null>(null);
  protected selectedDevice = signal<Device | null>(null);
  protected newDevice = {
    manufacturer: '',
    model: '',
    deviceType: '',
    serialNumber: '',
    customerId: 0,
    active: true
  };
  protected editingCustomerId = signal<number | null>(null);
  protected selectedCustomer = signal<Customer | null>(null);
  protected newCustomer = {
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    active: true
  };
  protected newRepairTicket = {
    problemDescription: '',
    status: 'RECEIVED',
    estimatedCost: null as number | null,
    dateReceived: new Date().toISOString().slice(0, 16),
    dateCompleted: null as string | null,
    deviceId: 0,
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

  getTotalRepairs(): number {
    return this.repairTickets().length;
  }

  getTotalCustomers(): number {
    return this.customers().filter(customer => customer.active).length;
  }

  getTotalDevices(): number {
    return this.devices().filter(device => device.active).length;
  }

  getAwaitingDiagnosis(): number {
    return this.repairTickets().filter(
      ticket => ticket.active && ticket.status === 'RECEIVED'
    ).length;
  }

  getInProgressRepairs(): number {
    return this.repairTickets().filter(
      ticket => ticket.active && ticket.status === 'IN_REPAIR'
    ).length;
  }

  getReadyForPickup(): number {
    return this.repairTickets().filter(
      ticket => ticket.active && ticket.status === 'READY_FOR_PICKUP'
    ).length;
  }

  getCompletedRepairs(): number {
    return this.repairTickets().filter(
      ticket => ticket.active && ticket.status === 'COMPLETED'
    ).length;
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

  viewCustomer(customer: Customer): void {
    this.selectedCustomer.set(customer);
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

  restoreCustomer(customer: Customer): void {
    this.customerService.restoreCustomer(customer.id).subscribe({
      next: () => {
        this.customers.update(customers =>
          customers.map(existingCustomer =>
            existingCustomer.id === customer.id
              ? { ...existingCustomer, active: true }
              : existingCustomer
          )
        );

        console.log('Customer restored:', customer.id);
      },
      error: (error) => {
        console.error('Error restoring customer:', error);
      }
    });
  }

  saveDevice(): void {
    const deviceId = this.editingDeviceId();

    const request = deviceId === null
      ? this.deviceService.createDevice(this.newDevice)
      : this.deviceService.updateDevice(deviceId, {
        id: deviceId,
        ...this.newDevice
      });

    request.subscribe({
      next: (device) => {
        this.devices.update(devices => {
          if (deviceId === null) {
            return [...devices, device];
          }

          return devices.map(existingDevice =>
            existingDevice.id === device.id ? device : existingDevice
          );
        });

        this.newDevice = {
          manufacturer: '',
          model: '',
          deviceType: '',
          serialNumber: '',
          customerId: 0,
          active: true
        };

        this.editingDeviceId.set(null);
        this.showDeviceForm.set(false);

        console.log('Device saved:', device);
      },
      error: (error) => {
        console.error('Error saving device:', error);
      }
    });
  }

  viewDevice(device: Device): void {
    this.selectedDevice.set(device);
  }

  editDevice(device: Device): void {
    this.newDevice = {
      manufacturer: device.manufacturer,
      model: device.model,
      deviceType: device.deviceType,
      serialNumber: device.serialNumber ?? '',
      customerId: device.customerId,
      active: device.active
    };

    this.editingDeviceId.set(device.id);
    this.showDeviceForm.set(true);
  }

  archiveDevice(device: Device): void {
    const confirmed = confirm(
      `Are you sure you want to archive this ${device.manufacturer} ${device.model}?`
    );

    if (!confirmed) {
      return;
    }

    this.deviceService.archiveDevice(device.id).subscribe({
      next: () => {
        this.devices.update(devices =>
          devices.map(existingDevice =>
            existingDevice.id === device.id
              ? { ...existingDevice, active: false }
              : existingDevice
          )
        );

        console.log('Device archived:', device.id);
      },
      error: (error) => {
        console.error('Error archiving device:', error);
      }
    });
  }

  restoreDevice(device: Device): void {
    this.deviceService.restoreDevice(device.id).subscribe({
      next: () => {
        this.devices.update(devices =>
          devices.map(existingDevice =>
            existingDevice.id === device.id
              ? { ...existingDevice, active: true }
              : existingDevice
          )
        );

        console.log('Device restored:', device.id);
      },
      error: (error) => {
        console.error('Error restoring device:', error);
      }
    });
  }

  archiveRepairTicket(ticket: RepairTicket): void {
    const confirmed = confirm(
      `Are you sure you want to archive repair ticket #${ticket.id}?`
    );

    if (!confirmed) {
      return;
    }

    this.repairTicketService.archiveRepairTicket(ticket.id).subscribe({
      next: () => {
        this.repairTickets.update(tickets =>
          tickets.map(existingTicket =>
            existingTicket.id === ticket.id
              ? { ...existingTicket, active: false }
              : existingTicket
          )
        );

        console.log('Repair ticket archived:', ticket.id);
      },
      error: (error) => {
        console.error('Error archiving repair ticket:', error);
      }
    });
  }

  restoreRepairTicket(ticket: RepairTicket): void {
    this.repairTicketService.restoreRepairTicket(ticket.id).subscribe({
      next: () => {
        this.repairTickets.update(tickets =>
          tickets.map(existingTicket =>
            existingTicket.id === ticket.id
              ? { ...existingTicket, active: true }
              : existingTicket
          )
        );

        console.log('Repair ticket restored:', ticket.id);
      },
      error: (error) => {
        console.error('Error restoring repair ticket:', error);
      }
    });
  }



  onTicketCustomerChange(customerId: number): void {
    this.selectedTicketCustomerId.set(customerId);
    this.newRepairTicket.deviceId = 0;
  }

  saveRepairTicket(): void {
    const ticketId = this.editingRepairTicketId();

    if (
      this.newRepairTicket.status === 'COMPLETED' &&
      !this.newRepairTicket.dateCompleted
    ) {
      const now = new Date();

      this.newRepairTicket.dateCompleted = new Date(
        now.getTime() - now.getTimezoneOffset() * 60000
      ).toISOString().slice(0, 16);
    }

    const request = ticketId === null
      ? this.repairTicketService.createRepairTicket(this.newRepairTicket)
      : this.repairTicketService.updateRepairTicket(ticketId, {
        id: ticketId,
        ...this.newRepairTicket
      });

    request.subscribe({
      next: (ticket) => {
        this.repairTickets.update(tickets => {
          if (ticketId === null) {
            return [...tickets, ticket];
          }

          return tickets.map(existingTicket =>
            existingTicket.id === ticket.id ? ticket : existingTicket
          );
        });

        this.newRepairTicket = {
          problemDescription: '',
          status: 'RECEIVED',
          estimatedCost: null,
          dateReceived: new Date().toISOString().slice(0, 16),
          dateCompleted: null,
          deviceId: 0,
          active: true
        };

        this.selectedTicketCustomerId.set(0);
        this.editingRepairTicketId.set(null);
        this.showTopRepairTicketForm.set(false);
        this.showBottomRepairTicketForm.set(false);

        console.log('Repair ticket saved:', ticket);
      },
      error: (error) => {
        console.error('Error saving repair ticket:', error);
      }
    });
  }

  updateRepairStatus(ticket: RepairTicket, status: string): void {
    const previousStatus = ticket.status;
    ticket.status = status;
    const updatedTicket: RepairTicket = {
      ...ticket,
      status,
      dateCompleted: status === 'COMPLETED' && !ticket.dateCompleted
        ? new Date(
          Date.now() - new Date().getTimezoneOffset() * 60000
        ).toISOString().slice(0, 16)
        : ticket.dateCompleted
    };

    this.repairTicketService.updateRepairTicket(
      ticket.id,
      updatedTicket
    ).subscribe({
      next: (updatedTicket) => {
        this.repairTickets.update(tickets =>
          tickets.map(existingTicket =>
            existingTicket.id === updatedTicket.id
              ? updatedTicket
              : existingTicket
          )
        );

        this.selectedRepairTicket.set(updatedTicket);

        this.repairTicketService.getRepairStatusHistory(updatedTicket.id).subscribe({
          next: (history) => {
            this.repairStatusHistory.set(history);
          },
          error: (error) => {
            console.error('Error refreshing repair status history:', error);
          }
        });

        console.log('Repair status updated:', updatedTicket);
      },
      error: (error) => {
        console.error('Error updating repair status:', error);

        ticket.status = previousStatus;

        this.repairTickets.update(tickets =>
          tickets.map(existingTicket =>
            existingTicket.id === ticket.id
              ? { ...existingTicket, status: previousStatus }
              : existingTicket
          )
        );

        const selectedTicket = this.selectedRepairTicket();

        if (selectedTicket?.id === ticket.id) {
          this.selectedRepairTicket.set({
            ...selectedTicket,
            status: previousStatus
          });
        }

        alert(
          error.error?.message ??
          'Unable to update repair status. Please check the allowed workflow.'
        );
      }
    });
  }

  viewRepairTicket(ticket: RepairTicket): void {
    this.selectedRepairTicket.set(ticket);
    this.repairStatusHistory.set([]);

    this.repairTicketService.getRepairStatusHistory(ticket.id).subscribe({
      next: (history) => {
        this.repairStatusHistory.set(history);
        console.log('Repair status history loaded:', history);
      },
      error: (error) => {
        console.error('Error loading repair status history:', error);
      }
    });
  }

  protected getAllowedNextStatuses(currentStatus: string): string[] {
  switch (currentStatus) {
    case 'RECEIVED':
      return ['DIAGNOSING', 'CANCELLED'];

    case 'DIAGNOSING':
      return ['WAITING_FOR_PARTS', 'IN_REPAIR', 'CANCELLED'];

    case 'WAITING_FOR_PARTS':
      return ['DIAGNOSING', 'IN_REPAIR', 'CANCELLED'];

    case 'IN_REPAIR':
      return ['WAITING_FOR_PARTS', 'READY_FOR_PICKUP', 'CANCELLED'];

    case 'READY_FOR_PICKUP':
      return ['COMPLETED', 'IN_REPAIR'];

    case 'COMPLETED':
    case 'CANCELLED':
    default:
      return [];
  }
}

  formatRepairStatus(status: string | null): string {
    if (!status) {
      return 'Initial Status';
    }

    return status
      .split('_')
      .map(word => word.charAt(0) + word.slice(1).toLowerCase())
      .join(' ');
  }

  editRepairTicket(ticket: RepairTicket): void {
    const device = this.devices().find(
      existingDevice => existingDevice.id === ticket.deviceId
    );

    this.newRepairTicket = {
      problemDescription: ticket.problemDescription,
      status: ticket.status,
      estimatedCost: ticket.estimatedCost,
      dateReceived: ticket.dateReceived.slice(0, 16),
      dateCompleted: ticket.dateCompleted
        ? ticket.dateCompleted.slice(0, 16)
        : null,
      deviceId: ticket.deviceId,
      active: ticket.active
    };

    this.selectedTicketCustomerId.set(device?.customerId ?? 0);
    this.editingRepairTicketId.set(ticket.id);
    this.showTopRepairTicketForm.set(false);
    this.showBottomRepairTicketForm.set(true);
  }
}