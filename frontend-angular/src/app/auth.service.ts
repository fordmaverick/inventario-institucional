import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private loginUrl = 'http://localhost:8080/api/v1/auth/login';
  private activosUrl = 'http://localhost:8080/api/v1/activos';

  constructor(private http: HttpClient) { }

  login(credenciales: any): Observable<any> {
    return this.http.post<any>(this.loginUrl, credenciales).pipe(
      tap(respuesta => {
        // Validación SSR al guardar el token
        if (typeof window !== 'undefined' && window.localStorage) {
          if (respuesta.token) {
            localStorage.setItem('token', respuesta.token);
          }
        }
      })
    );
  }

  getActivos(filtros: any = {}): Observable<any> {
    let token = '';

    // Validación SSR al leer el token
    if (typeof window !== 'undefined' && window.localStorage) {
      token = localStorage.getItem('token') || '';
    }

    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);

    // Construcción de filtros dinámicos
    let params = new HttpParams();
    if (filtros.marcaModelo) {
      params = params.set('marcaModelo', filtros.marcaModelo);
    }
    if (filtros.numeroSerie) {
      params = params.set('numeroSerie', filtros.numeroSerie);
    }

    return this.http.get<any>(this.activosUrl, { headers, params });
  }
}
