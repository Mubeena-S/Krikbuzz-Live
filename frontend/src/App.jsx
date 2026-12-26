import React, {useEffect, useMemo, useRef, useState} from 'react';
const API='http://localhost:8080';
export default function App(){
 const [match,setMatch]=useState({score:'0/0',overs:'0.0',seq:0});
 const lastSeq=useRef(0);
 const [balls,setBalls]=useState([]),[token,setToken]=useState(localStorage.getItem('kb_token')||'');
 const [authMode,setAuthMode]=useState('login'),[name,setName]=useState(''),[email,setEmail]=useState(''),[password,setPassword]=useState('');
 const [chat,setChat]=useState([]),[message,setMessage]=useState(''),[question,setQuestion]=useState(''),[answer,setAnswer]=useState('');
 const [leaderboard,setLeaderboard]=useState([]);
 const [prediction,setPrediction]=useState('India'),[notice,setNotice]=useState('');
 const headers=useMemo(()=>token?{Authorization:`Bearer ${token}`,'Content-Type':'application/json'}:{'Content-Type':'application/json'},[token]);
 async function load(){
  try{
   const [m,b,c,l]=await Promise.all([fetch(`${API}/api/matches/demo/scoreboard`),fetch(`${API}/api/matches/demo/balls?since=0`),fetch(`${API}/api/chat/demo`),fetch(`${API}/api/leaderboard/demo`)]);
   const md=await m.json(),bd=await b.json(),cd=await c.json(),ld=await l.json();setMatch(md);lastSeq.current=Math.max(lastSeq.current,Number(md.seq||0));setBalls(bd.slice(-12));setChat(cd);setLeaderboard(ld);
  }catch{setNotice('Backend connect nahi ho raha. Pehle Spring Boot start karo.');}
 }
 useEffect(()=>{load();const timer=setInterval(load,5000);return()=>clearInterval(timer)},[]);
 useEffect(()=>{
  let ws;
  try{ws=new WebSocket(`ws://localhost:8080/ws?matchId=demo&since=${lastSeq.current}`);
   ws.onmessage=e=>{const event=JSON.parse(e.data);
    if(event.type==='ball' && Number(event.seq)>lastSeq.current){lastSeq.current=Number(event.seq);setBalls(old=>[...old,event].slice(-12));load();}
    if(event.type==='chat'){setChat(old=>old.some(x=>x.id===event.id)?old:[...old,event].slice(-50));}
   };
   ws.onclose=()=>{};
  }catch{}
  return()=>ws?.close();
 },[]);
 async function auth(e){e.preventDefault();const url=authMode==='login'?'/api/auth/login':'/api/auth/signup';const body=authMode==='login'?{email,password}:{name,email,password};
  const r=await fetch(API+url,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(body)});const d=await r.json();
  if(r.ok){setToken(d.token);localStorage.setItem('kb_token',d.token);setNotice('Login successful');}else setNotice(d.message||'Request failed');
 }
 async function sendChat(e){e.preventDefault();const r=await fetch(API+'/api/chat',{method:'POST',headers,body:JSON.stringify({matchId:'demo',message})});const d=await r.json();if(r.ok){setChat(old=>[...old,d]);setMessage('')}else setNotice(d.message||'Chat failed');}
 async function submitPrediction(){const r=await fetch(API+'/api/predictions',{method:'POST',headers,body:JSON.stringify({matchId:'demo',predictedOutcome:prediction})});setNotice(r.ok?'Prediction saved':r.status===401?'Login first':(await r.json()).message||'Prediction failed');}
 async function ask(e){e.preventDefault();const r=await fetch(API+'/api/ask',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({matchId:'demo',question})});const d=await r.json();setAnswer(d.answer);}
 const latest=balls.slice().reverse();
 return <div className="app">
  <header><div className="brand"><span className="logo">K</span><div><b>KRIKBUZZ</b><small>LIVE • EVERY BALL MATTERS</small></div></div><div className="live"><i/> LIVE MATCH</div></header>
  <main>
   <section className="hero"><div className="eyebrow">INTERNATIONAL FRIENDLY · DEMO MATCH</div><div className="teams"><div><span className="flag">🇮🇳</span><b>IND</b><small>India</small></div><div className="versus">VS</div><div><span className="flag">🇦🇺</span><b>AUS</b><small>Australia</small></div></div>
    <div className="scoreline"><strong>{match.score}</strong><span>{match.overs} OVERS</span></div><p className="venue">Krikbuzz Arena · Live demo simulation</p>
   </section>
   {notice&&<div className="notice" onClick={()=>setNotice('')}>{notice} ×</div>}
   <div className="grid">
    <section className="panel feed"><div className="section-title"><h2>Ball-by-ball</h2><span className="pill">LIVE FEED</span></div>
     {latest.length?latest.map((b,i)=><div className="ball" key={b.seq||i}><span className="ballno">{b.over??b.overNumber}.{b.ball??b.ballNumber}</span><b className={b.wicket?'out':b.runs===4||b.runs===6?'boundary':''}>{b.wicket?'W':b.runs}</b><span>{b.commentary}</span></div>):<p className="muted">Waiting for first ball…</p>}
    </section>
    <section className="panel"><div className="section-title"><h2>Predict the winner</h2></div><p className="muted">Choose your match prediction. Points-based fun only.</p><div className="choices"><button className={prediction==='India'?'selected':''} onClick={()=>setPrediction('India')}>🇮🇳 India</button><button className={prediction==='Australia'?'selected':''} onClick={()=>setPrediction('Australia')}>🇦🇺 Australia</button></div><button className="primary" onClick={submitPrediction}>Submit prediction</button></section>
    <section className="panel"><div className="section-title"><h2>Leaderboard</h2><span className="pill">TOP FANS</span></div>{leaderboard.length?leaderboard.slice(0,10).map((p,i)=><div className="ball" key={`${p.userName}-${i}`}><span className="ballno">#{i+1}</span><b>{p.points} pts</b><span>{p.userName} · {p.prediction}</span></div>):<p className="muted">No predictions yet. Be the first to join.</p>}</section>
    <section className="panel"><div className="section-title"><h2>Ask the match</h2><span className="pill ai">AI ASSIST</span></div><form onSubmit={ask}><input value={question} onChange={e=>setQuestion(e.target.value)} placeholder="e.g. How many wickets so far?"/><button className="primary">Ask</button></form>{answer&&<p className="answer">{answer}</p>}<p className="muted tiny">Answers use stored match events. Configure an LLM provider for generative AI.</p></section>
    <section className="panel"><div className="section-title"><h2>Fan chat</h2></div><div className="chatlist">{chat.map(c=><p key={c.id}><b>{c.userName||'Fan'}</b> {c.message}</p>)}</div><form onSubmit={sendChat}><input value={message} onChange={e=>setMessage(e.target.value)} placeholder={token?'Share your thoughts…':'Login to chat'} disabled={!token}/><button className="primary" disabled={!token}>Send</button></form></section>
   </div>
   <section className="panel auth"><div className="section-title"><h2>{token?'You are signed in':'Join Krikbuzz'}</h2>{token?<button className="link" onClick={()=>{setToken('');localStorage.removeItem('kb_token')}}>Log out</button>:<button className="link" onClick={()=>setAuthMode(authMode==='login'?'signup':'login')}>{authMode==='login'?'Create account':'I have an account'}</button>}</div>
    {!token&&<form className="authform" onSubmit={auth}>{authMode==='signup'&&<input value={name} onChange={e=>setName(e.target.value)} placeholder="Your name" required/>}<input type="email" value={email} onChange={e=>setEmail(e.target.value)} placeholder="Email" required/><input type="password" value={password} onChange={e=>setPassword(e.target.value)} placeholder="Password (min 8 characters)" minLength="8" required/><button className="primary">{authMode==='login'?'Login':'Sign up'}</button></form>}
   </section>
   <footer>Krikbuzz Live <span>Built for cricket fans · Demo environment</span></footer>
  </main>
 </div>
}
