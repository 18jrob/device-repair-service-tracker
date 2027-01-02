import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface RepairTicket {
  id: number;
  problemDescription: string;
  status: string;
  estimatedCost: number | null;
  dateReceived: string;
  dateCompleted: string | null;
  deviceId: number;
  assignedTechnicianId: number | null;
  active: boolean;
}

export interface RepairStatusHistory {
  id: number;
  previousStatus: string | null;
  newStatus: string;
  changedAt: string;
  repairTicketId: number;
}

@Injectable({
  providedIn: 'root'
})
export class RepairTicketService {

  private apiUrl = `${environment.apiUrl}/repair-tickets`;

  constructor(private http: HttpClient) { }

  getAllRepairTickets(): Observable<RepairTicket[]> {
    return this.http.get<RepairTicket[]>(this.apiUrl);
  }

  getRepairTicketById(id: number): Observable<RepairTicket> {
    return this.http.get<RepairTicket>(`${this.apiUrl}/${id}`);
  }

  getRepairStatusHistory(ticketId: number): Observable<RepairStatusHistory[]> {
    return this.http.get<RepairStatusHistory[]>(
      `${this.apiUrl}/${ticketId}/history`
    );
  }

  createRepairTicket(ticket: Omit<RepairTicket, 'id'>): Observable<RepairTicket> {
    return this.http.post<RepairTicket>(this.apiUrl, ticket);
  }

  updateRepairTicket(id: number, ticket: RepairTicket): Observable<RepairTicket> {
    return this.http.put<RepairTicket>(`${this.apiUrl}/${id}`, ticket);
  }

  updateRepairStatus(id: number, status: string): Observable<RepairTicket> {
    return this.http.put<RepairTicket>(`${this.apiUrl}/${id}/status`, { status });
  }

  archiveRepairTicket(id: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${id}/archive`, {});
  }

  restoreRepairTicket(id: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${id}/restore`, {});
  }
}