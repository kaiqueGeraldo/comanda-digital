import type {Context} from "../../../report-contracts";
import {cents} from "../../../operations/settlement";

export const periods={DAY:"Dia",WEEK:"Semana",MONTH:"Mês",YEAR:"Ano"};
export const display=(date:string)=>date.split("-").reverse().join("/");
export const time=(at:string,zone:string)=>new Date(at).toLocaleString("pt-BR",{timeZone:zone});
export function step(date:string,period:string,n:number){
  const d=new Date(date);
  if(period==="YEAR") d.setUTCFullYear(d.getUTCFullYear()+n);
  else if(period==="MONTH") d.setUTCMonth(d.getUTCMonth()+n);
  else d.setUTCDate(d.getUTCDate()+n*(period==="WEEK"?7:1));
  return d.getUTCFullYear()<1||d.getUTCFullYear()>9999?"":d.toISOString().slice(0,10);
}
export function windowLabel(c:Context){
  const last=step(c.endDateExclusive,"DAY",-1);
  const end=new Date(c.endDateExclusive+"T"+c.businessDayStart+":00Z");
  end.setUTCMinutes(end.getUTCMinutes()-1);
  const iso=end.toISOString();
  return (last===c.startDate?"Dia operacional "+display(last):display(c.startDate)+" a "+display(last))+
    " · "+c.businessDayStart+" de "+display(c.startDate)+" até "+iso.slice(11,16)+" de "+display(iso.slice(0,10));
}
export function percentage(value:string,total:string){
  const sum=cents(total);
  return sum?Number((cents(value)*1000n+sum/2n)/sum)/10:0;
}
export function compatible(a:Context,b:Context){
  return a.period===b.period&&a.date===b.date&&a.startDate===b.startDate&&a.endDateExclusive===b.endDateExclusive&&
    a.timezone===b.timezone&&a.businessDayStart===b.businessDayStart;
}

export function available(date:string,unit:string){
  const start=unit==="YEAR"?date.slice(0,4)+"-01-01":unit==="MONTH"?date.slice(0,7)+"-01":
    unit==="WEEK"?step(date,"DAY",-((new Date(date).getUTCDay()+6)%7)):date;
  return !!step(start,unit,1);
}
