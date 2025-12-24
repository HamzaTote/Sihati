import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-about',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatIconModule],
  template: `
    <div class="about-container">
      <div class="hero-section">
        <mat-icon class="hero-icon">health_and_safety</mat-icon>
        <h1>About Sihati</h1>
        <p class="tagline">Your Personal Health Document Assistant</p>
      </div>

      <mat-card>
        <mat-card-content>
          <section>
            <h2>Our Mission</h2>
            <p>Sihati empowers individuals to better understand their health by making medical documents accessible and comprehensible. We use advanced AI technology to analyze your health documents and provide clear, understandable summaries.</p>
          </section>

          <section>
            <h2>What We Do</h2>
            <div class="features-grid">
              <div class="feature">
                <mat-icon>description</mat-icon>
                <h3>Document Analysis</h3>
                <p>Upload your medical documents and receive AI-powered analysis with clear explanations.</p>
              </div>
              <div class="feature">
                <mat-icon>analytics</mat-icon>
                <h3>Health Tracking</h3>
                <p>Track your health metrics over time and visualize trends in your health data.</p>
              </div>
              <div class="feature">
                <mat-icon>translate</mat-icon>
                <h3>Plain Language</h3>
                <p>Complex medical terminology translated into easy-to-understand language.</p>
              </div>
              <div class="feature">
                <mat-icon>lock</mat-icon>
                <h3>Privacy First</h3>
                <p>Your health data is encrypted and protected with industry-standard security.</p>
              </div>
            </div>
          </section>

          <section class="disclaimer-section">
            <mat-icon>warning</mat-icon>
            <div>
              <h2>Important Notice</h2>
              <p>Sihati is designed to help you understand your health documents better, but it is <strong>not a substitute for professional medical advice</strong>. Always consult with qualified healthcare providers for medical decisions.</p>
            </div>
          </section>

          <section>
            <h2>Technology</h2>
            <p>Sihati is built with modern technologies including Angular, Spring Boot, and advanced AI models for document analysis. Our platform is designed for security, scalability, and ease of use.</p>
          </section>

          <section>
            <h2>Contact</h2>
            <p>Have questions or feedback? Reach out to us at contact&#64;sihati.com</p>
          </section>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [`
    .about-container {
      padding: 24px;
      max-width: 900px;
      margin: 0 auto;
    }

    .hero-section {
      text-align: center;
      padding: 48px 24px;
      margin-bottom: 24px;

      .hero-icon {
        font-size: 72px;
        width: 72px;
        height: 72px;
        color: #4caf50;
        margin-bottom: 16px;
      }

      h1 {
        font-size: 36px;
        font-weight: 500;
        margin: 0 0 8px;
        color: #1a1a2e;
      }

      .tagline {
        font-size: 18px;
        color: #666;
        margin: 0;
      }
    }

    section {
      margin-bottom: 32px;

      h2 {
        font-size: 20px;
        font-weight: 500;
        margin: 0 0 16px;
        color: #333;
      }

      p {
        margin: 0;
        line-height: 1.7;
        color: #555;
      }
    }

    .features-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
      gap: 24px;
      margin-top: 16px;

      .feature {
        text-align: center;
        padding: 24px 16px;
        background: #f5f5f5;
        border-radius: 8px;

        mat-icon {
          font-size: 36px;
          width: 36px;
          height: 36px;
          color: #1976d2;
          margin-bottom: 12px;
        }

        h3 {
          font-size: 16px;
          font-weight: 500;
          margin: 0 0 8px;
          color: #333;
        }

        p {
          font-size: 14px;
          margin: 0;
        }
      }
    }

    .disclaimer-section {
      display: flex;
      gap: 16px;
      padding: 20px;
      background: #fff3e0;
      border-radius: 8px;
      border-left: 4px solid #ff9800;

      mat-icon {
        color: #ff9800;
        font-size: 32px;
        width: 32px;
        height: 32px;
        flex-shrink: 0;
      }

      h2 {
        color: #e65100;
      }
    }
  `]
})
export class AboutComponent {}
