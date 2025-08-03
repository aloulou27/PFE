import { Component } from '@angular/core';
import { UserService } from 'src/app/services/user.service';

@Component({
  selector: 'app-security',
  templateUrl: './security.component.html',
  styleUrls: ['./security.component.css']
})
export class SecurityComponent {
  currentPassword = ''; // pas utilisé ici mais tu peux le vérifier côté frontend
  newPassword = '';
  confirmPassword = '';

  constructor(private userService: UserService) {}

  onChangePassword(): void {
    if (this.newPassword !== this.confirmPassword) {
      alert('❌ New password and confirmation do not match!');
      return;
    }

    const userId = this.userService.getUserId();
    if (!userId) {
      alert('User ID not found!');
      return;
    }

    this.userService.updatePassword(userId, this.newPassword).subscribe({
      next: () => alert('✅ Password updated successfully'),
      error: (err) => {
        console.error('Password update failed', err);
        alert('❌ Failed to update password');
      }
    });
  }
}
