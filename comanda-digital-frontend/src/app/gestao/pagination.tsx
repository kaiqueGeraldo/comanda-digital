"use client";
import { useEffect, useState } from "react";
import type { Page } from "./model";

export function useStore<T>(path: string, revision: number, enabled=true) {
  const [result,setResult] = useState<{ key:string; data?:T }>();
  const [retry,setRetry] = useState(0);
  const key = path+"#"+revision+"-"+retry;
  useEffect(() => {
    if(!enabled) return;
    const controller = new AbortController();
    async function load() {
      try {
        const response = await fetch("/api/store/"+path,{cache:"no-store",signal:controller.signal});
        if (response.status === 401) return location.replace("/login");
        if (response.status === 403) return location.reload();
        if (!response.ok) throw new Error();
        const data = await response.json();
        if (!controller.signal.aborted) setResult({key,data});
      } catch {
        if (!controller.signal.aborted) setResult({key});
      }
    }
    void load();
    return () => controller.abort();
  },[path,key,enabled]);
  const data = result?.key === key ? result.data : undefined;
  const notice = result?.key !== key ? <p role="status">Carregando…</p> : !data ?
    <div role="alert">Não foi possível carregar os dados. <button type="button" onClick={() => setRetry(retry+1)}>Tentar novamente</button></div> : null;
  return {data,notice};
}

export function Pager({data,setPage}:{data:Page; setPage:(n:number)=>void}) {
  return <div className="actions">
    <button type="button" disabled={!data.page} onClick={() => setPage(data.page-1)}>Anterior</button>
    <span>Página {data.page+1} · {data.totalElements} no total</span>
    <button type="button" disabled={(data.page+1)*data.size>=data.totalElements} onClick={() => setPage(data.page+1)}>Próxima</button>
  </div>;
}
