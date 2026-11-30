import { useEffect, useState } from 'react';
const today = new Date().toLocaleDateString('en-CA');
export default function OfficerManagement({ token }) {
 const [companies,setCompanies]=useState([]);
 const [drives,setDrives]=useState([]);
 const [company,setCompany]=useState({companyName:'',industry:'',website:'',description:''});
 const [recruiter,setRecruiter]=useState({companyId:'',fullName:'',email:'',temporaryPassword:''});
 const [drive,setDrive]=useState({companyId:'',driveTitle:'',driveDate:today});
 const [error,setError]=useState(''); const [message,setMessage]=useState(''); const [busy,setBusy]=useState(false);
 async function api(path,method='GET',payload){
  const response=await fetch('/api/officer/'+path,{method,headers:{Authorization:`Bearer ${token}`,...(payload?{'Content-Type':'application/json'}:{})},...(payload?{body:JSON.stringify(payload)}:{})});
  if(!response.ok)throw new Error(`${path}: HTTP ${response.status}`);
  return response.json();
 }
 async function reload(){try{const [c,d]=await Promise.all([api('companies'),api('drives')]);setCompanies(c);setDrives(d);}catch(e){setError(e.message);}}
 useEffect(()=>{reload();},[token]);
 async function submit(event,path,payload,clear){event.preventDefault();setError('');setMessage('');setBusy(true);
  try{await api(path,'POST',payload);setMessage('Saved successfully');clear();await reload();}catch(e){setError(e.message);}finally{setBusy(false);}}
 async function changeStatus(id,status){setBusy(true);setError('');try{await api(`drives/${id}/status`,'PATCH',{status});await reload();}catch(e){setError(e.message);}finally{setBusy(false);}}
 const input=(label,value,onChange,type='text')=><label>{label}<input type={type} value={value} onChange={e=>onChange(e.target.value)} required /></label>;
 const selectCompany=(v,onChange)=><label>Company<select required value={v} onChange={e=>onChange(e.target.value)}><option value="">Select company</option>{companies.map(c=><option key={c.companyId} value={c.companyId}>{c.companyName}</option>)}</select></label>;
 return <section className="officer-management"><h2>Officer management</h2><p>Create companies, provision verified recruiters and schedule placement drives.</p>
 {error&&<p role="alert" className="message error">{error}</p>}{message&&<p role="status">{message}</p>}
 <div className="management-grid">
 <form className="auth-form" onSubmit={e=>submit(e,'companies',company,()=>setCompany({companyName:'',industry:'',website:'',description:''}))}>
 <h3>Register a company</h3>{input('Company name',company.companyName,v=>setCompany(p=>({...p,companyName:v})))}
 {input('Industry',company.industry,v=>setCompany(p=>({...p,industry:v})))}
 <label>Website (optional)<input value={company.website} onChange={e=>setCompany(p=>({...p,website:e.target.value}))}/></label>
 <button disabled={busy}>Create company</button></form>
 <form className="auth-form" onSubmit={e=>submit(e,'recruiters',{...recruiter,companyId:Number(recruiter.companyId)},()=>setRecruiter({companyId:'',fullName:'',email:'',temporaryPassword:''}))}>
 <h3>Provision recruiter</h3>{selectCompany(recruiter.companyId,v=>setRecruiter(p=>({...p,companyId:v})))}
 {input('Full name',recruiter.fullName,v=>setRecruiter(p=>({...p,fullName:v})))}
 {input('Email',recruiter.email,v=>setRecruiter(p=>({...p,email:v})),'email')}
 <label>Temporary password (12+ chars)<input type="password" minLength="12" autoComplete="new-password" value={recruiter.temporaryPassword} onChange={e=>setRecruiter(p=>({...p,temporaryPassword:e.target.value}))} required /></label>
 <button disabled={busy}>Create recruiter</button></form>
 <form className="auth-form" onSubmit={e=>submit(e,'drives',{...drive,companyId:Number(drive.companyId)},()=>setDrive({companyId:'',driveTitle:'',driveDate:today}))}>
 <h3>Schedule a drive</h3>{selectCompany(drive.companyId,v=>setDrive(p=>({...p,companyId:v})))}
 {input('Drive title',drive.driveTitle,v=>setDrive(p=>({...p,driveTitle:v})))}
 {input('Date',drive.driveDate,v=>setDrive(p=>({...p,driveDate:v})),'date')}
 <button disabled={busy}>Create drive</button></form>
 </div><h3>Scheduled drives</h3>{drives.length===0?<p>No placement drives yet.</p>:<ul>{drives.map(d=><li key={d.driveId}><strong>{d.driveTitle}</strong> — {d.companyName} — {d.driveDate} — {d.status}{d.status==='PLANNED'&&<><button disabled={busy} onClick={()=>changeStatus(d.driveId,'ACTIVE')}>Activate</button><button disabled={busy} onClick={()=>changeStatus(d.driveId,'CANCELLED')}>Cancel</button></>}{d.status==='ACTIVE'&&<><button disabled={busy} onClick={()=>changeStatus(d.driveId,'COMPLETED')}>Complete</button><button disabled={busy} onClick={()=>changeStatus(d.driveId,'CANCELLED')}>Cancel</button></>}</li>)}</ul>}
 <p className="auth-note">Development milestone: recruiter temporary passwords are entered by an officer. Do not use real credentials in this demo. Add password reset, audit logs, and verification before deployment.</p></section>;
}
