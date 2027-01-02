import { Component, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';

interface Bug {
  id: number;
  title: string;
  severity: string;
  status: string;
}

@Component({
  selector: 'app-root',
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  private http = inject(HttpClient);
  bugs = signal<Bug[]>([]);

  constructor() {
    this.load();
  }

  load() {
    this.http.get<Bug[]>('/bugs')
      .subscribe(data => this.bugs.set(data));
  }
}
