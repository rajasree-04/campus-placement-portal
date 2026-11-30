# 15-minute orientation checklist (not a guarantee of elapsed setup time)

- [ ] Install/start Docker Desktop (Linux containers/WSL2)
- [ ] Unzip package and open folder containing `compose.yaml`
- [ ] `docker info` works
- [ ] Copy `.env.example` to `.env` and replace all mandatory placeholders with secure distinct random values
- [ ] `docker compose config --quiet` succeeds
- [ ] `docker compose up -d --build` succeeds
- [ ] `docker compose ps` shows db/backend/frontend
- [ ] `curl.exe http://localhost:5173/api/health` reports UP
- [ ] `http://localhost:5173/` opens in browser
- [ ] Provision one-time synthetic OFFICER via START_HERE.md §A6 (fresh demo database only)
- [ ] Create company + recruiter + drive as OFFICER
- [ ] Create job as RECRUITER
- [ ] Register STUDENT, create profile, upload sample PDF and apply
- [ ] Shortlist and schedule interview as RECRUITER
- [ ] Stop with `docker compose down`, **never `down -v` on valued data**

Full instructions and troubleshooting: `START_HERE.md`.
