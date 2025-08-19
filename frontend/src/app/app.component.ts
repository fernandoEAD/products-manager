import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { AuthService } from './core/services/auth.service';
import { MainMenuComponent } from './shared/components/main-menu/main-menu.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, MainMenuComponent, CommonModule],
  templateUrl: './app.component.html',
})
export class AppComponent {
  title = 'frontend';

  constructor(private authService: AuthService) {}

  public isLoggedIn(): boolean {
    return this.authService.isLoggedIn();
  }
}
