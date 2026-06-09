import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../auth.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit {
  token = '';
  activos: any[] = [];

  filtros = {
    marcaModelo: '',
    numeroSerie: ''
  };

  constructor(private authService: AuthService) {}

  ngOnInit() {
    // Validación SSR: Solo ejecutar si estamos en el navegador
    if (typeof window !== 'undefined' && window.localStorage) {
      this.token = localStorage.getItem('token') || '';
      if (this.token) {
        this.cargarTabla();
      }
    }
  }

  cargarTabla() {
    this.authService.getActivos(this.filtros).subscribe({
      next: (respuesta) => {
        this.activos = respuesta.content ? respuesta.content : respuesta;
      },
      error: (err) => console.error('Error al traer los activos:', err)
    });
  }

  aplicarFiltros() {
    this.cargarTabla();
  }

  limpiarFiltros() {
    this.filtros = { marcaModelo: '', numeroSerie: '' };
    this.cargarTabla();
  }

  abrirModalNuevo() {
    // Validación SSR: Solo lanzar alertas en el navegador
    if (typeof window !== 'undefined') {
      alert('Acción detectada: Aquí abriremos el formulario para registrar un Nuevo Activo Institucional.');
    }
  }
}
