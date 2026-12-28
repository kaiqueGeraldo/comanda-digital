import { useEffect, useState, type ReactNode } from "react";
import type { Page } from "./model";

type Snapshot<T>={url:string;data?:T;time?:number;error?:string;denied?:boolean;epoch:number};

export function useView<T>(url:string,epoch:number,live=true) {
  const [view,setView]=useState<Snapshot<T>>();
  const [retry,setRetry]=useState(0);
  useEffect(()=>{
    if(!url) return;
    let active=true, running=false, stopped=false;
    const controller=new AbortController();
    async function read() {
      if(running || stopped || document.hidden) return;
      running=true;
      try {
        const response=await fetch("/api"+url,{cache:"no-store",signal:AbortSignal.any([controller.signal,AbortSignal.timeout(12000)])});
        if(!active) return;
        if([401,403].includes(response.status)) {
          stopped=true;
          setView({url,epoch,denied:true,error:"Sessão ou acesso inválido."});
          return;
        }
        if(!response.ok) throw new Error();
        const data=await response.json() as T;
        if(active) setView({url,data,epoch,time:Date.now()});
      } catch {
        if(active) setView(previous=>({...(previous?.url===url?previous:{}),url,epoch,error:"Sem conexão ou leitura indisponível. Dados desatualizados."}));
      } finally { running=false; }
    }
    void read();
    const timer=live?window.setInterval(read,5000):undefined;
    document.addEventListener("visibilitychange",read);
    return ()=>{active=false;controller.abort();clearInterval(timer);document.removeEventListener("visibilitychange",read);};
  },[url,epoch,live,retry]);
  const current=view?.url===url?view:undefined;
  const refresh=()=>setRetry(n=>n+1);
  const notice=current?.denied?<p role="alert">{current.error} <a href="/login">Entrar novamente</a></p>:
    <div className="sync">
      {current?.error?<span role="alert">{current.error}</span>:current?.time?
        <span>Conectado · Última atualização {new Date(current.time).toLocaleTimeString("pt-BR")}</span>:"Carregando…"}
      <button onClick={refresh}>{current?.error?"Tentar novamente":"Atualizar"}</button>
    </div>;
  return {data:current?.data,notice,refresh,fresh:current?.epoch===epoch&&!current.error,time:current?.time};
}

export function Collection<T>({url,epoch,title,render,live=true,grid=false}:{
  url:string;epoch:number;title:string;render:(row:T,time:number)=>ReactNode;live?:boolean;grid?:boolean;
}) {
  const [page,setPage]=useState(0);
  const {data,notice,time}=useView<Page<T>>(url+(url.includes("?")?"&":"?")+"page="+page,epoch,live);
  return <div className="collection">
    <h2>{title}</h2>{notice}
    {data && <>
      {!data.items.length && <p>Nenhum resultado.</p>}
      <div className={grid?"tile-grid":"stack"}>{data.items.map(row=>render(row,time!))}</div>
      {(page>0 || data.totalElements>data.size) && <nav aria-label={"Páginas de "+title}>
        <button disabled={!page} onClick={()=>setPage(page-1)}>Anterior</button>
        Página {page+1}
        <button disabled={(page+1)*data.size>=data.totalElements} onClick={()=>setPage(page+1)}>Próxima</button>
      </nav>}
    </>}
  </div>;
}

export function Tabs({options,value,change}:{options:Record<string,string>;value:string;change:(next:string)=>void}) {
  return <div className="tabs">{Object.entries(options).map(([id,label])=>
    <button key={id} aria-pressed={value===id} onClick={()=>change(id)}>{label}</button>)}</div>;
}
