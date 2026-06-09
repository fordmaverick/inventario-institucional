import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../auth.service'; // Apunta al servicio en la raíz

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class Login { // Nombre por defecto de tu CLI
  username = '';
  password = '';
  errorMensaje = '';

  constructor(private authService: AuthService, private router: Router) {}

  onLogin() {
    this.authService.login({ username: this.username, password: this.password }).subscribe({
      next: (res) => {
        this.router.navigate(['/dashboard']);
      },
      error: () => {
        this.errorMensaje = 'Credenciales institucionales incorrectas.';
      }
    });
  }
}
