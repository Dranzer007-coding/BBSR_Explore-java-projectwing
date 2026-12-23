/** Smart exploration workflows. Sample recommendation and itinerary results are local demo data. */
document.addEventListener("DOMContentLoaded", () => {
  const recommendResults = document.getElementById("recommendResults");
  const recommendBtn = document.getElementById("recommendBtn");
  const chatForm = document.getElementById("chatForm");
  const chatMessages = document.getElementById("chatMessages");
  const chatStatus = document.getElementById("chatStatus");
  const chatSendBtn = document.getElementById("chatSendBtn");
  const planForm = document.getElementById("planForm");
  const planResults = document.getElementById("planResults");

  // Keep the feature panels usable if Bootstrap's CDN script is unavailable.
  document.querySelectorAll("#smartTabs [data-bs-target]").forEach((tab) => {
    tab.addEventListener("click", () => {
      document.querySelectorAll("#smartTabs [data-bs-target]").forEach((item) => {
        item.classList.remove("active");
        item.setAttribute("aria-selected", "false");
      });
      document.querySelectorAll("#smartExploreSection .tab-pane").forEach((panel) => panel.classList.remove("show", "active"));
      tab.classList.add("active");
      tab.setAttribute("aria-selected", "true");
      const panel = document.querySelector(tab.dataset.bsTarget);
      if (panel) panel.classList.add("show", "active");
    });
  });

  const safe = (value) => UI.escapeHtml(value);
  function placeCard(place, explanation, score) {
    return `<div class="col-md-6 col-lg-4"><article class="smart-place-card h-100 p-3"><div class="d-flex justify-content-between gap-2"><span class="small text-muted">${safe(place.category)}</span><span class="badge text-bg-success">${safe(score)}% match</span></div><h3 class="h5 fw-bold mt-2 mb-1">${safe(place.name)}</h3><p class="small text-muted mb-2">${safe(place.area)}</p><p class="small mb-2">${safe(place.description)}</p><p class="small mb-0"><strong>Why it fits:</strong> ${safe(explanation)}</p><p class="small text-muted mt-2 mb-0">Listed spend: ${place.minBudget === place.maxBudget ? `₹${safe(place.minBudget)}` : `₹${safe(place.minBudget)}–₹${safe(place.maxBudget)}`} per person</p></article></div>`;
  }
  function loadingCards() {
    recommendResults.innerHTML = Array.from({ length: 3 }, () => '<div class="col-md-4"><div class="smart-place-card p-3"><div class="skeleton mb-3" style="height:22px;width:55%"></div><div class="skeleton mb-2" style="height:18px;width:80%"></div><div class="skeleton" style="height:55px"></div></div></div>').join("");
  }
  recommendBtn.addEventListener("click", async () => {
    const mood = document.getElementById("recommendMood").value;
    const budget = document.getElementById("recommendBudget").value;
    const area = document.getElementById("recommendArea").value.trim().toLowerCase();
    loadingCards(); recommendBtn.disabled = true;
    try {
      await new Promise((resolve) => setTimeout(resolve, 450));
      let places = [...MOCK_PLACES];
      if (mood) places = places.filter((p) => p.moodTags.includes(mood));
      if (budget) places = places.filter((p) => p.minBudget <= Number(budget));
      if (area) places = places.filter((p) => p.area.toLowerCase().includes(area));
      if (!places.length) {
        recommendResults.innerHTML = '<div class="col-12"><div class="smart-note"><strong>No sample places match those filters.</strong><p class="mb-0 small">Try another mood, budget, or starting area.</p></div></div>';
        return;
      }
      recommendResults.innerHTML = `<div class="col-12"><p class="small text-muted">Sample shortlist based on your selections. Live personalized ranking depends on the recommendation API.</p></div>` + places.slice(0, 3).map((p, i) => {
        const reason = [mood ? `matches your ${mood} mood` : "fits your broad discovery request", budget ? `listed starting spend is within ₹${budget}` : "listed budget range is shown", area ? `located in ${p.area}` : `rated ${p.rating} from ${p.reviewCount} reviews`].join("; ");
        return placeCard(p, reason, Math.max(72, 94 - i * 7));
      }).join("");
    } catch (error) {
      recommendResults.innerHTML = `<div class="col-12"><div class="alert alert-warning">Could not prepare suggestions. ${safe(error.message)} <button type="button" class="btn btn-sm btn-outline-secondary ms-2" id="retryRecommendations">Try again</button></div></div>`;
      document.getElementById("retryRecommendations")?.addEventListener("click", () => recommendBtn.click());
    } finally { recommendBtn.disabled = false; }
  });

  function addBubble(who, text, places = []) {
    const bubble = document.createElement("div");
    bubble.className = `chat-bubble ${who}`;
    const title = document.createElement("strong"); title.textContent = who === "user" ? "You" : "BBSR guide";
    const body = document.createElement("p"); body.className = "mb-0 mt-1"; body.textContent = text;
    bubble.append(title, body);
    if (places.length) {
      const cards = document.createElement("div"); cards.className = "chat-place-list mt-2";
      places.forEach((place) => {
        if (!place || typeof place.name !== "string" || typeof place.area !== "string") return;
        const card = document.createElement("div"); card.className = "chat-place-card";
        const name = document.createElement("strong"); name.textContent = place.name;
        const detail = document.createElement("span"); detail.textContent = `${place.area} · ${place.category || "Venue"}`;
        card.append(name, detail); cards.append(card);
      });
      if (cards.childElementCount) bubble.append(cards);
    }
    chatMessages.append(bubble); chatMessages.scrollTop = chatMessages.scrollHeight;
  }
  chatForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const input = document.getElementById("chatInput"); const message = input.value.trim();
    if (!message) return;
    addBubble("user", message); input.value = ""; chatSendBtn.disabled = true;
    chatStatus.textContent = "Thinking…"; chatStatus.className = "small mt-2 text-muted";
    const pending = document.createElement("div"); pending.className = "chat-bubble assistant"; pending.textContent = "Looking for ideas…"; chatMessages.append(pending);
    try {
      const result = await ApiClient.chat(message); pending.remove();
      const data = result.data || result;
      addBubble("assistant", data.reply || "I couldn't find a response. Please try again.", data.places || []);
      chatStatus.textContent = data.fallback ? `Using fallback: ${data.fallbackReason || "sample or basic response"}` : "";
      chatStatus.className = `small mt-2 ${data.fallback ? "text-warning-emphasis" : "text-muted"}`;
    } catch (error) {
      pending.remove(); addBubble("assistant", "I couldn't reach the chat service. Please try again in a moment.");
      chatStatus.textContent = error.message || "Chat request failed."; chatStatus.className = "small mt-2 text-danger";
    } finally { chatSendBtn.disabled = false; document.getElementById("chatInput").focus(); }
  });

  planForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const origin = document.getElementById("planOrigin").value.trim();
    const people = Number(document.getElementById("planPeople").value);
    const hours = Number(document.getElementById("planHours").value);
    const budget = Number(document.getElementById("planBudget").value || 0);
    planResults.innerHTML = '<div class="smart-place-card p-3"><div class="skeleton mb-3" style="height:20px;width:45%"></div><div class="skeleton" style="height:70px"></div></div>';
    const candidates = [...MOCK_PLACES].filter((p) => p.minBudget <= budget).slice(0, Math.min(3, Math.max(1, Math.floor(hours / 2))));
    await new Promise((resolve) => setTimeout(resolve, 450));
    if (!candidates.length) {
      planResults.innerHTML = '<div class="smart-note"><strong>No sample itinerary fits this per-person budget.</strong><p class="mb-0 small">Increase the budget or choose a shorter outing. Estimates are not available for every venue.</p></div>';
      return;
    }
    let elapsed = 0;
    const stopMarkup = candidates.map((p, i) => {
      const start = elapsed; elapsed += i ? 75 : 90;
      const hhmm = (mins) => `${String(9 + Math.floor(mins / 60)).padStart(2, "0")}:${String(mins % 60).padStart(2, "0")}`;
      return `<li class="itinerary-stop"><span class="stop-index">${i + 1}</span><div><span class="small text-muted">${hhmm(start)} · ${i ? "~15 min estimated travel" : "Start here"}</span><h3 class="h6 fw-bold mb-1 mt-1">${safe(p.name)}</h3><p class="small text-muted mb-1">${safe(p.area)} · ${safe(p.category)}</p><p class="small mb-0">Visit time: about ${i ? 75 : 90} min · Listed venue spend: ₹${safe(p.minBudget)}–₹${safe(p.maxBudget)} per person</p></div></li>`;
    }).join("");
    const total = candidates.reduce((sum, p) => sum + p.maxBudget, 0);
    planResults.innerHTML = `<div class="smart-note mb-3"><strong>Sample outing from ${safe(origin)} for ${people} ${people === 1 ? "person" : "people"}</strong><p class="small mb-0 mt-1">Demo itinerary using sample listings. Route times and costs are estimates; actual routing and full expense estimates require the itinerary service.</p></div><ol class="itinerary-timeline">${stopMarkup}</ol><div class="border-top pt-3 small"><strong>Estimated listed venue spend:</strong> up to ₹${safe(total)} per person (up to ₹${safe(total * people)} for the group). Travel and food costs are not included.</div>`;
  });
});
