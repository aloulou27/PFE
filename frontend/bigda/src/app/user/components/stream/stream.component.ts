import { Component, OnInit, OnDestroy, ElementRef, ViewChild } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { MatchService } from 'src/app/services/match.service';
import { UserService } from 'src/app/services/user.service';
import { SupersetService } from 'src/app/services/superset.service';
import Hls from 'hls.js';

@Component({
  selector: 'app-stream',
  templateUrl: './stream.component.html',
  styleUrls: ['./stream.component.css'],
})
export class StreamComponent implements OnInit, OnDestroy {
  matchId: string | null = null;
  match: any;
  supersetToken: string = '';
  @ViewChild('videoPlayer') videoPlayer!: ElementRef<HTMLVideoElement>;
  private hls?: Hls;

  constructor(
    private route: ActivatedRoute,
    private matchService: MatchService,
    private userService: UserService,
    private supersetService: SupersetService,

  ) {}

  ngOnInit(): void {
    this.matchId = this.route.snapshot.paramMap.get('id');
    const userId = this.userService.getUserId();

    if (this.matchId && userId) {
      this.matchService.getMatchById(userId, this.matchId).subscribe({
        next: (data: any) => {
          this.match = data;
          this.loadStream();
          this.loadSupersetDashboard();
        },
        error: (err) => console.error('Erreur chargement match', err),
      });
    }
  }

  loadStream() {
    const video = this.videoPlayer.nativeElement;
    const streamUrl = 'http://localhost:8082/hls/stream.m3u8'; // temporairement en dur pour tester

    if (this.hls) {
      this.hls.destroy();
    }

    if (Hls.isSupported()) {
      this.hls = new Hls();
      this.hls.loadSource(streamUrl);
      this.hls.attachMedia(video);
      this.hls.on(Hls.Events.MANIFEST_PARSED, () => {
        video.play();
      });
    } else if (video.canPlayType('application/vnd.apple.mpegurl')) {
      video.src = streamUrl;
      video.addEventListener('loadedmetadata', () => {
        video.play();
      });
    } else {
      console.error('Le navigateur ne supporte pas HLS.');
    }
  }


  loadSupersetDashboard(): void {
    if (!this.match?.topic) return;

    this.supersetService.getSpecificToken(this.match.topic).subscribe({
      next: (token) => {
        this.supersetToken = token;
        this.renderSupersetDashboard(token);
      },
      error: (err) => {
        console.error('Erreur lors de la récupération du token Superset:', err);
      }
    });
  }

  renderSupersetDashboard(token: string) {
    const container = document.getElementById('dashboard-container');
    if (!container) return;

    const dashboardId = 'a88b7df0-c603-4933-92b2-4d6d3f849432';

    (window as any).supersetEmbeddedSdk.embedDashboard({
      id: dashboardId,
      supersetDomain: 'http://4.212.8.238:8088',
      mountPoint: container,
      fetchGuestToken: () => Promise.resolve(token),
      dashboardUiConfig: {
        hideTitle: true,
        hideChartControls: true,
        filters: { expanded: false }
      }
    });
  }

  ngOnDestroy() {
    this.hls?.destroy();
  }
}
