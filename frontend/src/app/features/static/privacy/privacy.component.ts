import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-privacy',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatIconModule],
  template: `
    <div class="privacy-container">
      <mat-card>
        <mat-card-header>
          <mat-icon mat-card-avatar>security</mat-icon>
          <mat-card-title>Privacy Policy</mat-card-title>
          <mat-card-subtitle>Last updated: December 2024</mat-card-subtitle>
        </mat-card-header>
        <mat-card-content>
          <section>
            <h2>1. Information We Collect</h2>
            <p>We collect information you provide directly to us, including:</p>
            <ul>
              <li>Account information (name, email, password)</li>
              <li>Health documents you upload</li>
              <li>Health metrics extracted from your documents</li>
              <li>Usage data and preferences</li>
            </ul>
          </section>

          <section>
            <h2>2. How We Use Your Information</h2>
            <p>We use the information we collect to:</p>
            <ul>
              <li>Provide, maintain, and improve our services</li>
              <li>Process and analyze your health documents</li>
              <li>Generate health insights and summaries</li>
              <li>Communicate with you about your account</li>
            </ul>
          </section>

          <section>
            <h2>3. Data Security</h2>
            <p>We implement appropriate security measures to protect your personal information and health data:</p>
            <ul>
              <li>Encryption of data in transit and at rest</li>
              <li>Secure authentication mechanisms</li>
              <li>Regular security audits and updates</li>
              <li>Access controls and monitoring</li>
            </ul>
          </section>

          <section>
            <h2>4. Data Retention</h2>
            <p>We retain your personal information for as long as your account is active or as needed to provide you services. You can request deletion of your data at any time through your account settings.</p>
          </section>

          <section>
            <h2>5. Your Rights</h2>
            <p>You have the right to:</p>
            <ul>
              <li>Access your personal data</li>
              <li>Export your data in a portable format</li>
              <li>Request correction of inaccurate data</li>
              <li>Request deletion of your data</li>
            </ul>
          </section>

          <section>
            <h2>6. Third-Party Services</h2>
            <p>We may use third-party services for document processing and AI analysis. These services are bound by strict data protection agreements and do not retain your personal health information.</p>
          </section>

          <section>
            <h2>7. Changes to This Policy</h2>
            <p>We may update this privacy policy from time to time. We will notify you of any changes by posting the new policy on this page and updating the "Last updated" date.</p>
          </section>

          <section>
            <h2>8. Contact Us</h2>
            <p>If you have any questions about this Privacy Policy, please contact us at privacy&#64;sihati.com.</p>
          </section>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [`
    .privacy-container {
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
        color: #4caf50;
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
export class PrivacyComponent {}
