import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { ArrowRight, CheckCircle2, Eye, EyeOff, GraduationCap, LockKeyhole, Mail, Sparkles, UserRound } from 'lucide-react';
import api from '../utils/api';
import { validateAuth } from '../utils/validation';

export default function Login({ mode = 'login' }) {
  const register = mode === 'register';
  const { login } = useAuth();
  const navigate = useNavigate();
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [form, setForm] = useState({ fullName: '', email: '', password: '', internId: '', university: '', phone: '' });
  const set = (key, value) => setForm(current => ({ ...current, [key]: value }));

  const submit = async event => {
    event.preventDefault(); setError(''); setSuccess('');
    const errors = validateAuth(form, register);
    setFieldErrors(errors);
    if (Object.keys(errors).length) return;
    setLoading(true);
    if (register) {
      try {
        await api.post('/auth/register', { ...form, role: 'INTERN' });
        setSuccess('Your intern account is ready. Taking you to sign in…');
        setTimeout(() => navigate('/login', { replace: true }), 900);
      } catch (e) { setFieldErrors(e.response?.data?.fieldErrors || {}); setError(e.response?.data?.message || 'We could not create your account.'); }
    } else {
      const result = await login(form.email, form.password);
      if (!result.success) setError(result.error === 'Bad credentials' ? 'Invalid email or password.' : result.error);
    }
    setLoading(false);
  };

  return <main className="auth-page">
    <section className="auth-story">
      <div className="auth-brand"><span><GraduationCap size={24}/></span><strong>InternFlow</strong></div>
      <div className="story-copy"><p className="auth-kicker"><Sparkles size={14}/> BUILT FOR BETTER INTERNSHIPS</p><h1>Where learning<br/>meets <em>momentum.</em></h1><p>One focused workspace for projects, tasks, daily progress, submissions, and meaningful supervisor feedback.</p><div className="story-points"><div><CheckCircle2/><span><strong>Clear priorities</strong><small>Know what matters today</small></span></div><div><CheckCircle2/><span><strong>Visible progress</strong><small>Turn every update into momentum</small></span></div><div><CheckCircle2/><span><strong>Better feedback</strong><small>Review, revise, and grow faster</small></span></div></div></div>
      <div className="story-quote">“Great internships happen when expectations are clear and progress is visible.”</div>
    </section>
    <section className="auth-form-side">
      <div className="auth-card">
        <div className="auth-mobile-brand"><GraduationCap/> InternFlow</div>
        <p className="eyebrow">{register ? 'START YOUR JOURNEY' : 'WELCOME BACK'}</p>
        <h2>{register ? 'Create your account' : 'Sign in to InternFlow'}</h2>
        <p className="auth-subtitle">{register ? 'Join your internship workspace as an intern.' : 'Enter your details to continue to your workspace.'}</p>
        <form onSubmit={submit} className="auth-form">
          {register && <div className="auth-two"><AuthField icon={UserRound} label="Full name" error={fieldErrors.fullName}><input required maxLength={100} value={form.fullName} onChange={e=>set('fullName',e.target.value)} placeholder="Your full name"/></AuthField><AuthField label="Intern ID" error={fieldErrors.internId}><input required minLength={3} maxLength={30} value={form.internId} onChange={e=>set('internId',e.target.value)} placeholder="INT001"/></AuthField></div>}
          <AuthField icon={Mail} label="Email address" error={fieldErrors.email}><input type="email" required maxLength={254} value={form.email} onChange={e=>set('email',e.target.value)} placeholder="name@example.com" autoComplete="email"/></AuthField>
          <AuthField icon={LockKeyhole} label="Password" error={fieldErrors.password} action={<button type="button" onClick={()=>setShowPassword(v=>!v)}>{showPassword?<EyeOff/>:<Eye/>}</button>}><input type={showPassword?'text':'password'} minLength={6} maxLength={72} required value={form.password} onChange={e=>set('password',e.target.value)} placeholder={register?'At least 6 characters':'Enter your password'} autoComplete={register?'new-password':'current-password'}/></AuthField>
          {register && <div className="auth-two"><AuthField label="University" error={fieldErrors.university}><input required minLength={2} maxLength={120} value={form.university} onChange={e=>set('university',e.target.value)} placeholder="Your university"/></AuthField><AuthField label="Phone (optional)" error={fieldErrors.phone}><input maxLength={20} value={form.phone} onChange={e=>set('phone',e.target.value)} placeholder="+94 7X XXX XXXX"/></AuthField></div>}
          {error && <div className="auth-alert error">{error}</div>}{success && <div className="auth-alert success">{success}</div>}
          <button className="auth-submit" disabled={loading}>{loading ? (register?'Creating account…':'Signing in…') : (register?'Create intern account':'Sign in')}<ArrowRight size={18}/></button>
        </form>
        {!register && <div className="demo-accounts"><span>DEMO ACCESS</span><button type="button" onClick={()=>setForm(f=>({...f,email:'admin@gamage.com',password:'admin123'}))}><strong>Supervisor</strong><small>admin@gamage.com</small></button><button type="button" onClick={()=>setForm(f=>({...f,email:'intern@gamage.com',password:'intern123'}))}><strong>Intern</strong><small>intern@gamage.com</small></button></div>}
        <p className="auth-switch">{register?'Already have an account?':'New to InternFlow?'} <Link to={register?'/login':'/register'}>{register?'Sign in':'Create an account'}</Link></p>
      </div>
    </section>
  </main>;
}

function AuthField({ label, icon: Icon, action, error, children }) { return <label className={`auth-field ${error?'has-error':''}`}><span>{label}</span><div>{Icon&&<Icon size={17}/>} {children}{action}</div>{error&&<small className="field-error">{error}</small>}</label> }
