import "./shell.css";
import "../operations/operations.css";
import "./style.css";
import { Plus_Jakarta_Sans } from "next/font/google";
import type { ReactNode } from "react";

const jakarta = Plus_Jakarta_Sans({ subsets: ["latin"], display: "swap" });
export const metadata = { title: "Comanda Digital" };

export default function Layout({ children }: { children: ReactNode }) {
  return (
    <html lang="pt-BR">
      <body className={jakarta.className}>
        <main>{children}</main>
      </body>
    </html>
  );
}
