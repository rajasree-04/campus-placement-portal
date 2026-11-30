import {useState} from 'react';
export default function OfficerDriveJobsPanel({token}){
 const [driveId,setDriveId]=useState('');const [jobId,setJobId]=useState('');const [links,setLinks]=useState([]);const [message,setMessage]=useState('');const [busy,setBusy]=useState(false);
 async function request(method='GET'){
  if(!driveId)throw new Error('Enter a drive ID');
  const resp=await fetch(`/api/officer/drives/${driveId}/jobs`,{
   method,headers:{Authorization:`Bearer ${token}`,...(method==='POST'?{'Content-Type':'application/json'}:{})},
   ...(method==='POST'?{body:JSON.stringify({jobId:Number(jobId)})}:{})});
  if(!resp.ok)throw new Error(`HTTP ${resp.status}. Check company match and drive status.`);
  return resp.json();
 }
 async function run(method){setBusy(true);setMessage('');try{await request(method);setLinks(await request('GET'));if(method==='POST')setMessage('Job linked to drive.');}
 catch(e){setMessage(e.message);}finally{setBusy(false);}}
 return <section className="officer-management"><h3>Link a job to a placement drive</h3>
 <p>Enter a drive ID and job ID. Both must belong to the same company.</p>
 <div className="management-grid"><label>Drive ID<input type="number" min="1" value={driveId} onChange={e=>setDriveId(e.target.value)}/></label>
 <label>Job ID<input type="number" min="1" value={jobId} onChange={e=>setJobId(e.target.value)}/></label></div>
 <button disabled={busy||!driveId||!jobId} onClick={()=>run('POST')}>Link job</button>
 <button disabled={busy||!driveId} onClick={()=>run('GET')}>View linked jobs</button>
 {message&&<p role="status">{message}</p>}
 <ul>{links.map(l=><li key={l.jobId}>{l.jobTitle} ({l.companyName}) · Job #{l.jobId}</li>)}</ul></section>;
}
