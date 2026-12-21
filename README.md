# Backlog

Personal Gaming Library & Journal. A local-first Progressive Web App built with HTML, CSS, vanilla JavaScript and IndexedDB.

## Run and deploy
Backlog must be served from an HTTPS origin (or localhost for development) for service workers and PWA installation. It is designed for static hosting; no Node.js, npm, local server or desktop installation is required.

### GitHub Pages
1. Open repository Settings.
2. Open **Pages**.
3. Under **Build and deployment**, choose **Deploy from a branch**.
4. Select **main** and **/(root)**, then Save.
5. Wait for deployment and open the published URL in Chrome or Edge. Use the browser's install option on Android or Windows.

Opening `index.html` through `file://` does not enable PWA installation or offline support.

## Data and privacy
Game records and uploaded images are stored in IndexedDB in the browser on the device. The repository and static host serve only application files. Clearing browser site data can erase the library, so export backups regularly. Backups are JSON files and include locally stored images.

## Current implementation
- Game library with statuses, platforms, metadata, artwork and personal notes.
- Search, filters and sorting.
- Game workspace with overview, progress checklists, journal, gallery, maps, price history and timeline.
- Manual collections.
- JSON backup and restore, including image data.
- Dark and light appearance.
- Offline shell caching through a service worker.

## Known limitations
- RAWG metadata integration and automatic price providers are not implemented.
- Journal uses plain text rather than Markdown or rich text.
- Dashboard customization and grid/list switching are not implemented yet.
- Collections are managed through comma-separated names on each game.
- Browser-level functional testing is still required before relying on this application for important data. Export backups regularly.
