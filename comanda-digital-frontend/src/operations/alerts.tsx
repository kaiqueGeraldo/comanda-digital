import { useContext, useEffect, useRef, useState } from "react";
import { ChannelContext, type Change } from "./channel";
import { Button } from "../components/ui";

export function useAlerts(kitchen: boolean, filter: string) {
  const channel = useContext(ChannelContext);
  const audio = useRef<AudioContext | null>(null);
  const [enabled, enable] = useState(false);
  const [error, warn] = useState("");
  const [marks, mark] = useState(new Map<string,number>());

  function release() {
    const context = audio.current;
    audio.current = null;
    if (context) {
      context.onstatechange = null;
      void context.close().catch(()=>{});
    }
  }

  async function toggle() {
    warn("");
    if (enabled) {
      release();
      enable(false);
      return;
    }
    try {
      const context = audio.current ??= new AudioContext();
      context.onstatechange = () => {
        if (audio.current !== context) return;
        enable(context.state === "running");
        warn(context.state === "running" ? "" : "Som suspenso");
      };
      await context.resume();
      if (audio.current !== context) return;
      if (context.state !== "running") throw new Error();
      enable(true);
    } catch {
      release();
      enable(false);
      warn("Som indisponível");
    }
  }

  useEffect(()=>{
    if (!kitchen || !channel) return;
    const timers = new Set<number>();
    function arrived(change?: Change) {
      if (change?.type !== "ORDER_BATCH_SENT") return;
      const lines = change.items?.filter(row => !filter || row.destination === filter);
      if (!lines?.length) return;
      const until = Date.now()+10000;
      mark(previous => {
        const next = new Map(previous);
        for (const row of lines) next.set(row.itemId, until);
        return next;
      });
      const timer = window.setTimeout(()=>{
        mark(previous => new Map([...previous].filter(([,expiry])=>expiry>Date.now())));
        timers.delete(timer);
      },10000);
      timers.add(timer);
      const context = audio.current;
      if (context?.state !== "running") return;
      try {
        const oscillator = context.createOscillator();
        const gain = context.createGain();
        oscillator.frequency.value = 760;
        gain.gain.setValueAtTime(0.08,context.currentTime);
        gain.gain.exponentialRampToValueAtTime(0.001,context.currentTime+0.15);
        oscillator.connect(gain);
        gain.connect(context.destination);
        oscillator.start();
        oscillator.stop(context.currentTime+0.16);
      } catch {
        release();
        enable(false);
        warn("Som indisponível");
      }
    }
    channel.listeners.add(arrived);
    return ()=>{
      channel.listeners.delete(arrived);
      timers.forEach(id=>clearTimeout(id));
    };
  },[channel,filter,kitchen]);
  useEffect(()=>{
    window.addEventListener("pagehide",release);
    return ()=>{
      release();
      window.removeEventListener("pagehide",release);
    };
  },[]);
  return {marks, clear:()=>mark(new Map()), control:(
    <>
      <Button aria-pressed={enabled} onClick={toggle}>{enabled ? "Som ativo" : "Ativar som"}</Button>
      <small className="sound-status" role="status">{error || (marks.size ? "Novos itens · "+marks.size : "")}</small>
    </>
  )};
}
