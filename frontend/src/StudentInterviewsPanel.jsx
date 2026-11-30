import { useEffect, useState } from 'react';
export default function StudentInterviewsPanel({token}) {
 const [items,setItems]=useState([]);const [message,setMessage]=useState('');const [busy,setBusy]=useState(false);
 async function reload(){setBusy(true);setMessage('');try{
   const res=await fetch('/api/students/me/interviews',{headers:{Authorization:`Bearer ${token}`}});
   if(!res.ok)throw new Error(`HTTP ${res.status}`);
   setItems(await res.json());
  }catch(e){setMessage(e.message);}finally{setBusy(false);}}
 useEffect(()=>{reload();},[token]);
 return <section className="profile-panel"><h3>My interview schedules</h3>
 <p>Times are shown in UTC. Confirm time zones directly with your recruiter before attending.</p>
 <button onClick={reload} disabled={busy}>Refresh interviews</button>
 {message&&<p role="alert">{message}</p>}
 {items.length===0?<p>No interviews scheduled yet.</p>:<ul>{items.map(i=><li key={i.interviewId}>
 <strong>{i.jobTitle}</strong> — Round {i.roundNumber}: {i.roundName} — {i.scheduledAt} UTC — {i.mode} — {i.status} / {i.outcome} — {i.meetingDetails}</li>)}</ul>}</section>;
}
