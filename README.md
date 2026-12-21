# Time Bank AI — Testing & Validation Suite

Automated testing repository for **Time Bank AI**, built to verify functional correctness, AI-driven skill/request matching quality, time-credit accounting integrity, and end-to-end API behavior before release.

## What This Repository Covers
- **AI Matching & Prompt Evaluation:** Validates skill-to-need matching accuracy, ranking consistency, fallback handling, and response quality.
- **Time-Credit Ledger Integrity:** Tests credit minting, transfers, escrow/holds, cancellations, double-spend prevention, and balance reconciliation.
- **API & Integration Testing:** Verifies authentication, user/service workflows, error handling, and rate limits.
- **Regression & Edge Cases:** Automated checks for boundary inputs, concurrency, invalid payloads, and regression stability.

## Getting Started
1. Clone the repository:
   git clone <your-repo-url>
2. Install dependencies:
   <your-install-command>
3. Configure test environment variables (`.env.example` → `.env`) without committing secrets.
4. Run the test suite:
   <your-test-command>
