import { useEffect, useMemo, useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { Activity, FolderKanban, CheckCircle2, ClipboardList, Clock3, FileCheck2, GraduationCap, LayoutDashboard, LogOut, Plus, Search, Users } from 'lucide-react';
import api from '../utils/api';

const emptyIntern = { fullName: '', email: '', password: 'Intern@123', role: 'INTERN', phone: '', university: '', internId: '' };
const emptyProject = { name: '', description: '', technologies: '', endDate: '', status: 'PLANNED', assignedInternIds: [] };
const emptyTask = { title: '', description: '', projectId: '', assignedInternId: '', priority: 'MEDIUM', deadline: '' };
const tabs = [['overview', LayoutDashboard], ['interns', Users], ['projects', FolderKanban], ['tasks', ClipboardList], ['submissions', FileCheck2], ['workLogs', Clock3]];
const fmt = value => value ? new Date(value).toLocaleDateString(undefined, { month: 'short', day: 'numeric', year: 'numeric' }) : '—';
const tone = value => ({ COMPLETED:'green', APPROVED:'green', IN_PROGRESS:'blue', SUBMITTED:'purple', PENDING:'amber', TODO:'slate', REVISION_REQUIRED:'red', URGENT:'red', HIGH:'orange', MEDIUM:'blue', LOW:'slate', PLANNED:'slate', ON_HOLD:'amber' }[value] || 'slate');

export default function AdminDashboard() {
  const { user, logout } = useAuth();
  const [tab, setTab] = useState('overview');
  const [data, setData] = useState({ interns: [], projects: [], tasks: [], submissions: [], workLogs: [], summary: {}, activity: [] });
  const [form, setForm] = useState(null);
  const [search, setSearch] = useState('');
  const [notice, setNotice] = useState('');

  const load = async () => {
    try {
      const [interns, projects, tasks, submissions, workLogs, summary, activity] = await Promise.all([
        api.get('/users/interns'), api.get('/projects'), api.get('/tasks'), api.get('/submissions'), api.get('/work-logs'), api.get('/dashboard/summary'), api.get('/dashboard/recent-activity')
      ]);
      setData({ interns: interns.data, projects: projects.data, tasks: tasks.data, submissions: submissions.data, workLogs: workLogs.data, summary: summary.data, activity: activity.data });
    } catch (e) { setNotice(e.response?.data?.message || 'Could not load dashboard data.'); }
  };
  useEffect(() => { load(); }, []);
  const names = useMemo(() => Object.fromEntries(data.interns.map(i => [i.id, i.fullName])), [data.interns]);
  const projects = useMemo(() => Object.fromEntries(data.projects.map(p => [p.id, p.name])), [data.projects]);
  const tasks = useMemo(() => Object.fromEntries(data.tasks.map(t => [t.id, t.title])), [data.tasks]);
  const filteredInterns = data.interns.filter(i => `${i.fullName} ${i.email} ${i.internId}`.toLowerCase().includes(search.toLowerCase()));
  const save = async (type, value) => {
    try {
      if (type === 'intern') await api.post('/users', value);
      if (type === 'project') await api.post('/projects', { ...value, technologies: value.technologies.split(',').map(x => x.trim()).filter(Boolean), endDate: value.endDate ? `${value.endDate}T23:59:59` : null, createdBy: user.userId });
      if (type === 'task') await api.post('/tasks', { ...value, deadline: value.deadline ? `${value.deadline}T23:59:59` : null, createdBy: user.userId, progress: 0, status: 'TODO' });
      setForm(null); setNotice(`${type[0].toUpperCase()+type.slice(1)} created successfully.`); await load();
    } catch (e) { setNotice(e.response?.data?.message || `Unable to create ${type}.`); }
  };
  const review = async (id, status) => {
    const feedback = status === 'REVISION_REQUIRED' ? window.prompt('Revision feedback for the intern:') : window.prompt('Optional approval comment:', '') || '';
    if (status === 'REVISION_REQUIRED' && !feedback) return;
    await api.post(`/submissions/${id}/review`, null, { params: { status, feedback } }); setNotice('Submission reviewed.'); load();
  };
  const feedbackLog = async log => { const supervisorFeedback = window.prompt('Supervisor feedback:', log.supervisorFeedback || ''); if (supervisorFeedback) { await api.put(`/work-logs/${log.id}`, { supervisorFeedback }); load(); } };

  return <div className="app-shell">
    <aside className="sidebar">
      <div className="brand"><span className="brand-icon"><GraduationCap size={22}/></span><div><strong>InternFlow</strong><small>Management Portal</small></div></div>
      <nav>{tabs.map(([id, Icon]) => <button key={id} className={tab===id?'active':''} onClick={()=>setTab(id)}><Icon size={18}/>{id==='workLogs'?'Work logs':id[0].toUpperCase()+id.slice(1)}</button>)}</nav>
      <div className="sidebar-user"><div className="avatar">{user?.fullName?.[0]}</div><div><strong>{user?.fullName}</strong><small>Supervisor</small></div><button onClick={logout} title="Logout"><LogOut size={18}/></button></div>
    </aside>
    <main className="workspace">
      <header className="topbar"><div><p className="eyebrow">SUPERVISOR WORKSPACE</p><h1>{tab==='overview'?'Good day, '+user?.fullName?.split(' ')[0]:tabs.find(x=>x[0]===tab)?.[0].replace('workLogs','Work logs')}</h1></div><div className="live"><span/> Live data</div></header>
      {notice && <div className="notice" onClick={()=>setNotice('')}>{notice}<span>×</span></div>}
      {tab==='overview' && <Overview summary={data.summary} activity={data.activity} tasks={data.tasks} names={names}/>} 
      {tab==='interns' && <section><PageHead title="Intern management" text="Create accounts, search interns, and control access." action={()=>setForm({type:'intern', value:{...emptyIntern}})}/><div className="search"><Search size={17}/><input placeholder="Search name, email or intern ID" value={search} onChange={e=>setSearch(e.target.value)}/></div><Table headers={['Intern','Intern ID','University','Status','Action']}>{filteredInterns.map(i=><tr key={i.id}><td><strong>{i.fullName}</strong><small>{i.email}</small></td><td>{i.internId}</td><td>{i.university||'—'}</td><td><Badge value={i.active?'ACTIVE':'INACTIVE'}/></td><td><button className="link" onClick={async()=>{await api.patch(`/users/${i.id}/toggle-active`);load()}}>{i.active?'Deactivate':'Activate'}</button></td></tr>)}</Table></section>}
      {tab==='projects' && <section><PageHead title="Projects" text="Plan projects and assign your internship team." action={()=>setForm({type:'project',value:{...emptyProject}})}/><div className="card-grid">{data.projects.map(p=><article className="project-card" key={p.id}><div className="row"><Badge value={p.status||'PLANNED'}/><span className="muted">Due {fmt(p.endDate)}</span></div><h3>{p.name}</h3><p>{p.description}</p><div className="chips">{p.technologies?.map(t=><span key={t}>{t}</span>)}</div><footer>{p.assignedInternIds?.length||0} intern(s) assigned</footer></article>)}</div></section>}
      {tab==='tasks' && <section><PageHead title="Task management" text="Assign work, priorities, deadlines, and monitor progress." action={()=>setForm({type:'task',value:{...emptyTask}})}/><Table headers={['Task','Project','Assignee','Priority','Progress','Status']}>{data.tasks.map(t=><tr key={t.id}><td><strong>{t.title}</strong><small>Due {fmt(t.deadline)}</small></td><td>{projects[t.projectId]||'—'}</td><td>{names[t.assignedInternId]||'Unassigned'}</td><td><Badge value={t.priority}/></td><td><Progress value={t.progress}/></td><td><Badge value={t.status}/></td></tr>)}</Table></section>}
      {tab==='submissions' && <section><PageHead title="Submission review" text="Review completed work and keep feedback actionable."/><div className="stack">{data.submissions.map(s=><article className="submission" key={s.id}><div><Badge value={s.status}/><h3>{tasks[s.taskId]||'Task submission'}</h3><p>{names[s.internId]||'Intern'} · Submitted {fmt(s.submittedAt)}</p><p className="notes">{s.completionNotes}</p><div className="links">{s.repositoryLink&&<a href={s.repositoryLink} target="_blank">Repository ↗</a>}{s.documentLink&&<a href={s.documentLink} target="_blank">Document ↗</a>}</div>{s.feedback&&<div className="feedback">“{s.feedback}”</div>}</div>{s.status==='PENDING'&&<div className="actions"><button className="secondary" onClick={()=>review(s.id,'REVISION_REQUIRED')}>Request revision</button><button className="primary" onClick={()=>review(s.id,'APPROVED')}>Approve</button></div>}</article>)}</div></section>}
      {tab==='workLogs' && <section><PageHead title="Daily work logs" text="Review intern progress, blockers, and next-day plans."/><div className="stack">{data.workLogs.map(w=><article className="log-card" key={w.id}><div className="row"><div><h3>{names[w.internId]||'Intern'}</h3><p>{fmt(w.date)} · {w.hoursWorked} hours</p></div><Badge value={w.reviewed?'REVIEWED':'PENDING'}/></div><div className="log-grid"><div><small>COMPLETED</small><p>{w.completedWork||w.description||'—'}</p></div><div><small>IN PROGRESS</small><p>{w.currentWork||'—'}</p></div><div><small>CHALLENGES</small><p>{w.challenges||'None reported'}</p></div><div><small>NEXT PLAN</small><p>{w.nextDayPlan||'—'}</p></div></div>{w.supervisorFeedback&&<div className="feedback">{w.supervisorFeedback}</div>}<button className="link" onClick={()=>feedbackLog(w)}>Add feedback</button></article>)}</div></section>}
      {form && <Modal form={form} setForm={setForm} save={save} interns={data.interns} projects={data.projects}/>} 
    </main>
  </div>;
}

function Overview({summary,activity,tasks,names}) { const stats=[['Active interns',summary.activeInterns,Users,'blue'],['Active projects',summary.activeProjects,FolderKanban,'purple'],['Pending tasks',summary.pendingTasks,ClipboardList,'amber'],['Completed',summary.completedTasks,CheckCircle2,'green'],['Overdue',summary.overdueTasks,Clock3,'red']]; return <><div className="stat-grid">{stats.map(([l,v,I,c])=><article className="stat" key={l}><span className={`stat-icon ${c}`}><I size={21}/></span><div><small>{l}</small><strong>{v||0}</strong></div></article>)}</div><div className="overview-grid"><section className="panel"><div className="panel-head"><div><h2>Task pulse</h2><p>Current delivery status</p></div><Activity size={20}/></div>{tasks.slice(0,5).map(t=><div className="task-line" key={t.id}><div><strong>{t.title}</strong><small>{names[t.assignedInternId]||'Unassigned'}</small></div><Progress value={t.progress}/><Badge value={t.status}/></div>)}</section><section className="panel"><div className="panel-head"><div><h2>Recent activity</h2><p>Latest submission updates</p></div></div>{activity.length?activity.map((a,i)=><div className="activity" key={i}><span><FileCheck2 size={16}/></span><div><strong>{a.message}</strong><small>{a.time?new Date(a.time).toLocaleString():'Just now'}</small></div></div>):<Empty text="Activity appears after the first submission."/>}</section></div></> }
function PageHead({title,text,action}) { return <div className="page-head"><div><h2>{title}</h2><p>{text}</p></div>{action&&<button className="primary" onClick={action}><Plus size={17}/> Create new</button>}</div> }
function Table({headers,children}) { return <div className="table-wrap"><table><thead><tr>{headers.map(h=><th key={h}>{h}</th>)}</tr></thead><tbody>{children}</tbody></table></div> }
function Badge({value}) { return <span className={`badge ${tone(value)}`}>{String(value||'—').replaceAll('_',' ')}</span> }
function Progress({value=0}) { return <div className="progress-cell"><div className="progress"><span style={{width:`${value}%`}}/></div><small>{value}%</small></div> }
function Empty({text}) { return <div className="empty">{text}</div> }
function Modal({form,setForm,save,interns,projects}) { const {type,value}=form; const set=(k,v)=>setForm({...form,value:{...value,[k]:v}}); return <div className="modal-backdrop"><form className="modal" onSubmit={e=>{e.preventDefault();save(type,value)}}><div className="modal-head"><div><p className="eyebrow">NEW RECORD</p><h2>Create {type}</h2></div><button type="button" onClick={()=>setForm(null)}>×</button></div><div className="form-grid">
  {type==='intern'&&<><Field label="Full name"><input required minLength={2} maxLength={100} pattern="[A-Za-z .'-]+" value={value.fullName} onChange={e=>set('fullName',e.target.value)}/></Field><Field label="Email"><input required type="email" maxLength={254} value={value.email} onChange={e=>set('email',e.target.value)}/></Field><Field label="Intern ID"><input required minLength={3} maxLength={30} pattern="[A-Za-z0-9_-]+" value={value.internId} onChange={e=>set('internId',e.target.value)}/></Field><Field label="University"><input required minLength={2} maxLength={120} value={value.university} onChange={e=>set('university',e.target.value)}/></Field><Field label="Phone"><input pattern="\+?[0-9 ()-]{7,20}" maxLength={20} value={value.phone} onChange={e=>set('phone',e.target.value)}/></Field><Field label="Temporary password"><input required type="password" minLength={6} maxLength={72} value={value.password} onChange={e=>set('password',e.target.value)}/></Field></>}
  {type==='project'&&<><Field label="Project name" wide><input required minLength={3} maxLength={120} value={value.name} onChange={e=>set('name',e.target.value)}/></Field><Field label="Description" wide><textarea required minLength={10} maxLength={2000} value={value.description} onChange={e=>set('description',e.target.value)}/></Field><Field label="Technologies (comma separated)"><input maxLength={300} value={value.technologies} onChange={e=>set('technologies',e.target.value)}/></Field><Field label="Deadline"><input required min={new Date().toISOString().slice(0,10)} type="date" value={value.endDate} onChange={e=>set('endDate',e.target.value)}/></Field><Field label="Status"><select value={value.status} onChange={e=>set('status',e.target.value)}><option>PLANNED</option><option>IN_PROGRESS</option><option>ON_HOLD</option><option>COMPLETED</option></select></Field><Field label="Assign interns"><select required multiple value={value.assignedInternIds} onChange={e=>set('assignedInternIds',[...e.target.selectedOptions].map(o=>o.value))}>{interns.filter(i=>i.active).map(i=><option key={i.id} value={i.id}>{i.fullName}</option>)}</select></Field></>}
  {type==='task'&&<><Field label="Task title" wide><input required minLength={3} maxLength={150} value={value.title} onChange={e=>set('title',e.target.value)}/></Field><Field label="Description" wide><textarea required minLength={10} maxLength={3000} value={value.description} onChange={e=>set('description',e.target.value)}/></Field><Field label="Project"><select required value={value.projectId} onChange={e=>setForm({...form,value:{...value,projectId:e.target.value,assignedInternId:''}})}><option value="">Select project</option>{projects.map(p=><option key={p.id} value={p.id}>{p.name}</option>)}</select></Field><Field label="Assign intern"><select required value={value.assignedInternId} onChange={e=>set('assignedInternId',e.target.value)}><option value="">Select intern</option>{interns.filter(i=>i.active && projects.find(p=>p.id===value.projectId)?.assignedInternIds?.includes(i.id)).map(i=><option key={i.id} value={i.id}>{i.fullName}</option>)}</select></Field><Field label="Priority"><select value={value.priority} onChange={e=>set('priority',e.target.value)}><option>LOW</option><option>MEDIUM</option><option>HIGH</option><option>URGENT</option></select></Field><Field label="Deadline"><input required min={new Date().toISOString().slice(0,10)} type="date" value={value.deadline} onChange={e=>set('deadline',e.target.value)}/></Field></>}
  </div><div className="modal-actions"><button type="button" className="secondary" onClick={()=>setForm(null)}>Cancel</button><button className="primary">Create {type}</button></div></form></div> }
function Field({label,wide,children}) { return <label className={wide?'wide':''}><span>{label}</span>{children}</label> }
