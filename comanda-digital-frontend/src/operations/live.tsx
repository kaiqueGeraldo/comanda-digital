import { useEffect, useState } from "react";
import type { Page } from "./model";

type Snapshot<T> = { url: string; data?: T; time?: number; error?: string; denied?: boolean; epoch: number };

export function useView<T>(url: string, epoch: number, live = true, allPages = false) {
  const [view, setView] = useState<Snapshot<T>>();
  const [retry, setRetry] = useState(0);
  useEffect(() => {
    if (!url) return;
    let active = true,
      running = false,
      stopped = false;
    const controller = new AbortController();
    async function read() {
      if (running || stopped || document.hidden) return;
      running = true;
      try {
        const items: unknown[] = [];
        for (let page = 0; active; page++) {
          const path = allPages ? url + (url.includes("?") ? "&" : "?") + "size=100&page=" + page : url;
          const response = await fetch("/api" + path, {
            cache: "no-store",
            signal: AbortSignal.any([controller.signal, AbortSignal.timeout(12000)]),
          });
          if (!active) return;
          if ([401, 403].includes(response.status)) {
            stopped = true;
            setView({ url, epoch, denied: true, error: "Sessão ou acesso inválido." });
            return;
          }
          if (!response.ok) throw new Error();
          const result = await response.json();
          if (!active) return;
          if (allPages) {
            const batch = result as Page<unknown>;
            items.push(...batch.items);
            if (batch.items.length && (page + 1) * batch.size < batch.totalElements) continue;
            batch.items = items;
          }
          setView({ url, data: result, epoch, time: Date.now() });
          break;
        }
      } catch {
        if (active)
          setView((previous) => ({
            ...(previous?.url === url ? previous : {}),
            url,
            epoch,
            error: "Sem conexão ou leitura indisponível. Dados desatualizados.",
          }));
      } finally {
        running = false;
      }
    }
    void read();
    const timer = live ? window.setInterval(read, 5000) : undefined;
    document.addEventListener("visibilitychange", read);
    return () => {
      active = false;
      controller.abort();
      clearInterval(timer);
      document.removeEventListener("visibilitychange", read);
    };
  }, [url, epoch, live, retry, allPages]);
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
    data: current?.data,
    notice,
    refresh,
    error: current?.error,
    fresh: current?.epoch === epoch && !current.error,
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
