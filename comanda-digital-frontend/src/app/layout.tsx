import "./style.css";
import type { ReactNode } from "react";

export const metadata = { title: "Comanda Digital" };

export default function Layout({ children }: { children: ReactNode }) {
  return <html lang="pt-BR"><body>
    <main>
      <header>
        <svg width="40" height="40" viewBox="0 0 40 40" aria-hidden="true">
          <rect width="40" height="40" rx="12" fill="#b63b1e"/>
          <path d="M7 26h26M10 23a10 10 0 0 1 20 0ZM18 10h4" fill="none" stroke="#fff" strokeWidth="2.3" strokeLinecap="round"/>
        </svg>
        Comanda Digital
      </header>
      <section>{children}</section>
    </main>
  </body></html>;
}
