import { useContext, useEffect, useRef, useState } from "react";
import type { Page } from "./model";
import { affects, ChannelContext, type Change } from "./channel";

type Snapshot<T> = { url: string; data?: T; time?: number; error?: string; denied?: boolean; epoch: number; paused?: Set<string>; pending?: boolean };
type Row = { orderId?: string; itemId?: string; version?: number; items?: Row[] };

function revisions(rows: Row[], known: Map<string,number>) {
  const next = new Map<string,number>();
  for (const row of rows) {
    const id = row.itemId ?? row.orderId;
    if (!id || row.version === undefined) continue;
    if ((known.get(id) ?? -1) > row.version) throw new Error();
    next.set(id,row.version);
  }
  return next;
}

export function useView<T>(url: string, epoch: number, live = true, allPages = false) {
  const channel = useContext(ChannelContext);
  const [view, setView] = useState<Snapshot<T>>();
  const [retry, setRetry] = useState(0);
  const invalid = useRef(true);
  const known = useRef(new Map<string,number>());
  useEffect(() => {
    if (!url || channel?.denied) return;
    invalid.current=true;
    let active = true, running = false, pending = false, failures = 0;
    let controller = new AbortController();
    let batching = false;
    let timer: number | undefined;
    let poll: number | undefined;
    function stop() {
      invalid.current=true;
      clearTimeout(timer);
      clearInterval(poll);
      timer = poll = undefined;
      controller.abort();
      running = pending = false;
    }
    function schedulePoll() {
      if (!live || channel?.connected) {
        clearInterval(poll);
        poll = undefined;
        return;
      }
      if (poll === undefined) poll = window.setInterval(() => {
        if (!running && timer === undefined) void read();
      },5000);
    }
    function invalidate(change?: Change) {
      if (!active || channel?.denied || (change && !affects(url,change))) return;
      if (controller.signal.aborted) controller = new AbortController();
      channel?.pending.add(invalidate);
      invalid.current=true;
      setView(prev => {
        if(prev?.url!==url) return prev;
        const paused=new Set(prev.paused);
        if(change?.type==="CANCELLATION_REQUESTED"&&change.itemId) paused.add(change.itemId);
        return {...prev,pending:true,paused};
      });
      if (!change) schedulePoll();
      if (running) { pending = true; return; }
      if (change && batching) return;
      clearTimeout(timer);
      timer = undefined;
      batching = !!change;
      if (change) timer = window.setTimeout(read,150);
      else void read();
    }
    async function read() {
      batching = false;
      timer = undefined;
      if (!active || running || document.hidden || channel?.denied) return;
      running = true;
      const {signal} = controller;
      try {
        const items: Row[] = [];
        const ids = new Set<string>();
        let total: number | undefined;
        for (let page = 0; active; page++) {
          const path = allPages ? url + (url.includes("?") ? "&" : "?") + "size=100&page=" + page : url;
          const response = await fetch("/api" + path, {
            cache: "no-store",
            signal: AbortSignal.any([signal, AbortSignal.timeout(12000)]),
          });
          if (signal.aborted) return;
          if ([401,403].includes(response.status)) {
            const error = await response.json().catch(()=>null);
            if (signal.aborted) return;
            channel?.deny(response.status,error?.code);
            active = false;
            stop();
            setView({ url, epoch, denied:true, error:"Sessão ou acesso inválido." });
            return;
          }
          if (!response.ok) throw new Error();
          const result = await response.json();
          if (signal.aborted || pending) return;
          if (allPages) {
            const batch = result as Page<Row>;
            if (total !== undefined && total !== batch.totalElements) throw new Error();
            total = batch.totalElements;
            for (const row of batch.items) {
              if (row.orderId && ids.has(row.orderId)) throw new Error();
              if (row.orderId) ids.add(row.orderId);
              items.push(row);
            }
            if (items.length < total && batch.items.length === batch.size) continue;
            if (items.length !== total) throw new Error();
            batch.items = items;
          }
          if (live) known.current = revisions([result,...(result.items ?? [])],known.current);
          failures = 0;
          invalid.current=false;
          setView({url, data:result, epoch, time:Date.now()});
          channel?.reconciled(invalidate);
          break;
        }
      } catch {
        if (!signal.aborted && !pending) {
          invalid.current=true;
          setView(previous => ({
            ...(previous?.url === url ? previous : {}), url, epoch,
            error:"Sem conexão ou leitura indisponível. Dados desatualizados.",
          }));
          timer = window.setTimeout(read, Math.min(channel?.connected ? 30000 : 5000,1000*2**Math.min(failures++,5)));
        }
      } finally {
        if (!signal.aborted) {
          running = false;
          if (pending) { pending = false; void read(); }
        }
      }
    }
    const visible = () => {
      if (document.hidden) stop();
      else if (!channel || !live) invalidate();
    };
    if (live) channel?.listeners.add(invalidate);
    channel?.cancellations.add(stop);
    document.addEventListener("visibilitychange",visible);
    if (!document.hidden) {
      schedulePoll();
      void read();
    }
    return () => {
      active = false;
      stop();
      channel?.listeners.delete(invalidate);
      channel?.pending.delete(invalidate);
      channel?.cancellations.delete(stop);
      document.removeEventListener("visibilitychange",visible);
    };
  }, [url,epoch,live,retry,allPages,channel]);
  const current = view?.url === url ? view : undefined;
  const refresh = () => setRetry((n) => n + 1);
  const notice = current?.denied ? (
    <p role="alert">
      {current.error} <a href="/login">Entrar novamente</a>
    </p>
  ) : current?.error ? (
    <p role="alert">
      {current.error} <button onClick={refresh}>Tentar novamente</button>
    </p>
  ) : !current?.data && url ? (
    <p>Carregando…</p>
  ) : null;
  return {
    isCurrent:()=>!invalid.current&&!channel?.denied&&!document.hidden,
    paused:current?.paused,
    data: current?.data,
    notice,
    refresh,
    error: current?.error,
    fresh: current?.epoch === epoch && !current.error && !current.pending,
    time: current?.time,
  };
}

export function Tabs({
  options,
  value,
  change,
}: {
  options: Record<string, string>;
  value: string;
  change: (next: string) => void;
}) {
  return (
    <div className="tabs">
      {Object.entries(options).map(([id, label]) => (
        <button key={id} aria-pressed={value === id} onClick={() => change(id)}>
          {label}
        </button>
      ))}
    </div>
  );
}
