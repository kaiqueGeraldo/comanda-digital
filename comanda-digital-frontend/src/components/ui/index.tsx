import { CookingPot, Inbox, RefreshCw } from "lucide-react";
import type { ComponentProps, ReactNode } from "react";

export function Brand() {
  return (
    <div className="brand">
      <span>
        <CookingPot size={23} />
      </span>
      Comanda Digital
    </div>
  );
}
export function Button({ className = "", type = "button", ...props }: ComponentProps<"button">) {
  return <button type={type} className={"primary " + className} {...props} />;
}
export function Input(props: ComponentProps<"input">) {
  return <input {...props} />;
}
export function Select(props: ComponentProps<"select">) {
  return <select {...props} />;
}
export function Badge({ state, children }: { state: string; children: ReactNode }) {
  return (
    <span className="badge" data-state={state}>
      {children}
    </span>
  );
}
export function Card({ className = "", ...props }: ComponentProps<"article">) {
  return <article className={"card " + className} {...props} />;
}
export function EmptyState({ children = "Nenhum resultado." }: { children?: ReactNode }) {
  return (
    <div className="empty">
      <Inbox />
      <p>{children}</p>
    </div>
  );
}
export function Toast({ children }: { children: ReactNode }) {
  return (
    <p className="toast" role="status">
      {children}
    </p>
  );
}
export function SyncStatus({ time, failed, refresh }: { time?: number; failed: boolean; refresh: () => void }) {
  const status = failed
    ? "Dados desatualizados"
    : time
      ? "Conectado · Última atualização " + new Date(time).toLocaleTimeString("pt-BR")
      : "Carregando…";
  return (
    <button
      className="sync"
      title={status}
      onClick={refresh}
      aria-label={(failed ? "Tentar novamente" : "Atualizar") + " · " + status}
    >
      <span data-sync={failed ? "failed" : time ? "ok" : "loading"} />
      <RefreshCw size={17} />
      <small>{failed ? "Repetir" : time ? new Date(time).toLocaleTimeString("pt-BR") : "…"}</small>
    </button>
  );
}
