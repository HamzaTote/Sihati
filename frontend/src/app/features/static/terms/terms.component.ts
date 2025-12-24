import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-terms',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatIconModule],
  template: `
    <div class="terms-container">
      <mat-card>
        <mat-card-header>
          <mat-icon mat-card-avatar>gavel</mat-icon>
          <mat-card-title>Terms of Service</mat-card-title>
          <mat-card-subtitle>Last updated: December 2024</mat-card-subtitle>
        </mat-card-header>
        <mat-card-content>
          <section>
            <h2>1. Acceptance of Terms</h2>
            <p>By accessing and using Sihati, you accept and agree to be bound by the terms and provisions of this agreement.</p>
          </section>

          <section>
            <h2>2. Medical Disclaimer</h2>
            <p><strong>Important:</strong> Sihati is not a medical service and does not provide medical advice, diagnosis, or treatment. The information provided by Sihati is for informational purposes only and is not intended to be a substitute for professional medical advice, diagnosis, or treatment.</p>
            <p>Always seek the advice of your physician or other qualified health provider with any questions you may have regarding a medical condition. Never disregard professional medical advice or delay in seeking it because of something you have read on Sihati.</p>
          </section>

          <section>
            <h2>3. Use of Service</h2>
            <p>You agree to use Sihati only for lawful purposes and in accordance with these Terms. You are responsible for:</p>
            <ul>
              <li>Maintaining the confidentiality of your account</li>
              <li>All activities that occur under your account</li>
              <li>Ensuring the accuracy of information you provide</li>
            </ul>
          </section>

          <section>
            <h2>4. Privacy and Data</h2>
            <p>Your privacy is important to us. Please review our Privacy Policy to understand how we collect, use, and protect your personal information and health data.</p>
          </section>

          <section>
            <h2>5. Intellectual Property</h2>
            <p>All content, features, and functionality of Sihati are owned by Sihati and are protected by international copyright, trademark, and other intellectual property laws.</p>
          </section>

          <section>
            <h2>6. Limitation of Liability</h2>
            <p>Sihati shall not be liable for any indirect, incidental, special, consequential, or punitive damages resulting from your use of or inability to use the service.</p>
          </section>

          <section>
            <h2>7. Changes to Terms</h2>
            <p>We reserve the right to modify these terms at any time. We will notify users of any material changes via email or through the application.</p>
          </section>

          <section>
            <h2>8. Contact</h2>
            <p>If you have any questions about these Terms, please contact us at support&#64;sihati.com.</p>
          </section>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [`
    .terms-container {
      padding: 24px;
      max-width: 800px;
      margin: 0 auto;
    }

    mat-card-header {
      margin-bottom: 24px;

      mat-icon {
        font-size: 40px;
        width: 40px;
        height: 40px;
        color: #1976d2;
      }
    }

    section {
      margin-bottom: 24px;

      h2 {
        font-size: 18px;
        font-weight: 500;
        margin: 0 0 12px;
        color: #333;
      }

      p {
        margin: 0 0 12px;
        line-height: 1.6;
        color: #555;
      }

      ul {
        margin: 0;
        padding-left: 24px;
        color: #555;

        li {
          margin-bottom: 8px;
          line-height: 1.6;
        }
      }
    }
  `]
})
export class TermsComponent {}
