# Frontend — BBSR-explore

Frontend web interface for **BBSR-explore**, a city discovery and outing planner for Bhubaneswar, Odisha.

## Current Status
- **Implemented (Issues #14 & #15):** Responsive Bootstrap 5 layout, custom theme, category chips, keyword search, multi-criteria filtering, Trending/Hidden Gems views, quick-view venue details modal, and local favorites persistence.
- **Planned:** Full venue detail and comparison page (Issue #16), authentication and user dashboard (Issue #17).
- **Smart exploration (Issue #31):** Recommendation shortlist, AI chat interface, and Plan My Day itinerary timeline with loading, empty, and error states. The recommendation and itinerary panels currently use clearly labelled sample data because their backend APIs are not present in this checkout. Chat uses sample responses while `ApiClient.USE_MOCK_API` is `true`; when set to `false`, it calls `POST /api/v1/chat` and sends a saved `bbsr_token` if available.

### Smart exploration notes
- Chat message text is inserted as plain text. Venue cards are built from structured venue objects and do not render model-provided HTML.
- Recommendation match percentages are illustrative sample scores, not live engine scores.
- Itinerary travel times and listed venue spend are labelled estimates. Food and travel costs are excluded from the sample spend total.
- Switch `ApiClient.USE_MOCK_API` to `false` to use live place and chat endpoints. Recommendation and itinerary API wiring should follow the contracts delivered by backend issues #23 and #30.

## Directory Structure
```text
frontend/
├── index.html          # Landing page, search bar, filters, and venue discovery grid
├── README.md           # Frontend setup and architecture documentation
├── css/
│   └── style.css       # Custom theme variables, cards, chips, and skeleton animations
├── js/
│   ├── mock-data.js    # Sample Bhubaneswar venues and the 9 official categories
│   ├── ui.js           # Shared UI helpers (XSS escaping, skeletons, empty/error states, toasts)
│   ├── api.js          # REST API client wrapper (/api/v1/*) with mock-mode toggle
│   ├── smart-explore.js # Recommendation, chat, and itinerary workflows
│   └── main.js         # Discovery page controller and event handlers
└── assets/             # Static images and local icons
