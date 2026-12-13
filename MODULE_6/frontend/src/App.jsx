import { useEffect, useMemo, useState } from 'react'
import { onAuthStateChanged, createUserWithEmailAndPassword, signInWithEmailAndPassword, signOut, updateProfile } from 'firebase/auth'
import { Search, BriefcaseBusiness, Bookmark, UserRound, LogOut, Plus, MapPin, Clock3, X, Menu, GraduationCap, Building2, LayoutDashboard } from 'lucide-react'
import { auth, firebaseConfigured } from './firebase'
import { api } from './api'

const sampleJobs = [
 {id:'sample-1',title:'Frontend Developer Intern',company:'PixelWorks',location:'Remote',type:'Internship',category:'Technology',description:'Build responsive user interfaces with React and collaborate with designers.',requirements:['HTML, CSS and JavaScript fundamentals','React basics','Git familiarity'],salary:'₹12,000–₹18,000 / month'},
 {id:'sample-2',title:'Python Developer Intern',company:'DataNest',location:'Coimbatore, India',type:'Internship',category:'Technology',description:'Assist with Python APIs, automation and data processing tasks.',requirements:['Python fundamentals','REST API basics','Problem-solving'],salary:'₹10,000–₹15,000 / month'},
 {id:'sample-3',title:'Junior Data Analyst',company:'Insight Labs',location:'Bengaluru, India',type:'Full Time',category:'Data Science',description:'Prepare datasets, build reports and communicate insights to stakeholders.',requirements:['SQL','Excel or spreadsheets','Python is a plus'],salary:'₹4–6 LPA'},
 {id:'sample-4',title:'UI/UX Design Intern',company:'Northstar Studio',location:'Remote',type:'Internship',category:'Design',description:'Support wireframing, prototyping and usability reviews.',requirements:['Figma','Visual design fundamentals','Portfolio'],salary:'₹8,000–₹12,000 / month'},
 {id:'sample-5',title:'Backend Developer',company:'CloudBridge',location:'Chennai, India',type:'Full Time',category:'Technology',description:'Develop and maintain backend services and APIs.',requirements:['Python or Java','Databases','API development'],salary:'₹5–8 LPA'},
 {id:'sample-6',title:'Marketing Associate',company:'BrightReach',location:'Hybrid',type:'Part Time',category:'Marketing',description:'Help coordinate campaigns, content and performance reporting.',requirements:['Communication','Content writing','Basic analytics'],salary:'₹8,000–₹12,000 / month'},
]

export default function App() {
 const [user,setUser]=useState(null), [profile,setProfile]=useState(null), [jobs,setJobs]=useState([]), [bookmarks,setBookmarks]=useState([]), [applications,setApplications]=useState([])
 const [query,setQuery]=useState(''), [type,setType]=useState('All'), [category,setCategory]=useState('All'), [page,setPage]=useState('jobs')
 const [modal,setModal]=useState(null), [notice,setNotice]=useState(''), [busy,setBusy]=useState(false), [mobileMenu,setMobileMenu]=useState(false)
 const [authMode,setAuthMode]=useState('login'), [authForm,setAuthForm]=useState({name:'',email:'',password:''})
 const [jobForm,setJobForm]=useState({title:'',company:'',location:'',type:'Internship',category:'Technology',description:'',salary:''})
 const isAdmin=Boolean(user?.admin)

 useEffect(()=> {
   if (!auth) return
   return onAuthStateChanged(auth, async current => {
     setUser(current)
     if (current) {
       try {
         const tokenResult=await current.getIdTokenResult()
         setUser({...current,admin:Boolean(tokenResult.claims.admin)})
       } catch {}
     }
   })
 },[])
 useEffect(()=>{loadJobs()},[])
 useEffect(()=>{if(user) loadPrivateData(); else {setProfile(null);setBookmarks([]);setApplications([])}},[user?.uid])
 async function loadJobs(){
   try { const data=await api('/api/jobs'); setJobs(data) }
   catch { setJobs(sampleJobs) }
 }
 async function loadPrivateData(){
   try {
     const [p,b,a]=await Promise.all([api('/api/me'),api('/api/bookmarks'),api('/api/applications')])
     setProfile(p);setBookmarks(b.map(x=>x.job_id));setApplications(a)
   } catch(e){setNotice(e.message)}
 }
 const filtered=useMemo(()=>jobs.filter(j=>{
   const hay=`${j.title} ${j.company} ${j.location} ${j.category}`.toLowerCase()
   return hay.includes(query.toLowerCase())&&(type==='All'||j.type===type)&&(category==='All'||j.category===category)
 }),[jobs,query,type,category])
 function flash(msg){setNotice(msg);setTimeout(()=>setNotice(''),3500)}
 async function submitAuth(e){
   e.preventDefault(); if(!auth){flash('Configure Firebase in frontend/.env first.');return}
   setBusy(true)
   try {
     if(authMode==='register'){
       const cred=await createUserWithEmailAndPassword(auth,authForm.email,authForm.password)
       await updateProfile(cred.user,{displayName:authForm.name})
       await api('/api/me',{method:'PUT',body:JSON.stringify({name:authForm.name,email:authForm.email})})
       flash('Account created successfully.')
     } else {await signInWithEmailAndPassword(auth,authForm.email,authForm.password);flash('Welcome back.')}
     setModal(null);setAuthForm({name:'',email:'',password:''})
   } catch(e){flash(e.message)} finally{setBusy(false)}
 }
 async function toggleBookmark(job){
   if(!user){flash('Please sign in to save jobs.');return}
   try {
     if(bookmarks.includes(job.id)){await api(`/api/bookmarks/${job.id}`,{method:'DELETE'});setBookmarks(v=>v.filter(id=>id!==job.id))}
     else {await api(`/api/bookmarks/${job.id}`,{method:'POST'});setBookmarks(v=>[...v,job.id])}
   } catch(e){flash(e.message)}
 }
 async function apply(job){
   if(!user){flash('Please sign in before applying.');return}
   try {await api('/api/applications',{method:'POST',body:JSON.stringify({job_id:job.id})});await loadPrivateData();setModal(null);flash('Application submitted.')}
   catch(e){flash(e.message)}
 }
 async function saveProfile(e){
   e.preventDefault()
   try {const p=await api('/api/me',{method:'PUT',body:JSON.stringify(profile)});setProfile(p);setModal(null);flash('Profile updated.')}
   catch(e){flash(e.message)}
 }
 async function saveJob(e){
   e.preventDefault()
   try {
     const method=modal?.job?'PUT':'POST', path=modal?.job?`/api/jobs/${modal.job.id}`:'/api/jobs'
     await api(path,{method,body:JSON.stringify(jobForm)});await loadJobs();setModal(null);flash('Job listing saved.')
   } catch(e){flash(e.message)}
 }
 function openJobForm(job=null){setJobForm(job?{...job}: {title:'',company:'',location:'',type:'Internship',category:'Technology',description:'',salary:''});setModal({kind:'jobform',job})}
 const categories=['All','Technology','Data Science','Design','Marketing']
 return <div className="app">
  <header className="topbar"><a className="brand" href="#" onClick={()=>setPage('jobs')}><span className="brand-icon"><BriefcaseBusiness size={21}/></span>Career<span>Connect</span></a>
   <button className="mobile-toggle" onClick={()=>setMobileMenu(!mobileMenu)}><Menu/></button>
   <nav className={mobileMenu?'nav open':'nav'}>
    <button className={page==='jobs'?'active':''} onClick={()=>{setPage('jobs');setMobileMenu(false)}}>Find Jobs</button>
    {user&&<><button className={page==='bookmarks'?'active':''} onClick={()=>setPage('bookmarks')}>Bookmarks</button><button className={page==='applications'?'active':''} onClick={()=>setPage('applications')}>My Applications</button><button className={page==='profile'?'active':''} onClick={()=>setPage('profile')}>Profile</button></>}
    {isAdmin&&<button onClick={()=>setPage('admin')}>Admin</button>}
   </nav>
   <div className="account">{user?<><span className="user-label">{user.displayName||user.email}</span><button className="icon-btn" title="Sign out" onClick={()=>signOut(auth)}><LogOut size={18}/></button></>:<button className="btn btn-dark" onClick={()=>{setAuthMode('login');setModal({kind:'auth'})}}>Sign in</button>}</div>
  </header>
  <main>
   {page==='jobs'&&<><section className="hero"><div className="hero-copy"><span className="eyebrow">YOUR NEXT CHAPTER STARTS HERE</span><h1>Find work that moves <em>you forward.</em></h1><p>Discover internships and jobs that match your skills, interests and ambitions.</p><div className="searchbar"><Search/><input value={query} onChange={e=>setQuery(e.target.value)} placeholder="Role, company, skill or location"/><button onClick={()=>document.getElementById('job-list')?.scrollIntoView({behavior:'smooth'})}>Search jobs</button></div><div className="hero-meta"><span><BriefcaseBusiness size={15}/> Curated opportunities</span><span><GraduationCap size={16}/> Student-friendly</span></div></div><div className="hero-art"><div className="art-card"><div className="art-top"><span className="art-dot"></span><span className="art-dot"></span><span className="art-dot"></span></div><div className="art-avatar">CC</div><div className="art-line wide"></div><div className="art-line"></div><div className="art-tags"><i></i><i></i><i></i></div><div className="art-success">✓ Opportunity unlocked</div></div></div></section>
   <section className="stats"><div><strong>{jobs.length}+</strong><span>Opportunities listed</span></div><div><strong>4</strong><span>Career categories</span></div><div><strong>1 goal</strong><span>Your next opportunity</span></div></section>
   <section className="listing-section" id="job-list"><div className="section-heading"><div><span className="eyebrow">EXPLORE OPPORTUNITIES</span><h2>Find your fit</h2><p>Explore roles selected to help you take the next step.</p></div><span className="result-count">{filtered.length} results</span></div>
    <div className="filters"><div className="filter-types">{['All','Internship','Full Time','Part Time'].map(t=><button key={t} className={type===t?'selected':''} onClick={()=>setType(t)}>{t}</button>)}</div><select value={category} onChange={e=>setCategory(e.target.value)}>{categories.map(c=><option key={c}>{c}</option>)}</select></div>
    <div className="job-grid">{filtered.map(job=><JobCard key={job.id} job={job} saved={bookmarks.includes(job.id)} onSave={()=>toggleBookmark(job)} onOpen={()=>setModal({kind:'details',job})}/>)}</div>
    {!filtered.length&&<div className="empty"><Search size={30}/><h3>No matching opportunities</h3><p>Try another search term or clear a filter.</p><button className="btn btn-outline" onClick={()=>{setQuery('');setType('All');setCategory('All')}}>Clear filters</button></div>}
   </section></>}
   {page==='bookmarks'&&<section className="page-section"><PageTitle eyebrow="YOUR SHORTLIST" title="Saved jobs" subtitle="Opportunities you want to come back to."/><div className="job-grid">{jobs.filter(j=>bookmarks.includes(j.id)).map(j=><JobCard key={j.id} job={j} saved onSave={()=>toggleBookmark(j)} onOpen={()=>setModal({kind:'details',job:j})}/>)}</div>{!bookmarks.length&&<Empty title="No saved jobs yet" text="Save interesting opportunities and they will appear here."/ >}</section>}
   {page==='applications'&&<section className="page-section"><PageTitle eyebrow="YOUR PROGRESS" title="My applications" subtitle="Keep track of the opportunities you have applied for."/><div className="application-list">{applications.map(a=><div className="application-row" key={a.id}><div className="company-mark"><Building2/></div><div className="application-info"><b>{a.job_title||'Job application'}</b><span>{a.company||'Company'} · Applied {a.applied_at?new Date(a.applied_at).toLocaleDateString():'recently'}</span></div><span className="status">{a.status||'Submitted'}</span></div>)}</div>{!applications.length&&<Empty title="No applications yet" text="Apply to a job to start tracking your progress."/ >}</section>}
   {page==='profile'&&<section className="page-section"><PageTitle eyebrow="YOUR ACCOUNT" title="Profile" subtitle="Keep your information up to date."/><form className="profile-form" onSubmit={saveProfile}><label>Full name<input value={profile?.name||user?.displayName||''} onChange={e=>setProfile({...profile,name:e.target.value})}/></label><label>Email<input value={profile?.email||user?.email||''} disabled/></label><label>Phone<input value={profile?.phone||''} onChange={e=>setProfile({...profile,phone:e.target.value})}/></label><label>Skills<input value={profile?.skills||''} onChange={e=>setProfile({...profile,skills:e.target.value})} placeholder="Python, Java, React"/></label><label>About<textarea value={profile?.about||''} onChange={e=>setProfile({...profile,about:e.target.value})}/></label><button className="btn btn-primary">Save profile</button></form></section>}
   {page==='admin'&&<section className="page-section"><PageTitle eyebrow="ADMINISTRATION" title="Manage opportunities" subtitle="Create and maintain job listings."/><button className="btn btn-primary" onClick={()=>openJobForm()}><Plus size={17}/> Add a job</button><div className="admin-list">{jobs.map(j=><div className="admin-row" key={j.id}><div><b>{j.title}</b><span>{j.company} · {j.location}</span></div><div className="row-actions"><button className="btn btn-outline" onClick={()=>openJobForm(j)}>Edit</button><button className="btn btn-danger" onClick={async()=>{if(confirm('Delete this listing?')){try{await api(`/api/jobs/${j.id}`,{method:'DELETE'});loadJobs()}catch(e){flash(e.message)}}}}>Delete</button></div></div>)}</div></section>}
  </main>
  <footer><a className="brand footer-brand" href="#"><span className="brand-icon"><BriefcaseBusiness size={18}/></span>Career<span>Connect</span></a><span>Connecting ambition with opportunity.</span><small>Sample listings are illustrative and are not verified vacancies.</small></footer>
  {!firebaseConfigured&&<div className="config-banner">Firebase is not configured yet. Add your Firebase web settings to <code>frontend/.env</code> to enable account features.</div>}
  {notice&&<div className="toast">{notice}<button onClick={()=>setNotice('')}><X size={15}/></button></div>}
  {modal&&<div className="overlay" onMouseDown={e=>{if(e.target===e.currentTarget)setModal(null)}}><div className="modal">
   <button className="modal-close" onClick={()=>setModal(null)}><X/></button>
   {modal.kind==='auth'&&<><span className="eyebrow">WELCOME TO CAREERCONNECT</span><h2>{authMode==='login'?'Sign in':'Create your account'}</h2><p className="muted">Use your account to save jobs and track applications.</p><form onSubmit={submitAuth} className="modal-form">{authMode==='register'&&<label>Full name<input required value={authForm.name} onChange={e=>setAuthForm({...authForm,name:e.target.value})}/></label>}<label>Email<input type="email" required value={authForm.email} onChange={e=>setAuthForm({...authForm,email:e.target.value})}/></label><label>Password<input type="password" minLength="6" required value={authForm.password} onChange={e=>setAuthForm({...authForm,password:e.target.value})}/></label><button disabled={busy} className="btn btn-primary full">{busy?'Please wait…':authMode==='login'?'Sign in':'Create account'}</button></form><p className="switch-auth">{authMode==='login'?"Don't have an account?":"Already registered?"} <button onClick={()=>setAuthMode(authMode==='login'?'register':'login')}>{authMode==='login'?'Register':'Sign in'}</button></p></>}
   {modal.kind==='details'&&<><span className="pill">{modal.job.type}</span><h2>{modal.job.title}</h2><p className="company-line">{modal.job.company} · {modal.job.location}</p><p>{modal.job.description}</p><h4>Requirements</h4><ul className="requirements">{(modal.job.requirements||[]).map(r=><li key={r}>{r}</li>)}</ul><p className="salary">{modal.job.salary||'Compensation discussed during selection'}</p><div className="modal-actions"><button className="btn btn-outline" onClick={()=>toggleBookmark(modal.job)}><Bookmark size={16}/> Save</button><button className="btn btn-primary" onClick={()=>apply(modal.job)}>Apply now</button></div></>}
   {modal.kind==='jobform'&&<><h2>{modal.job?'Edit listing':'Add a job listing'}</h2><form className="modal-form" onSubmit={saveJob}>{[['title','Job title'],['company','Company'],['location','Location'],['salary','Salary / compensation']].map(([k,l])=><label key={k}>{l}<input required value={jobForm[k]||''} onChange={e=>setJobForm({...jobForm,[k]:e.target.value})}/></label>)}<label>Type<select value={jobForm.type} onChange={e=>setJobForm({...jobForm,type:e.target.value})}>{['Internship','Full Time','Part Time'].map(x=><option>{x}</option>)}</select></label><label>Category<select value={jobForm.category} onChange={e=>setJobForm({...jobForm,category:e.target.value})}>{categories.slice(1).map(x=><option>{x}</option>)}</select></label><label>Description<textarea required value={jobForm.description} onChange={e=>setJobForm({...jobForm,description:e.target.value})}/></label><button className="btn btn-primary full">Save listing</button></form></>}
  </div></div>}
 </div>
}
function JobCard({job,saved,onSave,onOpen}){return <article className="job-card"><div className="job-card-top"><div className="company-mark"><Building2/></div><button className={`save-btn ${saved?'saved':''}`} onClick={onSave} title="Save job"><Bookmark size={18} fill={saved?'currentColor':'none'}/></button></div><span className="job-category">{job.category}</span><h3>{job.title}</h3><p className="company-name">{job.company}</p><div className="job-meta"><span><MapPin size={14}/>{job.location}</span><span><Clock3 size={14}/>{job.type}</span></div><div className="job-card-bottom"><b>{job.salary||'Compensation not specified'}</b><button onClick={onOpen}>View details <span>→</span></button></div></article>}
function PageTitle({eyebrow,title,subtitle}){return <div className="section-heading page-title"><div><span className="eyebrow">{eyebrow}</span><h2>{title}</h2><p>{subtitle}</p></div></div>}
function Empty({title,text}){return <div className="empty"><LayoutDashboard size={30}/><h3>{title}</h3><p>{text}</p></div>}
