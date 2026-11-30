# Lesson 27 — End-to-end verification matrix

Record PASS/FAIL/NOT RUN, date, and evidence (test report / screenshot / request ID). Do not mark items PASS unless actually verified.

| ID | Role / area | Action | Expected result | Automated? | Result |
|---|---|---|---|---|---|
| A1 | Anonymous | GET `/api/jobs` | 200 JSON array | Via job creation flow | NOT RUN |
| A2 | Anonymous | GET `/api/officer/dashboard` | 401 | No, manual | NOT RUN |
| O1 | Officer | Login, create company | 200 login, 201 company | Yes | NOT RUN |
| O2 | Officer | Create recruiter for company | 201, recruiter association | Yes | NOT RUN |
| O3 | Officer | Create drive; link matching job | 201 and linked job visible | Yes (link creation) | NOT RUN |
| O4 | Officer | Dashboard after application | Application count increased | Yes | NOT RUN |
| R1 | Recruiter | Login, create job | 200 login, 201 job | Yes | NOT RUN |
| R2 | Recruiter | View applicant, shortlist | APPLIED → SHORTLISTED | Yes | NOT RUN |
| R3 | Recruiter | Schedule round 1 | 201; status SCHEDULED | Yes | NOT RUN |
| R4 | Recruiter | Record outcome for future meeting | 409; not allowed yet | Yes | NOT RUN |
| R5 | Recruiter | Select applicant before passing rounds | 409 | Yes | NOT RUN |
| S1 | Student | Register, login | STUDENT JWT | Yes | NOT RUN |
| S2 | Student | Save academic profile | 201, persisted profile | Yes | NOT RUN |
| S3 | Student | Check eligible OPEN job | eligible=true | Yes | NOT RUN |
| S4 | Student | Apply, apply again | 201 then 409 duplicate | Yes | NOT RUN |
| S5 | Student | View own applications and interviews | Correct entries visible | Yes | NOT RUN |
| X1 | Role access | Student uses officer/recruiter APIs | 403 | Yes | NOT RUN |
| X2 | Role access | Recruiter creates officer company | 403 | Yes | NOT RUN |
| M1 | UI | Run React frontend tests | all test cases pass | Existing Vitest | NOT RUN |
| M2 | UI | Upload real PDF; download it privately | Valid upload, ownership enforced | Manual | NOT RUN |
| M3 | UI | Browser workflow on React frontend | Correct UI states and navigation | Manual | NOT RUN |
| M4 | Operations | Docker Compose stack, database migrations | Healthy services, V1/V2 applied | Existing CI smoke | NOT RUN |
| M5 | Operations | Security, monitoring, logging | Expected endpoints private | Manual | NOT RUN |

Notes: An HTTP 401/403/409 is not necessarily a bug if it is the expected access-control or validation response. The integration test doesn't directly use the browser. No results are pre-marked as passing.
