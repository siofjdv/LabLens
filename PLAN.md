# LabLens — App Plan

## 1. App Overview

LabLens is a mobile research search app for chemistry and physics students and researchers. It lets users search multiple academic databases and scientific data sources simultaneously from a single interface, returning ranked, filterable results without the need to visit each source separately. The goal is to reduce the time spent finding relevant papers and material data so users can focus on their actual research.

---

## 2. Key Screens / Views

### Home / Search Screen
The main entry point. Contains a search bar where the user types a query (e.g., a compound name, concept, or research question). Below the search bar are quick filter toggles for source type (journals, preprints, databases) and subdiscipline (e.g., organic chemistry, condensed matter). Tapping Search sends the query and navigates to the Results screen.

### Results Screen
Displays a unified list of results pulled from all active sources, sorted by relevance. Each result card shows the title, source (e.g., arXiv, PubMed), publication date, and a short abstract snippet. Users can tap a result to open the Detail screen, or long-press to select it for comparison. A filter/sort bar at the top lets users refine by date, source, or open-access status.

### Detail Screen
Shows the full metadata for a selected paper or material entry: title, authors, abstract, publication date, source, and a link to the original URL. Includes a "Save" button to add it to the user's saved items.

### Compare Screen
Accessible after selecting two or more results from the Results screen. Displays a side-by-side table of key fields (title, source, date, key properties or methodology notes) to help the user quickly evaluate which sources are most relevant to their needs.

### Saved Items Screen
A personal library of results the user has saved across sessions. Items can be organized, revisited, or removed. Accessible from the bottom navigation bar at any time.

### Settings Screen
Lets the user choose which sources to include in searches, set a default subdiscipline filter, and clear saved data.

---

## 3. Core Features

- **Unified search** across arXiv, PubMed, and the Materials Project simultaneously
- **Relevance-ranked results** combining recency and query match
- **Source and discipline filters** to narrow results quickly
- **Side-by-side comparison** of selected results in a table view
- **Save results** to a local personal library for later reference
- **Direct links** to original papers and data entries

---

## 4. Data

### What the app stores locally (on the device):
- Saved results (title, source, URL, abstract snippet, date saved)
- User preferences (selected sources, default filters)
- Recent search history (last 10–20 queries)

### What is NOT stored locally:
- Full paper content or PDFs (users are linked to the original source)
- Live search results (fetched fresh each time from APIs)

### Storage method:
Local device storage using a simple database (SQLite via Room library on Android), requiring no account or login.

---

## 5. External Dependencies

| Service | Purpose | Cost | Docs |
|---|---|---|---|
| **arXiv API** | Search physics and chemistry preprints | Free, no key required | https://arxiv.org/help/api |
| **PubMed / NCBI E-utilities API** | Search biomedical and chemistry journals | Free, free API key | https://www.ncbi.nlm.nih.gov/home/develop/api/ |
| **Materials Project API** | Search material properties and datasets | Free, free API key | https://next-gen.materialsproject.org/api |
| **Android Studio + Emulator** | Development and testing environment | Free | https://developer.android.com/studio |

### Notes:
- No backend server is required for the MVP — all API calls are made directly from the app
- No user accounts or authentication needed for the MVP
- All three APIs have generous free tiers suitable for personal and student use