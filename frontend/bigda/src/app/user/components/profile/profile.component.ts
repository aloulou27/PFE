import { Component, OnInit } from '@angular/core';
import { UserService } from 'src/app/services/user.service';

@Component({
  selector: 'app-profile',
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.css']
})
export class ProfileComponent implements OnInit {
  userInfo: any;
  editableUserInfo = {
    firstName: '',
    lastName: '',
    telephone: '',
    sexe: ''
  };

  constructor(private userService: UserService) {}

  ngOnInit(): void {
    this.userInfo = this.userService.getDecodedToken();
    this.editableUserInfo = {
      firstName: this.userInfo?.given_name || '',
      lastName: this.userInfo?.family_name || '',
      telephone: this.userInfo?.telephone || '',
      sexe: this.userInfo?.sexe || ''
    };
  }

  updateProfile(): void {
    const userId = this.userService.getUserId();
    if (!userId) return;

    this.userService.updateUserAttributes(userId, this.editableUserInfo).subscribe({
      next: () => alert('✅ Profile updated successfully'),
      error: (err) => console.error('Update failed', err)
    });
  }

  logout(): void {
    this.userService.logout();
  }
}

