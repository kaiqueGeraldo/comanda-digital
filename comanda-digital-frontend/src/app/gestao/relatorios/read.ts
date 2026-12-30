import {useEffect,useEffectEvent,useState} from "react";

type Result<T>={url:string;generation:number;data?:T;error?:boolean;denied?:boolean};
export function useRead<T>(url:string,generation:number,denied?:()=>void,paused=false){
  const onDenied=useEffectEvent(()=>denied?.());
  const [result,set]=useState<Result<T>>();
  useEffect(()=>{
    if(!url||paused) return;
    const controller=new AbortController();
    const signal=AbortSignal.any([controller.signal,AbortSignal.timeout(15000)]);
    const key={url,generation};
    fetch("/api/"+url,{cache:"no-store",signal}).then(async response=>{
      if(controller.signal.aborted) return;
      if(response.status===401||response.status===403){
        set({...key,denied:true});
        onDenied();
        window.location.replace("/inicio");
        return;
      }
      if(response.status!==200) throw new Error();
      const data=await response.json();
      if(!controller.signal.aborted) set({...key,data});
    }).catch(()=>{if(!controller.signal.aborted)set(prev=>({...key,error:true,data:prev?.url===url?prev.data:undefined}));});
    return ()=>controller.abort();
  },[url,generation,paused]);
  return result?.url===url&&(paused||result.generation===generation)?result:undefined;
}
