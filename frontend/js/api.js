/**
 * REST API Client for BBSR-explore.
 * Set USE_MOCK_API = false once the Spring Boot backend is running on localhost:8080.
 */
const ApiClient = {
  USE_MOCK_API: true,
  BASE_URL: "http://localhost:8080/api/v1",

  async _simulateDelay(ms = 250) {
    return new Promise((resolve) => setTimeout(resolve, ms));
  },

  async _fetchJson(endpoint, options = {}) {
    const response = await fetch(`${this.BASE_URL}${endpoint}`, {
      headers: { "Content-Type": "application/json", ...(options.headers || {}) },
      ...options
    });
    if (!response.ok) {
      let message = `API Error (${response.status}): ${response.statusText}`;
      try {
        const errBody = await response.json();
        if (errBody && errBody.message) message = errBody.message;
      } catch {
        // Fallback to HTTP status message
      }
      throw new Error(message);
    }
    return response.json();
  },

  /**
   * GET /api/v1/categories
   */
  async getCategories() {
    if (!this.USE_MOCK_API) {
      return this._fetchJson("/categories");
    }
    await this._simulateDelay(120);
    return [...MOCK_CATEGORIES];
  },

  /**
   * GET /api/v1/places with multi-criteria filters
   */
  async getPlaces(filters = {}) {
    if (!this.USE_MOCK_API) {
      const params = new URLSearchParams();
      Object.entries(filters).forEach(([key, val]) => {
        if (
          val !== "" &&
          val !== null &&
          val !== undefined &&
          val !== false &&
          !(val instanceof Set) &&
          !(key === "category" && val === "ALL")
        ) {
          params.append(key, val);
        }
      });
      return this._fetchJson(`/places?${params.toString()}`);
    }

    await this._simulateDelay(260);
    let results = [...MOCK_PLACES];

    if (filters.keyword) {
      const q = filters.keyword.trim().toLowerCase();
      results = results.filter(
        (p) =>
          p.name.toLowerCase().includes(q) ||
          p.area.toLowerCase().includes(q) ||
          p.description.toLowerCase().includes(q) ||
          p.moodTags.some((tag) => tag.toLowerCase().includes(q))
      );
    }

    if (filters.category && filters.category !== "ALL") {
      results = results.filter((p) => p.category === filters.category);
    }

    if (filters.maxBudget !== "" && filters.maxBudget !== undefined) {
      const cap = Number(filters.maxBudget);
      if (!Number.isNaN(cap)) {
        results = results.filter((p) => p.minBudget <= cap);
      }
    }

    if (filters.minRating) {
      results = results.filter((p) => p.rating >= Number(filters.minRating));
    }

    if (filters.maxDistance) {
      results = results.filter((p) => p.straightLineDistanceKm <= Number(filters.maxDistance));
    }

    if (filters.mood) {
      results = results.filter((p) => p.moodTags.includes(filters.mood));
    }

    if (filters.openNow) {
      results = results.filter((p) => p.isOpenNow === true);
    }

    if (filters.onlyTrending) {
      results = results.filter((p) => p.isTrending === true);
    }

    if (filters.onlyHiddenGems) {
      results = results.filter((p) => p.isHiddenGem === true);
    }

    return results;
  },

  /**
   * GET /api/v1/places/{id}
   */
  async getPlaceById(id) {
    if (!this.USE_MOCK_API) {
      return this._fetchJson(`/places/${encodeURIComponent(id)}`);
    }
    await this._simulateDelay(150);
    const place = MOCK_PLACES.find((p) => p.id === Number(id));
    if (!place) throw new Error("Venue not found.");
    return place;
  },

  /**
   * GET /api/v1/places/compare?ids=1,2,3
   */
  async comparePlaces(ids = []) {
    if (!this.USE_MOCK_API) {
      return this._fetchJson(`/places/compare?ids=${ids.join(",")}`);
    }
    await this._simulateDelay(180);
    const idSet = new Set(ids.map(Number));
    return MOCK_PLACES.filter((p) => idSet.has(p.id));
  },

  /** POST /api/v1/chat. The live endpoint requires a valid JWT. */
  async chat(message) {
    if (!this.USE_MOCK_API) {
      const token = localStorage.getItem("bbsr_token");
      return this._fetchJson("/chat", {
        method: "POST",
        headers: token ? { Authorization: `Bearer ${token}` } : {},
        body: JSON.stringify({ message })
      });
    }
    await this._simulateDelay(500);
    const text = message.toLowerCase();
    const candidates = MOCK_PLACES.filter((p) => p.moodTags.some((tag) => text.includes(tag)));
    const picks = (candidates.length ? candidates : MOCK_PLACES.slice(0, 3)).slice(0, 3);
    return { reply: `Here are a few places from the sample Bhubaneswar listings that may fit. Check current hours and prices before you go.`, fallback: true, fallbackReason: "Using local sample venue data", places: picks };
  }
};
