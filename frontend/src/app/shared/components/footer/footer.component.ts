import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-footer',
  standalone: true,
  imports: [CommonModule, RouterModule, MatIconModule],
  template: `
    <footer class="app-footer">
      <div class="footer-content">
        <div class="footer-section brand">
          <div class="logo">
            <mat-icon>health_and_safety</mat-icon>
            <span>Sihati</span>
          </div>
          <p class="tagline">Your personal health document assistant</p>
        </div>

        <div class="footer-section links">
          <h4>Quick Links</h4>
          <nav>
            <a routerLink="/dashboard">Dashboard</a>
            <a routerLink="/documents">Documents</a>
            <a routerLink="/analytics">Analytics</a>
          </nav>
        </div>

        <div class="footer-section legal">
          <h4>Legal</h4>
          <nav>
            <a routerLink="/terms">Terms of Service</a>
            <a routerLink="/privacy">Privacy Policy</a>
            <a routerLink="/about">About</a>
          </nav>
        </div>
      </div>

      <div class="footer-bottom">
        <div class="disclaimer">
          <mat-icon>info</mat-icon>
          <span>Sihati is not a substitute for professional medical advice. Always consult your healthcare provider.</span>
        </div>
        <p class="copyright">© {{ currentYear }} Sihati. All rights reserved.</p>
      </div>
    </footer>
  `,
  styles: [`
    .app-footer {
      background-color: #1a1a2e;
      color: #e0e0e0;
      padding: 40px 24px 24px;
      margin-top: auto;
    }

    .footer-content {
      display: flex;
      flex-wrap: wrap;
      gap: 48px;
      max-width: 1200px;
      margin: 0 auto 32px;
    }

    .footer-section {
      flex: 1;
      min-width: 200px;

      h4 {
        color: #fff;
        margin: 0 0 16px;
        font-size: 14px;
        font-weight: 600;
        text-transform: uppercase;
        letter-spacing: 1px;
      }

      nav {
        display: flex;
        flex-direction: column;
        gap: 8px;

        a {
          color: #b0b0b0;
          text-decoration: none;
          font-size: 14px;
          transition: color 0.2s;

          &:hover {
            color: #fff;
          }
        }
      }
    }

    .brand {
      .logo {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 12px;

        mat-icon {
          color: #4caf50;
          font-size: 28px;
          width: 28px;
          height: 28px;
        }

        span {
          font-size: 24px;
          font-weight: 600;
          color: #fff;
        }
      }

      .tagline {
        color: #888;
        font-size: 14px;
        margin: 0;
      }
    }

    .footer-bottom {
      max-width: 1200px;
      margin: 0 auto;
      padding-top: 24px;
      border-top: 1px solid #333;
      text-align: center;

      .disclaimer {
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 8px;
        margin-bottom: 16px;
        padding: 12px 16px;
        background-color: rgba(255, 152, 0, 0.1);
        border-radius: 8px;
        color: #ffb74d;
        font-size: 13px;

        mat-icon {
          font-size: 18px;
          width: 18px;
          height: 18px;
        }
      }

      .copyright {
        color: #666;
        font-size: 12px;
        margin: 0;
      }
    }

    @media (max-width: 768px) {
      .footer-content {
        flex-direction: column;
        gap: 32px;
      }

      .footer-section {
        text-align: center;

        nav {
          align-items: center;
        }
      }

      .brand .logo {
        justify-content: center;
      }

      .footer-bottom .disclaimer {
        flex-direction: column;
        text-align: center;
      }
    }
  `]
})
export class FooterComponent {
  currentYear = new Date().getFullYear();
}
