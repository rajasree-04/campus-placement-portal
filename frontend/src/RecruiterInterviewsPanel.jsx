import { useState } from 'react';
const base = (jobId, applicationId) => `/api/recruiter/jobs/${jobId}/applications/${applicationId}/interviews`;
export default function RecruiterInterviewsPanel({ token }) {
 const [jobId,setJobId]=useState(''); const [applicationId,setApplicationId]=useState('');
 const [roundName,setRoundName]=useState('Technical Round 1');const [scheduledAt,setScheduledAt]=useState('');
 const [mode,setMode]=useState('ONLINE');const [details,setDetails]=useState('');
 const [items,setItems]=useState([]);const [message,setMessage]=useState('');const [busy,setBusy]=useState(false);
 const headers={Authorization:`Bearer ${token}`,'Content-Type':'application/json'};
 async function request(url,method='GET',body){
  const result=await fetch(url,{method,headers,...(body?{body:JSON.stringify(body)}:{})});
  if(!result.ok){let msg=`HTTP ${result.status}`;try{const d=await result.json();msg=d.detail||d.message||msg;}catch{}throw new Error(msg);}
  return result.json();
 }
 async function load(){if(!jobId||!applicationId)return;setBusy(true);try{setItems(await request(base(jobId,applicationId)));setMessage('Rounds refreshed.');}catch(e){setMessage(e.message);}finally{setBusy(false);}}
 async function create(event){event.preventDefault();setBusy(true);try{
  await request(base(jobId,applicationId),'POST',{roundName,scheduledAt,mode,meetingDetails:details});
  setItems(await request(base(jobId,applicationId)));setMessage('Round created.');
 }catch(e){setMessage(e.message);}finally{setBusy(false);}}
 async function mark(row,outcome){setBusy(true);try{
  await request(`${base(jobId,applicationId)}/${row.interviewId}/outcome`,'PATCH',{outcome});
  setItems(await request(base(jobId,applicationId)));setMessage(`Outcome ${outcome} recorded.`);
 }catch(e){setMessage(e.message);}finally{setBusy(false);}}
 async function reschedule(row){
  const value=window.prompt('New date/time in UTC (YYYY-MM-DDTHH:mm):',row.scheduledAt?.slice(0,16)||'');
  if(!value)return;setBusy(true);try{
   await request(`${base(jobId,applicationId)}/${row.interviewId}`,'PUT',{scheduledAt:value,mode:row.mode,meetingDetails:row.meetingDetails});
   setItems(await request(base(jobId,applicationId)));setMessage('Interview rescheduled.');
  }catch(e){setMessage(e.message);}finally{setBusy(false);}
 }
 return <section className="profile-panel"><h3>Multiple interview rounds</h3>
  <p>Round 2 and later can be created only after the previous round is completed and PASSED. All times here are UTC.</p>
  <form className="auth-form" onSubmit={create}>
   <label>Job ID<input required type="number" min="1" value={jobId} onChange={e=>setJobId(e.target.value)}/></label>
   <label>Application ID<input required type="number" min="1" value={applicationId} onChange={e=>setApplicationId(e.target.value)}/></label>
   <button type="button" disabled={busy||!jobId||!applicationId} onClick={load}>Load rounds</button>
   <label>Round name<input required maxLength="100" value={roundName} onChange={e=>setRoundName(e.target.value)}/></label>
   <label>Date and time (UTC)<input required type="datetime-local" value={scheduledAt} onChange={e=>setScheduledAt(e.target.value)}/></label>
   <label>Mode<select value={mode} onChange={e=>setMode(e.target.value)}><option value="ONLINE">Online</option><option value="IN_PERSON">In person</option></select></label>
   <label>Meeting details<input required maxLength="500" value={details} onChange={e=>setDetails(e.target.value)}/></label>
   <button disabled={busy}>Schedule next round</button>
  </form>
  {message&&<p role="status">{message}</p>}
  <ul>{items.map(r=><li key={r.interviewId} style={{marginBottom:16}}>
   <strong>Round {r.roundNumber}: {r.roundName}</strong> — {r.scheduledAt} UTC — {r.status} / {r.outcome}
   {r.status==='SCHEDULED'&&<div style={{display:'flex',gap:8,flexWrap:'wrap'}}>
    <button disabled={busy} onClick={()=>reschedule(r)}>Reschedule</button>
    <button disabled={busy} onClick={()=>mark(r,'PASSED')}>Mark passed</button>
    <button disabled={busy} onClick={()=>mark(r,'FAILED')}>Mark failed</button>
   </div>}
  </li>)}</ul>
 </section>;
}
